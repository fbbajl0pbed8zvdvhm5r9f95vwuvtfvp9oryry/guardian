package net.minecraft.nbt;

import java.io.BufferedInputStream;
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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public class NbtIo {
    public static NbtCompound readCompressed(InputStream inputStream) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(new GZIPInputStream(inputStream)));

        try {
            return read(dataInputStream, NbtReadLimiter.UNLIMITED);
        } finally {
            dataInputStream.close();
        }
    }

    public static void writeCompressed(NbtCompound nbtCompound, OutputStream outputStream) throws IOException {
        DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(outputStream)));

        try {
            write(nbtCompound, dataOutputStream);
        } finally {
            dataOutputStream.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public static void writeSafely(NbtCompound nbtCompound, File file) throws IOException {
        File file2 = new File(file.getAbsolutePath() + "_tmp");
        if (file2.exists()) {
            file2.delete();
        }

        write(nbtCompound, file2);
        if (file.exists()) {
            file.delete();
        }

        if (file.exists()) {
            throw new IOException("Failed to delete " + file);
        }

        file2.renameTo(file);
    }

    @Environment(EnvType.CLIENT)
    public static void write(NbtCompound nbtCompound, File file) throws IOException {
        DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));

        try {
            write(nbtCompound, dataOutputStream);
        } finally {
            dataOutputStream.close();
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static NbtCompound read(File file) throws IOException {
        if (!file.exists()) {
            return null;
        }

        DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));

        try {
            return read(dataInputStream, NbtReadLimiter.UNLIMITED);
        } finally {
            dataInputStream.close();
        }
    }

    public static NbtCompound read(DataInputStream dataInputStream) throws IOException {
        return read(dataInputStream, NbtReadLimiter.UNLIMITED);
    }

    public static NbtCompound read(DataInput dataInput, NbtReadLimiter nbtReadLimiter) throws IOException {
        NbtElement nbtElement = read(dataInput, 0, nbtReadLimiter);
        if (nbtElement instanceof NbtCompound) {
            return (NbtCompound)nbtElement;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void write(NbtCompound nbtCompound, DataOutput dataOutput) throws IOException {
        write((NbtElement)nbtCompound, dataOutput);
    }

    private static void write(NbtElement nbtElement, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(nbtElement.getType());
        if (nbtElement.getType() != 0) {
            dataOutput.writeUTF("");
            nbtElement.write(dataOutput);
        }
    }

    private static NbtElement read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        byte b = dataInput.readByte();
        if (b == 0) {
            return new NbtEnd();
        }

        dataInput.readUTF();
        NbtElement nbtElement = NbtElement.create(b);

        try {
            nbtElement.read(dataInput, i, nbtReadLimiter);
            return nbtElement;
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.of(iOException, "Loading NBT data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.add("Tag name", "[UNNAMED TAG]");
            crashReportCategory.add("Tag type", b);
            throw new CrashException(crashReport);
        }
    }
}

