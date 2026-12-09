package com.gla.client;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * Bounded readers for Sponge .schem v2/v3 and Bedrock .mcstructure files.
 * The result is an offline placement plan; it does not modify the game world.
 */
public final class SchematicImporter {
    private static final int MAX_INPUT_BYTES = 96 * 1024 * 1024;
    private static final int MAX_NBT_BYTES = 160 * 1024 * 1024;
    private static final long MAX_BLOCKS = 750_000L;
    private static final int MAX_DIMENSION = 4096;
    private static final int MAX_DEPTH = 64;

    private SchematicImporter() {}

    public static final class Block {
        public final int x;
        public final int y;
        public final int z;
        public final String id;
        public final String stateData;

        Block(int x, int y, int z, String id, String stateData) {
            this.x = x; this.y = y; this.z = z; this.id = id; this.stateData = stateData;
        }
    }

    public static final class Schematic {
        public final int width;
        public final int height;
        public final int length;
        public final List<Block> blocks;
        public final Map<String, Integer> materials;
        public final String format;

        Schematic(int width, int height, int length, List<Block> blocks,
                  Map<String, Integer> materials, String format) {
            this.width = width;
            this.height = height;
            this.length = length;
            this.blocks = Collections.unmodifiableList(blocks);
            this.materials = Collections.unmodifiableMap(materials);
            this.format = format;
        }
    }

    public static Schematic read(InputStream source) throws IOException {
        if (source == null) throw new IOException("Arquivo não disponível.");
        byte[] file = readLimited(source, MAX_INPUT_BYTES);
        IOException spongeError;
        try {
            byte[] nbt = decompressSpongeIfNeeded(file);
            Map<String, Object> root = readRoot(nbt, false);
            return readSponge(root);
        } catch (IOException ex) {
            spongeError = ex;
        }

        try {
            Map<String, Object> root = readRoot(file, true);
            return readBedrock(root);
        } catch (IOException ex) {
            throw new IOException(
                "Formato não reconhecido. Use Sponge .schem v2/v3 ou Bedrock .mcstructure. Detalhe: "
                    + ex.getMessage(),
                spongeError);
        }
    }

    private static Schematic readSponge(Map<String, Object> root) throws IOException {
        Object nested = root.get("Schematic");
        Map<String, Object> data = nested instanceof Map ? castMap(nested) : root;
        int width = number(data.get("Width"), "Width");
        int height = number(data.get("Height"), "Height");
        int length = number(data.get("Length"), "Length");
        long total = checkedBlockCount(width, height, length);

        Object paletteValue = data.get("Palette");
        Object blockDataValue = data.get("BlockData");
        if (!(paletteValue instanceof Map) || !(blockDataValue instanceof byte[])) {
            throw new IOException("Sponge .schem exige Palette e BlockData.");
        }

        Map<String, Object> paletteRaw = castMap(paletteValue);
        if (paletteRaw.isEmpty()) throw new IOException("A paleta da estrutura está vazia.");
        Map<Integer, String> palette = new HashMap<>();
        int maxIndex = -1;
        for (Map.Entry<String, Object> entry : paletteRaw.entrySet()) {
            if (!(entry.getValue() instanceof Number)) {
                throw new IOException("Índice inválido na paleta: " + entry.getKey());
            }
            int index = ((Number) entry.getValue()).intValue();
            if (index < 0 || index > 1_000_000) throw new IOException("Índice de paleta fora do limite.");
            palette.put(index, entry.getKey());
            maxIndex = Math.max(maxIndex, index);
        }
        if (maxIndex + 1 != palette.size()) throw new IOException("A paleta contém índices não contínuos.");

        byte[] blockData = (byte[]) blockDataValue;
        int[] cursor = new int[]{0};
        List<Block> blocks = new ArrayList<>();
        Map<String, Integer> materials = new TreeMap<>();
        for (int i = 0; i < total; i++) {
            int paletteIndex = readVarInt(blockData, cursor);
            String id = palette.get(paletteIndex);
            if (id == null) throw new IOException("A estrutura referencia um bloco ausente na paleta.");
            if (!isAir(id)) {
                // Sponge stores X fastest, then Z, then Y.
                int x = i % width;
                int z = (i / width) % length;
                int y = i / (width * length);
                addBlock(blocks, materials, x, y, z, id);
            }
        }
        return new Schematic(width, height, length, blocks, materials, "Sponge .schem v2/v3");
    }

