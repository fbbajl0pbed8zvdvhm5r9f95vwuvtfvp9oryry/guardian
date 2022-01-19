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
import net.minecraft.nbt.scanner.NbtScanner;
import net.minecraft.util.FixedBufferInputStream;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

public class NbtIo {
    public static NbtCompound readCompressed(File file) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            return readCompressed(inputStream);
        }
    }

    private static DataInputStream method_40059(InputStream inputStream) throws IOException {
        return new DataInputStream(new FixedBufferInputStream(new GZIPInputStream(inputStream)));
    }

    public static NbtCompound readCompressed(InputStream stream) throws IOException {
        try (DataInputStream dataInputStream = method_40059(stream)) {
            return read(dataInputStream, NbtTagSizeTracker.EMPTY);
        }
    }

    public static void method_40057(File file, NbtScanner nbtScanner) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            method_40058(inputStream, nbtScanner);
        }
    }

    public static void method_40058(InputStream inputStream, NbtScanner nbtScanner) throws IOException {
        try (DataInputStream dataInputStream = method_40059(inputStream)) {
            read(dataInputStream, nbtScanner);
        }
    }

    public static void writeCompressed(NbtCompound compound, File file) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(file)) {
            writeCompressed(compound, outputStream);
        }
    }

    public static void writeCompressed(NbtCompound compound, OutputStream stream) throws IOException {
        try (DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(stream)))) {
            write(compound, dataOutputStream);
        }
    }

    public static void write(NbtCompound compound, File file) throws IOException {
        try (
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            DataOutputStream dataOutputStream = new DataOutputStream(fileOutputStream);
        ) {
            write(compound, dataOutputStream);
        }
    }

    @Nullable
    public static NbtCompound read(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }

        try (
            FileInputStream fileInputStream = new FileInputStream(file);
            DataInputStream dataInputStream = new DataInputStream(fileInputStream);
        ) {
            return read(dataInputStream, NbtTagSizeTracker.EMPTY);
        }
    }

    public static NbtCompound read(DataInput input) throws IOException {
        return read(input, NbtTagSizeTracker.EMPTY);
    }

    public static NbtCompound read(DataInput input, NbtTagSizeTracker tracker) throws IOException {
        NbtElement nbtElement = read(input, 0, tracker);
        if (nbtElement instanceof NbtCompound) {
            return (NbtCompound)nbtElement;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void write(NbtCompound compound, DataOutput output) throws IOException {
        write((NbtElement)compound, output);
    }

    public static void read(DataInput input, NbtScanner visitor) throws IOException {
        NbtType<?> nbtType = NbtTypes.byId(input.readByte());
        if (nbtType == NbtEnd.TYPE) {
            if (visitor.start(NbtEnd.TYPE) == NbtScanner.Result.CONTINUE) {
                visitor.visitEnd();
            }
        } else {
            switch (visitor.start(nbtType)) {
                case HALT:
                default:
                    break;
                case BREAK:
                    NbtString.skip(input);
                    nbtType.skip(input);
                    break;
                case CONTINUE:
                    NbtString.skip(input);
                    nbtType.doAccept(input, visitor);
            }
        }
    }

    public static void write(NbtElement element, DataOutput output) throws IOException {
        output.writeByte(element.getType());
        if (element.getType() != 0) {
            output.writeUTF("");
            element.write(output);
        }
    }

    private static NbtElement read(DataInput input, int depth, NbtTagSizeTracker tracker) throws IOException {
        byte b = input.readByte();
        if (b == 0) {
            return NbtEnd.INSTANCE;
        }

        NbtString.skip(input);

        try {
            return NbtTypes.byId(b).read(input, depth, tracker);
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.create(iOException, "Loading NBT data");
            CrashReportSection crashReportSection = crashReport.addElement("NBT Tag");
            crashReportSection.add("Tag type", b);
            throw new CrashException(crashReport);
        }
    }
}

