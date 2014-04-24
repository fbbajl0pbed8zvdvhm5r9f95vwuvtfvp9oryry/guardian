package net.minecraft.nbt;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public class NbtIo {
    public static NbtCompound readCompressed(InputStream var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(var0)));

        try {
            return read(var1, NbtReadLimiter.UNLIMITED);
        } finally {
            var1.close();
        }
    }

    public static void writeCompressed(NbtCompound var0, OutputStream var1) {
        DataOutputStream var2 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(var1)));

        try {
            write(var0, var2);
        } finally {
            var2.close();
        }
    }

    public static NbtCompound read(byte[] var0, NbtReadLimiter var1) {
        DataInputStream var2 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var0))));

        try {
            return read(var2, var1);
        } finally {
            var2.close();
        }
    }

    public static byte[] write(NbtCompound var0) {
        ByteArrayOutputStream var1 = new ByteArrayOutputStream();
        DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

        try {
            write(var0, var2);
        } finally {
            var2.close();
        }

        return var1.toByteArray();
    }

    @Environment(EnvType.CLIENT)
    public static void writeSafely(NbtCompound var0, File var1) {
        File var2 = new File(var1.getAbsolutePath() + "_tmp");
        if (var2.exists()) {
            var2.delete();
        }

        write(var0, var2);
        if (var1.exists()) {
            var1.delete();
        }

        if (var1.exists()) {
            throw new IOException("Failed to delete " + var1);
        }

        var2.renameTo(var1);
    }

    @Environment(EnvType.CLIENT)
    public static void write(NbtCompound var0, File var1) {
        DataOutputStream var2 = new DataOutputStream(new FileOutputStream(var1));

        try {
            write(var0, var2);
        } finally {
            var2.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public static NbtCompound read(File var0) {
        if (!var0.exists()) {
            return null;
        }

        DataInputStream var1 = new DataInputStream(new FileInputStream(var0));

        try {
            return read(var1, NbtReadLimiter.UNLIMITED);
        } finally {
            var1.close();
        }
    }

    public static NbtCompound read(DataInputStream var0) {
        return read(var0, NbtReadLimiter.UNLIMITED);
    }

    public static NbtCompound read(DataInput var0, NbtReadLimiter var1) {
        NbtElement var2 = read(var0, 0, var1);
        if (var2 instanceof NbtCompound) {
            return (NbtCompound)var2;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void write(NbtCompound var0, DataOutput var1) {
        write((NbtElement)var0, var1);
    }

    private static void write(NbtElement var0, DataOutput var1) {
        var1.writeByte(var0.getType());
        if (var0.getType() != 0) {
            var1.writeUTF("");
            var0.write(var1);
        }
    }

    private static NbtElement read(DataInput var0, int var1, NbtReadLimiter var2) {
        byte var3 = var0.readByte();
        if (var3 == 0) {
            return new NbtEnd();
        }

        var0.readUTF();
        NbtElement var4 = NbtElement.create(var3);

        try {
            var4.read(var0, var1, var2);
            return var4;
        } catch (IOException var8) {
            CrashReport var6 = CrashReport.of(var8, "Loading NBT data");
            CrashReportCategory var7 = var6.addCategory("NBT Tag");
            var7.add("Tag name", "[UNNAMED TAG]");
            var7.add("Tag type", var3);
            throw new CrashException(var6);
        }
    }
}

