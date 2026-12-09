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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * Minimal bounded reader for Sponge Schematic v2/v3 NBT files.
 * It creates a placement plan only; it never connects to the Minecraft process.
 */
public final class SchematicImporter {
    private static final int MAX_COMPRESSED_BYTES = 96 * 1024 * 1024;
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

        Block(int x, int y, int z, String id) {
            this.x = x; this.y = y; this.z = z; this.id = id;
        }
    }

    public static final class Schematic {
        public final int width;
        public final int height;
        public final int length;
        public final List<Block> blocks;
        public final Map<String, Integer> materials;

        Schematic(int width, int height, int length, List<Block> blocks,
                  Map<String, Integer> materials) {
            this.width = width;
            this.height = height;
            this.length = length;
            this.blocks = Collections.unmodifiableList(blocks);
            this.materials = Collections.unmodifiableMap(materials);
        }
    }

    public static Schematic read(InputStream source) throws IOException {
        if (source == null) throw new IOException("Arquivo não disponível.");
        byte[] compressed = readLimited(source, MAX_COMPRESSED_BYTES);
        byte[] nbt = decompressIfNeeded(compressed);
        Object rootValue = new NbtReader(nbt).readRoot();
        if (!(rootValue instanceof Map)) throw new IOException("NBT sem estrutura raiz válida.");

        @SuppressWarnings("unchecked")
        Map<String, Object> root = (Map<String, Object>) rootValue;
        Object nested = root.get("Schematic");
        Map<String, Object> data = nested instanceof Map
            ? castMap(nested) : root;

        int width = number(data.get("Width"), "Width");
        int height = number(data.get("Height"), "Height");
        int length = number(data.get("Length"), "Length");
        if (width <= 0 || height <= 0 || length <= 0 ||
            width > MAX_DIMENSION || height > MAX_DIMENSION || length > MAX_DIMENSION) {
            throw new IOException("Dimensões inválidas ou grandes demais para importar.");
        }
        long total = (long) width * height * length;
        if (total > MAX_BLOCKS) {
            throw new IOException("A estrutura tem " + total +
                " posições. O limite seguro desta versão é " + MAX_BLOCKS + ".");
        }

        Object paletteValue = data.get("Palette");
        Object blockDataValue = data.get("BlockData");
        if (!(paletteValue instanceof Map) || !(blockDataValue instanceof byte[])) {
            throw new IOException("Arquivo não reconhecido. Esta versão aceita Sponge .schem v2/v3 com Palette e BlockData.");
        }

        Map<String, Object> paletteRaw = castMap(paletteValue);
        if (paletteRaw.isEmpty()) throw new IOException("A paleta da estrutura está vazia.");
        int maxPaletteIndex = -1;
        Map<Integer, String> palette = new HashMap<>();
        for (Map.Entry<String, Object> entry : paletteRaw.entrySet()) {
            if (!(entry.getValue() instanceof Number)) {
                throw new IOException("Índice inválido na paleta: " + entry.getKey());
            }
            int index = ((Number) entry.getValue()).intValue();
            if (index < 0 || index > 1_000_000) throw new IOException("Índice de paleta fora do limite.");
            palette.put(index, entry.getKey());
            if (index > maxPaletteIndex) maxPaletteIndex = index;
        }
        if (maxPaletteIndex + 1 > palette.size()) {
            throw new IOException("A paleta contém índices não contínuos; arquivo não suportado.");
        }

        byte[] blockData = (byte[]) blockDataValue;
        List<Block> blocks = new ArrayList<>();
        Map<String, Integer> materials = new TreeMap<>();
        int[] cursor = new int[]{0};
        for (int i = 0; i < total; i++) {
            int paletteIndex = readVarInt(blockData, cursor);
            String id = palette.get(paletteIndex);
            if (id == null) throw new IOException("A estrutura referencia um bloco ausente na paleta (" + paletteIndex + ").");
            if (!isAir(id)) {
                int x = i % width;
                int z = (i / width) % length;
                int y = i / (width * length);
                blocks.add(new Block(x, y, z, id));
                Integer previous = materials.get(id);
                materials.put(id, previous == null ? 1 : previous + 1);
            }
        }
        return new Schematic(width, height, length, blocks, materials);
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
            if (out.size() > limit - read) throw new IOException("Arquivo comprimido excede o limite de segurança.");
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static byte[] decompressIfNeeded(byte[] bytes) throws IOException {
        if (bytes.length == 0) throw new IOException("Arquivo vazio.");
        InputStream decoder;
        if (bytes.length >= 2 && (bytes[0] & 0xff) == 0x1f && (bytes[1] & 0xff) == 0x8b) {
            decoder = new GZIPInputStream(new ByteArrayInputStream(bytes));
        } else if ((bytes[0] & 0xff) == 10) {
            if (bytes.length > MAX_NBT_BYTES) throw new IOException("NBT excede o limite de segurança.");
            return bytes;
        } else {
            decoder = new InflaterInputStream(new ByteArrayInputStream(bytes));
        }
        try (InputStream in = decoder) {
            return readLimited(in, MAX_NBT_BYTES);
        } catch (IOException ex) {
            throw new IOException("Não foi possível descompactar o .schem. Use Sponge v2/v3 em NBT gzip/zlib.", ex);
        }
    }

    private static final class NbtReader {
        private final DataInputStream in;

        NbtReader(byte[] data) {
            in = new DataInputStream(new ByteArrayInputStream(data));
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
                case 2: return in.readShort();
                case 3: return in.readInt();
                case 4: return in.readLong();
                case 5: return in.readFloat();
                case 6: return in.readDouble();
                case 7: {
                    int size = checkedLength(in.readInt(), MAX_NBT_BYTES, "byte array");
                    byte[] value = new byte[size]; in.readFully(value); return value;
                }
                case 8: return readString();
                case 9: {
                    int childType = in.readUnsignedByte();
                    int size = checkedLength(in.readInt(), 5_000_000, "list");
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
                    int size = checkedLength(in.readInt(), 20_000_000, "int array");
                    int[] value = new int[size];
                    for (int i = 0; i < size; i++) value[i] = in.readInt();
                    return value;
                }
                case 12: {
                    int size = checkedLength(in.readInt(), 20_000_000, "long array");
                    long[] value = new long[size];
                    for (int i = 0; i < size; i++) value[i] = in.readLong();
                    return value;
                }
                default: throw new IOException("Tipo NBT desconhecido: " + type);
            }
        }

        private String readString() throws IOException {
            int size = in.readUnsignedShort();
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
