package com.gla.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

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
        assertEquals(1, parsed.blocks.get(0).x);
        assertEquals(Integer.valueOf(1), parsed.materials.get("minecraft:stone"));
        assertTrue(!parsed.materials.containsKey("minecraft:air"));
    }

    @Test(expected = IOException.class)
    public void rejectsMalformedNbt() throws Exception {
        SchematicImporter.read(new ByteArrayInputStream(new byte[]{1, 2, 3, 4}));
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
