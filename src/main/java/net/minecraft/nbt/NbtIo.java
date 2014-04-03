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
import net.minecraft.util.crash.CrashReportSection;

public class NbtIo {
    public static NbtCompound readCompressed(InputStream var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(var0)));

        try {
            return method_7362(var1);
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

    public static NbtCompound method_7366(byte[] var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var0))));

        try {
            return method_7362(var1);
        } finally {
            var1.close();
        }
    }

    public static byte[] writeCompressed(NbtCompound var0) {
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
    public static void safeWrite(NbtCompound var0, File var1) {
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
    public static NbtCompound method_7365(File var0) {
        if (!var0.exists()) {
            return null;
        }

        DataInputStream var1 = new DataInputStream(new FileInputStream(var0));

        try {
            return method_7362(var1);
        } finally {
            var1.close();
        }
    }

    public static NbtCompound method_7362(DataInput var0) {
        NbtElement var1 = method_7361(var0, 0);
        if (var1 instanceof NbtCompound) {
            return (NbtCompound)var1;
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

    private static NbtElement method_7361(DataInput var0, int var1) {
        byte var2 = var0.readByte();
        if (var2 == 0) {
            return new NbtEnd();
        }

        var0.readUTF();
        NbtElement var3 = NbtElement.createFromType(var2);

        try {
            var3.read(var0, var1);
            return var3;
        } catch (IOException var7) {
            CrashReport var5 = CrashReport.create(var7, "Loading NBT data");
            CrashReportSection var6 = var5.addElement("NBT Tag");
            var6.add("Tag name", "[UNNAMED TAG]");
            var6.add("Tag type", var2);
            throw new CrashException(var5);
        }
    }
}

