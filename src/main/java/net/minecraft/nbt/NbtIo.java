package net.minecraft.nbt;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.util.FastBufferedInputStream;

public class NbtIo {
    public static CompoundTag readCompressed(File file, NbtAccounter nbtAccounter) throws IOException {
        CompoundTag var3;
        try (InputStream inputStream = new FileInputStream(file)) {
            var3 = readCompressed(inputStream, nbtAccounter);
        }

        return var3;
    }

    private static DataInputStream createDecompressorStream(InputStream inputStream) throws IOException {
        return new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(inputStream)));
    }

    public static CompoundTag readCompressed(InputStream inputStream, NbtAccounter nbtAccounter) throws IOException {
        CompoundTag var3;
        try (DataInputStream dataInputStream = createDecompressorStream(inputStream)) {
            var3 = read(dataInputStream, nbtAccounter);
        }

        return var3;
    }

    public static void parseCompressed(File file, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            parseCompressed(inputStream, streamTagVisitor, nbtAccounter);
        }
    }

    public static void parseCompressed(InputStream inputStream, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
        try (DataInputStream dataInputStream = createDecompressorStream(inputStream)) {
            parse(dataInputStream, streamTagVisitor, nbtAccounter);
        }
    }

    public static byte[] writeToByteArrayCompressed(CompoundTag compoundTag) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try (DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(byteArrayOutputStream)))) {
            write(compoundTag, dataOutputStream);
        }

        return byteArrayOutputStream.toByteArray();
    }

    public static byte[] writeToByteArray(CompoundTag compoundTag) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try (DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream)) {
            write(compoundTag, dataOutputStream);
        }

        return byteArrayOutputStream.toByteArray();
    }

    public static void writeCompressed(CompoundTag compoundTag, File file) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(file)) {
            writeCompressed(compoundTag, outputStream);
        }
    }

    public static void writeCompressed(CompoundTag compoundTag, OutputStream outputStream) throws IOException {
        try (DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(outputStream)))) {
            write(compoundTag, dataOutputStream);
        }
    }

    public static void write(CompoundTag compoundTag, File file) throws IOException {
        try (
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            DataOutputStream dataOutputStream = new DataOutputStream(fileOutputStream);
        ) {
            write(compoundTag, dataOutputStream);
        }
    }

    @Nullable
    public static CompoundTag read(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }

        CompoundTag var3;
        try (
            FileInputStream fileInputStream = new FileInputStream(file);
            DataInputStream dataInputStream = new DataInputStream(fileInputStream);
        ) {
            var3 = read(dataInputStream, NbtAccounter.unlimitedHeap());
        }

        return var3;
    }

    public static CompoundTag read(DataInput dataInput) throws IOException {
        return read(dataInput, NbtAccounter.unlimitedHeap());
    }

    public static CompoundTag read(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
        Tag tag = readUnnamedTag(dataInput, nbtAccounter);
        if (tag instanceof CompoundTag) {
            return (CompoundTag)tag;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void write(CompoundTag compoundTag, DataOutput dataOutput) throws IOException {
        writeUnnamedTag(compoundTag, dataOutput);
    }

    public static void parse(DataInput dataInput, StreamTagVisitor streamTagVisitor, NbtAccounter nbtAccounter) throws IOException {
        TagType<?> tagType = TagTypes.getType(dataInput.readByte());
        if (tagType == EndTag.TYPE) {
            if (streamTagVisitor.visitRootEntry(EndTag.TYPE) == StreamTagVisitor.ValueResult.CONTINUE) {
                streamTagVisitor.visitEnd();
            }
        } else {
            switch (streamTagVisitor.visitRootEntry(tagType)) {
                case HALT:
                default:
                    break;
                case BREAK:
                    StringTag.skipString(dataInput);
                    tagType.skip(dataInput, nbtAccounter);
                    break;
                case CONTINUE:
                    StringTag.skipString(dataInput);
                    tagType.parse(dataInput, streamTagVisitor, nbtAccounter);
            }
        }
    }

    public static Tag readAnyTag(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
        byte b = dataInput.readByte();
        return b == 0 ? EndTag.INSTANCE : readTagSafe(dataInput, nbtAccounter, b);
    }

    public static void writeAnyTag(Tag tag, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(tag.getId());
        if (tag.getId() != 0) {
            tag.write(dataOutput);
        }
    }

    public static void writeUnnamedTag(Tag tag, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(tag.getId());
        if (tag.getId() != 0) {
            dataOutput.writeUTF("");
            tag.write(dataOutput);
        }
    }

    private static Tag readUnnamedTag(DataInput dataInput, NbtAccounter nbtAccounter) throws IOException {
        byte b = dataInput.readByte();
        if (b == 0) {
            return EndTag.INSTANCE;
        }

        StringTag.skipString(dataInput);
        return readTagSafe(dataInput, nbtAccounter, b);
    }

    private static Tag readTagSafe(DataInput dataInput, NbtAccounter nbtAccounter, byte b) {
        try {
            return TagTypes.getType(b).load(dataInput, nbtAccounter);
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.forThrowable(iOException, "Loading NBT data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.setDetail("Tag type", b);
            throw new ReportedNbtException(crashReport);
        }
    }
}

