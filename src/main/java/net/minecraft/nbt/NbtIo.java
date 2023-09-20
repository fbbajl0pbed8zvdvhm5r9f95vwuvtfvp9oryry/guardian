package net.minecraft.nbt;

import java.io.BufferedOutputStream;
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
import net.minecraft.ReportedException;
import net.minecraft.util.FastBufferedInputStream;

public class NbtIo {
    public static CompoundTag readCompressed(File file) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            return readCompressed(inputStream);
        }
    }

    private static DataInputStream createDecompressorStream(InputStream zippedStream) throws IOException {
        return new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(zippedStream)));
    }

    /**
     * Reads a compressed compound tag from a GNU zipped file.
     * @see #readCompressed(File)
     */
    public static CompoundTag readCompressed(InputStream zippedStream) throws IOException {
        try (DataInputStream dataInputStream = createDecompressorStream(zippedStream)) {
            return read(dataInputStream, NbtAccounter.unlimitedHeap());
        }
    }

    public static void parseCompressed(File file, StreamTagVisitor visitor, NbtAccounter accounter) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            parseCompressed(inputStream, visitor, accounter);
        }
    }

    public static void parseCompressed(InputStream zippedStream, StreamTagVisitor visitor, NbtAccounter accounter) throws IOException {
        try (DataInputStream dataInputStream = createDecompressorStream(zippedStream)) {
            parse(dataInputStream, visitor, accounter);
        }
    }

    public static void writeCompressed(CompoundTag compoundTag, File file) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(file)) {
            writeCompressed(compoundTag, outputStream);
        }
    }

    /**
     * Writes and compresses a compound tag to a GNU zipped file.
     * @see #writeCompressed(CompoundTag, File)
     */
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

        try (
            FileInputStream fileInputStream = new FileInputStream(file);
            DataInputStream dataInputStream = new DataInputStream(fileInputStream);
        ) {
            return read(dataInputStream, NbtAccounter.unlimitedHeap());
        }
    }

    /**
     * Reads a compound tag from a file. The size of the file can be infinite.
     */
    public static CompoundTag read(DataInput input) throws IOException {
        return read(input, NbtAccounter.unlimitedHeap());
    }

    /**
     * Reads a compound tag from a file. The size of the file is limited by the {@code accounter}.
     * @throws RuntimeException if the size of the file is larger than the maximum amount of bytes specified by the {@code accounter}
     */
    public static CompoundTag read(DataInput input, NbtAccounter accounter) throws IOException {
        Tag tag = readUnnamedTag(input, accounter);
        if (tag instanceof CompoundTag) {
            return (CompoundTag)tag;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void write(CompoundTag compoundTag, DataOutput output) throws IOException {
        writeUnnamedTag(compoundTag, output);
    }

    public static void parse(DataInput input, StreamTagVisitor visitor, NbtAccounter accounter) throws IOException {
        TagType<?> tagType = TagTypes.getType(input.readByte());
        if (tagType == EndTag.TYPE) {
            if (visitor.visitRootEntry(EndTag.TYPE) == StreamTagVisitor.ValueResult.CONTINUE) {
                visitor.visitEnd();
            }
        } else {
            switch (visitor.visitRootEntry(tagType)) {
                case HALT:
                default:
                    break;
                case BREAK:
                    StringTag.skipString(input);
                    tagType.skip(input, accounter);
                    break;
                case CONTINUE:
                    StringTag.skipString(input);
                    tagType.parse(input, visitor, accounter);
            }
        }
    }

    public static Tag readAnyTag(DataInput input, NbtAccounter accounter) throws IOException {
        byte b = input.readByte();
        return b == 0 ? EndTag.INSTANCE : readTagSafe(input, accounter, b);
    }

    public static void writeAnyTag(Tag tag, DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            tag.write(output);
        }
    }

    public static void writeUnnamedTag(Tag tag, DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            output.writeUTF("");
            tag.write(output);
        }
    }

    private static Tag readUnnamedTag(DataInput input, NbtAccounter accounter) throws IOException {
        byte b = input.readByte();
        if (b == 0) {
            return EndTag.INSTANCE;
        }

        StringTag.skipString(input);
        return readTagSafe(input, accounter, b);
    }

    private static Tag readTagSafe(DataInput input, NbtAccounter accounter, byte type) {
        try {
            return TagTypes.getType(type).load(input, accounter);
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.forThrowable(iOException, "Loading NBT data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.setDetail("Tag type", type);
            throw new ReportedException(crashReport);
        }
    }
}

