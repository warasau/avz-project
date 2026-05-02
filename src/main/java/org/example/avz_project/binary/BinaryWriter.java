package org.example.avz_project.binary;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class BinaryWriter implements AutoCloseable {
    private final ByteArrayOutputStream baos;
    private final DataOutputStream dos;

    public BinaryWriter() {
        this.baos = new ByteArrayOutputStream();
        this.dos = new DataOutputStream(baos);
    }

    public void writeUInt8(int value) throws IOException {
        dos.writeByte(value & 0xFF);
    }

    public void writeUInt16(int value) throws IOException {
        dos.writeShort(value & 0xFFFF);
    }

    public void writeUInt32(long value) throws IOException {
        dos.writeInt((int) (value & 0xFFFFFFFFL));
    }

    public void writeInt64(long value) throws IOException {
        dos.writeLong(value);
    }

    public void writeString(String value) throws IOException {
        if (value == null) value = "";
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeUInt16(bytes.length);
        dos.write(bytes);
    }

    public void writeByteArrayWithLength(byte[] bytes) throws IOException {
        if (bytes == null) bytes = new byte[0];
        writeUInt16(bytes.length);
        dos.write(bytes);
    }

    public void writeRawBytes(byte[] bytes) throws IOException {
        if (bytes != null) dos.write(bytes);
    }

    public void writeUUID(UUID uuid) throws IOException {
        dos.writeLong(uuid.getMostSignificantBits());
        dos.writeLong(uuid.getLeastSignificantBits());
    }

    public int size() {
        return baos.size();
    }

    public byte[] toByteArray() {
        return baos.toByteArray();
    }

    @Override
    public void close() throws Exception {
        dos.close();
        baos.close();
    }
}