    private static Schematic readBedrock(Map<String, Object> root) throws IOException {
        int version = number(root.get("format_version"), "format_version");
        if (version != 1 && version != 2) {
            throw new IOException("Versão .mcstructure não suportada: " + version);
        }
        int[] size = toIntArray(root.get("size"), "size");
        if (size.length != 3) throw new IOException("O campo size precisa conter X, Y e Z.");
        int width = size[0], height = size[1], length = size[2];
        long total = checkedBlockCount(width, height, length);

        Object structureValue = root.get("structure");
        Map<String, Object> structure;
        if (structureValue instanceof Map) {
            structure = castMap(structureValue);
        } else if (structureValue instanceof byte[]) {
            int compression = root.get("compression") instanceof Number
                ? ((Number) root.get("compression")).intValue() : 0;
            if (compression != 1) {
                throw new IOException("O campo structure está comprimido, mas compression não é 1.");
            }
            byte[] innerNbt = inflateZlib((byte[]) structureValue);
            structure = readRoot(innerNbt, true);
        } else {
            throw new IOException("Campo structure ausente ou inválido.");
        }

        Object paletteRootValue = structure.get("palette");
        if (!(paletteRootValue instanceof Map)) throw new IOException("Paleta .mcstructure ausente.");
        Map<String, Object> paletteRoot = castMap(paletteRootValue);
        Object defaultValue = paletteRoot.get("default");
        if (!(defaultValue instanceof Map)) throw new IOException("Paleta default .mcstructure ausente.");
        Map<String, Object> defaultPalette = castMap(defaultValue);
        Object blockPaletteValue = defaultPalette.get("block_palette");
        if (!(blockPaletteValue instanceof List)) throw new IOException("block_palette ausente.");
        List<?> blockPalette = (List<?>) blockPaletteValue;
        List<String> identifiers = new ArrayList<>(blockPalette.size());
        List<String> states = new ArrayList<>(blockPalette.size());
        for (Object entry : blockPalette) {
            if (!(entry instanceof Map)) throw new IOException("Entrada inválida em block_palette.");
            Map<String, Object> blockEntry = castMap(entry);
            Object name = blockEntry.get("name");
            if (!(name instanceof String) || ((String) name).isEmpty()) {
                throw new IOException("Uma entrada da block_palette não tem name.");
            }
            identifiers.add((String) name);
            states.add(serializeStates(blockEntry.get("states")));
        }

        Object blockIndicesValue = structure.get("block_indices");
        int[] primaryLayer = firstIndexLayer(blockIndicesValue);
        if (primaryLayer.length != total) {
            throw new IOException("block_indices não corresponde ao tamanho da estrutura.");
        }

        List<Block> blocks = new ArrayList<>();
        Map<String, Integer> materials = new TreeMap<>();
        for (int i = 0; i < primaryLayer.length; i++) {
            int paletteIndex = primaryLayer[i];
            if (paletteIndex < 0) continue; // -1 is a structure void.
            if (paletteIndex >= identifiers.size()) {
                throw new IOException("block_indices aponta para uma posição inexistente da paleta.");
            }
            String id = identifiers.get(paletteIndex);
            if (isAir(id)) continue;

            // Bedrock .mcstructure indices are in ZYX order: Z, then Y, then X.
            int z = i % length;
            int y = (i / length) % height;
            int x = i / (length * height);
            addBlock(blocks, materials, x, y, z, id, states.get(paletteIndex));
        }
        return new Schematic(width, height, length, blocks, materials,
            "Bedrock .mcstructure v" + version);
    }

    private static void addBlock(List<Block> blocks, Map<String, Integer> materials,
                                 int x, int y, int z, String id) {
        addBlock(blocks, materials, x, y, z, id, "");
    }

    private static void addBlock(List<Block> blocks, Map<String, Integer> materials,
                                 int x, int y, int z, String id, String stateData) {
        blocks.add(new Block(x, y, z, id, stateData));
        Integer previous = materials.get(id);
        materials.put(id, previous == null ? 1 : previous + 1);
    }

