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

    /**
     * {@return a new input stream that decompresses the input {@code stream}}
     */
    private static DataInputStream decompress(InputStream stream) throws IOException {
        return new DataInputStream(new FixedBufferInputStream(new GZIPInputStream(stream)));
    }

    public static NbtCompound readCompressed(InputStream stream) throws IOException {
        try (DataInputStream dataInputStream = decompress(stream)) {
            return read(dataInputStream, NbtTagSizeTracker.EMPTY);
        }
    }

    /**
     * Scans the compressed NBT file using {@code scanner}.
     * 
     * @apiNote This method does not return the scan result; the user is expected
     * to call the appropriate method of the {@link NbtScanner} subclasses, such as
     * {@link net.minecraft.nbt.scanner.NbtCollector#getRoot()}.
     * 
     * @see #scanCompressed(InputStream, NbtScanner)
     */
    public static void scanCompressed(File file, NbtScanner scanner) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            scanCompressed(inputStream, scanner);
        }
    }

    /**
     * Scans the compressed NBT stream using {@code scanner}.
     * 
     * @apiNote This method does not return the scan result; the user is expected
     * to call the appropriate method of the {@link NbtScanner} subclasses, such as
     * {@link net.minecraft.nbt.scanner.NbtCollector#getRoot()}.
     * 
     * @see #scanCompressed(File, NbtScanner)
     */
    public static void scanCompressed(InputStream stream, NbtScanner scanner) throws IOException {
        try (DataInputStream dataInputStream = decompress(stream)) {
            scan(dataInputStream, scanner);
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

    public static void scan(DataInput input, NbtScanner scanner) throws IOException {
        NbtType<?> nbtType = NbtTypes.byId(input.readByte());
        if (nbtType == NbtEnd.TYPE) {
            if (scanner.start(NbtEnd.TYPE) == NbtScanner.Result.CONTINUE) {
                scanner.visitEnd();
            }
        } else {
            switch (scanner.start(nbtType)) {
                case HALT:
                default:
                    break;
                case BREAK:
                    NbtString.skip(input);
                    nbtType.skip(input);
                    break;
                case CONTINUE:
                    NbtString.skip(input);
                    nbtType.doAccept(input, scanner);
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

