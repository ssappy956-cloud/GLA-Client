package com.gla.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;
import java.util.zip.DeflaterOutputStream;

import org.junit.Test;

public class SchematicImporterTest {
    @Test
    public void importsGzippedSpongeV2PaletteAndSkipsAir() throws Exception {
        byte[] nbt = createSmallSchematic();
        ByteArrayOutputStream zipped = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(zipped)) {
            gzip.write(nbt);
        }

        SchematicImporter.Schematic parsed = SchematicImporter.read(
            new ByteArrayInputStream(zipped.toByteArray()));

        assertEquals(2, parsed.width);
        assertEquals(1, parsed.height);
        assertEquals(1, parsed.length);
        assertEquals(1, parsed.blocks.size());
        assertEquals("minecraft:stone", parsed.blocks.get(0).id);
        assertEquals("{minecraft:cardinal_direction=\\\"north\\\"}", parsed.blocks.get(0).stateData);
        assertEquals(1, parsed.blocks.get(0).x);
        assertEquals(Integer.valueOf(1), parsed.materials.get("minecraft:stone"));
        assertTrue(!parsed.materials.containsKey("minecraft:air"));
    }

    @Test(expected = IOException.class)
    public void rejectsMalformedNbt() throws Exception {
        SchematicImporter.read(new ByteArrayInputStream(new byte[]{1, 2, 3, 4}));
    }

    @Test
    public void importsLittleEndianBedrockMcstructureV2() throws Exception {
        SchematicImporter.Schematic parsed = SchematicImporter.read(
            new ByteArrayInputStream(createBedrockMcstructure(false)));

        assertEquals("Bedrock .mcstructure v2", parsed.format);
        assertEquals(2, parsed.width);
        assertEquals(1, parsed.height);
        assertEquals(1, parsed.length);
        assertEquals(1, parsed.blocks.size());
        assertEquals("minecraft:stone", parsed.blocks.get(0).id);
        assertEquals(1, parsed.blocks.get(0).x);
        assertEquals(Integer.valueOf(1), parsed.materials.get("minecraft:stone"));
    }

    @Test
    public void importsCompressedBedrockMcstructureV2() throws Exception {
        SchematicImporter.Schematic parsed = SchematicImporter.read(
            new ByteArrayInputStream(createBedrockMcstructure(true)));
        assertEquals(1, parsed.blocks.size());
        assertEquals("minecraft:stone", parsed.blocks.get(0).id);
    }

    private static byte[] createBedrockMcstructure(boolean compressStructure) throws IOException {
        byte[] structureCompound = createBedrockStructureCompound();
        ByteArrayOutputStream storedStructure = new ByteArrayOutputStream();
        if (compressStructure) {
            try (DeflaterOutputStream deflater = new DeflaterOutputStream(storedStructure)) {
                deflater.write(structureCompound);
            }
        } else {
            storedStructure.write(structureCompound);
        }
        byte[] inner = storedStructure.toByteArray();

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeByte(10);
        writeLittleString(out, "");
        writeLittleIntTag(out, "format_version", 2);
        if (compressStructure) writeLittleIntTag(out, "compression", 1);
        out.writeByte(9);
        writeLittleString(out, "size");
        out.writeByte(3);
        writeLittleInt(out, 3);
        writeLittleInt(out, 2);
        writeLittleInt(out, 1);
        writeLittleInt(out, 1);
        if (compressStructure) {
            out.writeByte(7);
            writeLittleString(out, "structure");
            writeLittleInt(out, inner.length);
            out.write(inner);
        } else {
            out.writeByte(10);
            writeLittleString(out, "structure");
            writeBedrockStructurePayload(out);
        }
        out.writeByte(9);
        writeLittleString(out, "structure_world_origin");
        out.writeByte(3);
        writeLittleInt(out, 3);
        writeLittleInt(out, 0);
        writeLittleInt(out, 0);
        writeLittleInt(out, 0);
        out.writeByte(0);
        out.flush();
        return bytes.toByteArray();
    }

    private static byte[] createBedrockStructureCompound() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeByte(10);
        writeLittleString(out, "");
        writeBedrockStructurePayload(out);
        out.flush();
        return bytes.toByteArray();
    }

    private static void writeBedrockStructurePayload(DataOutputStream out) throws IOException {
        // Version 2 block_indices: list containing one TAG_Int_Array.
        out.writeByte(9);
        writeLittleString(out, "block_indices");
        out.writeByte(11);
        writeLittleInt(out, 1);
        writeLittleInt(out, 2);
        writeLittleInt(out, 0); // air at x=0
        writeLittleInt(out, 1); // stone at x=1

        out.writeByte(10);
        writeLittleString(out, "palette");
        out.writeByte(10);
        writeLittleString(out, "default");
        out.writeByte(9);
        writeLittleString(out, "block_palette");
        out.writeByte(10);
        writeLittleInt(out, 2);
        writeBedrockPaletteBlock(out, "minecraft:air", false);
        writeBedrockPaletteBlock(out, "minecraft:stone", true);
        out.writeByte(10);
        writeLittleString(out, "block_position_data");
        out.writeByte(0);
        out.writeByte(0); // end default
        out.writeByte(0); // end palette
        out.writeByte(0); // end structure
    }

    private static void writeBedrockPaletteBlock(DataOutputStream out, String name, boolean withState) throws IOException {
        out.writeByte(8);
        writeLittleString(out, "name");
        writeLittleString(out, name);
        out.writeByte(10);
        writeLittleString(out, "states");
        if (withState) {
            out.writeByte(8);
            writeLittleString(out, "minecraft:cardinal_direction");
            writeLittleString(out, "north");
        }
        out.writeByte(0);
        out.writeByte(3);
        writeLittleString(out, "version");
        writeLittleInt(out, 18168865);
        out.writeByte(0);
    }

    private static void writeLittleIntTag(DataOutputStream out, String name, int value) throws IOException {
        out.writeByte(3);
        writeLittleString(out, name);
        writeLittleInt(out, value);
    }

    private static void writeLittleInt(DataOutputStream out, int value) throws IOException {
        out.writeByte(value & 0xff);
        out.writeByte((value >>> 8) & 0xff);
        out.writeByte((value >>> 16) & 0xff);
        out.writeByte((value >>> 24) & 0xff);
    }

    private static void writeLittleString(DataOutputStream out, String value) throws IOException {
        byte[] utf8 = value.getBytes(StandardCharsets.UTF_8);
        out.writeByte(utf8.length & 0xff);
        out.writeByte((utf8.length >>> 8) & 0xff);
        out.write(utf8);
    }

    private static byte[] createSmallSchematic() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);

        // Root TAG_Compound named "Schematic".
        out.writeByte(10);
        writeString(out, "Schematic");

        writeShortTag(out, "Width", 2);
        writeShortTag(out, "Height", 1);
        writeShortTag(out, "Length", 1);

        // Palette compound: air -> 0, stone -> 1.
        out.writeByte(10);
        writeString(out, "Palette");
        writeIntTag(out, "minecraft:air", 0);
        writeIntTag(out, "minecraft:stone", 1);
        out.writeByte(0);

        // Two VarInts in X-fastest order: air, then stone.
        out.writeByte(7);
        writeString(out, "BlockData");
        out.writeInt(2);
        out.writeByte(0);
        out.writeByte(1);

        out.writeByte(0); // End root compound.
        out.flush();
        return bytes.toByteArray();
    }

    private static void writeShortTag(DataOutputStream out, String name, int value) throws IOException {
        out.writeByte(2);
        writeString(out, name);
        out.writeShort(value);
    }

    private static void writeIntTag(DataOutputStream out, String name, int value) throws IOException {
        out.writeByte(3);
        writeString(out, name);
        out.writeInt(value);
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] utf8 = value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(utf8.length);
        out.write(utf8);
    }
}