    private static String serializeStates(Object value) {
        if (!(value instanceof Map)) return "";
        Map<String, Object> states = castMap(value);
        if (states.isEmpty()) return "";
        Map<String, Object> ordered = new TreeMap<>(states);
        StringBuilder result = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : ordered.entrySet()) {
            if (!first) result.append(", ");
            first = false;
            result.append(entry.getKey()).append('=');
            Object state = entry.getValue();
            if (state instanceof String) {
                String text = ((String) state).replace("\\\\", "\\\\\\\\").replace("\\\"", "\\\\\"");
                result.append('"').append(text).append('"');
            } else if (state instanceof Byte) {
                result.append(state.toString()).append('b');
            } else {
                result.append(String.valueOf(state));
            }
        }
        return result.append('}').toString();
    }

    private static int[] firstIndexLayer(Object value) throws IOException {
        if (value instanceof int[]) return (int[]) value;
        if (!(value instanceof List)) throw new IOException("block_indices inválido.");
        List<?> list = (List<?>) value;
        if (list.isEmpty()) throw new IOException("block_indices está vazio.");
        Object first = list.get(0);
        if (first instanceof int[]) return (int[]) first;
        if (first instanceof List) return toIntArray(first, "block_indices");
        if (first instanceof Number) return toIntArray(list, "block_indices");
        throw new IOException("Camada principal de block_indices inválida.");
    }

    private static int[] toIntArray(Object value, String field) throws IOException {
        if (value instanceof int[]) return (int[]) value;
        if (!(value instanceof List)) throw new IOException(field + " não é uma lista de inteiros.");
        List<?> list = (List<?>) value;
        int[] result = new int[list.size()];
        for (int i = 0; i < result.length; i++) {
            if (!(list.get(i) instanceof Number)) throw new IOException(field + " contém valor não inteiro.");
            result[i] = ((Number) list.get(i)).intValue();
        }
        return result;
    }

    private static long checkedBlockCount(int width, int height, int length) throws IOException {
        if (width <= 0 || height <= 0 || length <= 0 ||
            width > MAX_DIMENSION || height > MAX_DIMENSION || length > MAX_DIMENSION) {
            throw new IOException("Dimensões inválidas ou grandes demais para importar.");
        }
        long total = (long) width * height * length;
        if (total > MAX_BLOCKS) {
            throw new IOException("A estrutura tem " + total +
                " posições. O limite seguro desta versão é " + MAX_BLOCKS + ".");
        }
        return total;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Object value) {
        return (Map<String, Object>) value;
    }

    private static int number(Object value, String name) throws IOException {
        if (!(value instanceof Number)) throw new IOException("Campo obrigatório ausente ou inválido: " + name);
        return ((Number) value).intValue();
    }

    private static boolean isAir(String id) {
        String base = id;
        int bracket = base.indexOf('[');
        if (bracket >= 0) base = base.substring(0, bracket);
        return "minecraft:air".equals(base) ||
               "minecraft:cave_air".equals(base) ||
               "minecraft:void_air".equals(base);
    }

    private static int readVarInt(byte[] input, int[] cursor) throws IOException {
        int result = 0;
        int shift = 0;
        for (int count = 0; count < 5; count++) {
            if (cursor[0] >= input.length) throw new EOFException("BlockData terminou antes de todos os blocos.");
            int value = input[cursor[0]++] & 0xff;
            result |= (value & 0x7f) << shift;
            if ((value & 0x80) == 0) return result;
            shift += 7;
        }
        throw new IOException("VarInt inválido na lista BlockData.");
    }

    private static byte[] readLimited(InputStream in, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            if (read > limit - out.size()) throw new IOException("Arquivo excede o limite de segurança.");
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static byte[] decompressSpongeIfNeeded(byte[] bytes) throws IOException {
        if (bytes.length == 0) throw new IOException("Arquivo vazio.");
        if (bytes.length >= 2 && (bytes[0] & 0xff) == 0x1f && (bytes[1] & 0xff) == 0x8b) {
            try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
                return readLimited(in, MAX_NBT_BYTES);
            }
        }
        if ((bytes[0] & 0xff) == 10) return bytes;
        try (InputStream in = new InflaterInputStream(new ByteArrayInputStream(bytes))) {
            return readLimited(in, MAX_NBT_BYTES);
        } catch (IOException ex) {
            throw new IOException("Não foi possível descompactar o Sponge .schem.", ex);
        }
    }

    private static byte[] inflateZlib(byte[] bytes) throws IOException {
        try (InputStream in = new InflaterInputStream(new ByteArrayInputStream(bytes))) {
            return readLimited(in, MAX_NBT_BYTES);
        } catch (IOException ex) {
            throw new IOException("Não foi possível descompactar o campo structure do .mcstructure.", ex);
        }
    }

    private static Map<String, Object> readRoot(byte[] bytes, boolean littleEndian) throws IOException {
        NbtReader reader = new NbtReader(bytes, littleEndian);
        Object root = reader.readRoot();
        if (!(root instanceof Map)) throw new IOException("NBT sem compound raiz.");
        return castMap(root);
    }

    private static final class NbtReader {
        private final DataInputStream in;
        private final boolean littleEndian;

        NbtReader(byte[] data, boolean littleEndian) {
            in = new DataInputStream(new ByteArrayInputStream(data));
            this.littleEndian = littleEndian;
        }

        Object readRoot() throws IOException {
            int type = in.readUnsignedByte();
            if (type != 10) throw new IOException("O arquivo não começa com um Compound NBT.");
            readString();
            return readPayload(type, 0);
        }

        private Object readPayload(int type, int depth) throws IOException {
            if (depth > MAX_DEPTH) throw new IOException("NBT muito aninhado.");
            switch (type) {
                case 1: return in.readByte();
                case 2: return readShort();
                case 3: return readInt();
                case 4: return readLong();
                case 5: return Float.intBitsToFloat(readInt());
                case 6: return Double.longBitsToDouble(readLong());
                case 7: {
                    int size = checkedLength(readInt(), MAX_NBT_BYTES, "byte array");
                    byte[] value = new byte[size]; in.readFully(value); return value;
                }
                case 8: return readString();
                case 9: {
                    int childType = in.readUnsignedByte();
                    int size = checkedLength(readInt(), 5_000_000, "list");
                    List<Object> list = new ArrayList<>(Math.min(size, 100_000));
                    for (int i = 0; i < size; i++) list.add(readPayload(childType, depth + 1));
                    return list;
                }
                case 10: {
                    Map<String, Object> compound = new HashMap<>();
                    int tags = 0;
                    while (true) {
                        int childType = in.readUnsignedByte();
                        if (childType == 0) break;
                        if (++tags > 1_000_000) throw new IOException("Compound NBT contém tags demais.");
                        String name = readString();
                        compound.put(name, readPayload(childType, depth + 1));
                    }
                    return compound;
                }
                case 11: {
                    int size = checkedLength(readInt(), 20_000_000, "int array");
                    int[] value = new int[size];
                    for (int i = 0; i < size; i++) value[i] = readInt();
                    return value;
                }
                case 12: {
                    int size = checkedLength(readInt(), 20_000_000, "long array");
                    long[] value = new long[size];
                    for (int i = 0; i < size; i++) value[i] = readLong();
                    return value;
                }
                default: throw new IOException("Tipo NBT desconhecido: " + type);
            }
        }

        private short readShort() throws IOException {
            if (!littleEndian) return in.readShort();
            int a = in.readUnsignedByte();
            int b = in.readUnsignedByte();
            return (short) ((b << 8) | a);
        }

        private int readUnsignedShort() throws IOException {
            if (!littleEndian) return in.readUnsignedShort();
            int a = in.readUnsignedByte();
            int b = in.readUnsignedByte();
            return (b << 8) | a;
        }

        private int readInt() throws IOException {
            if (!littleEndian) return in.readInt();
            int a = in.readUnsignedByte();
            int b = in.readUnsignedByte();
            int c = in.readUnsignedByte();
            int d = in.readUnsignedByte();
            return (d << 24) | (c << 16) | (b << 8) | a;
        }

        private long readLong() throws IOException {
            if (!littleEndian) return in.readLong();
            long a = in.readUnsignedByte();
            long b = in.readUnsignedByte();
            long c = in.readUnsignedByte();
            long d = in.readUnsignedByte();
            long e = in.readUnsignedByte();
            long f = in.readUnsignedByte();
            long g = in.readUnsignedByte();
            long h = in.readUnsignedByte();
            return (h << 56) | (g << 48) | (f << 40) | (e << 32) |
                   (d << 24) | (c << 16) | (b << 8) | a;
        }

        private String readString() throws IOException {
            int size = readUnsignedShort();
            byte[] value = new byte[size];
            in.readFully(value);
            return new String(value, StandardCharsets.UTF_8);
        }

        private static int checkedLength(int value, int maximum, String what) throws IOException {
            if (value < 0 || value > maximum) throw new IOException("Tamanho inválido para " + what + ".");
            return value;
        }
    }
}
