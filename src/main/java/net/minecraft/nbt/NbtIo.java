package net.minecraft.nbt;

import java.io.BufferedInputStream;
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

public class NbtIo {
    public static NbtCompound readCompressed(InputStream var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(var0)));

        try {
            return read(var1);
        } finally {
            var1.close();
        }
    }

    public static void writeCompressed(NbtCompound var0, OutputStream var1) {
        DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

        try {
            method_1345(var0, var2);
        } finally {
            var2.close();
        }
    }

    public static NbtCompound readCompressed(byte[] var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var0))));

        try {
            return read(var1);
        } finally {
            var1.close();
        }
    }

    public static byte[] writeCompressed(NbtCompound var0) {
        ByteArrayOutputStream var1 = new ByteArrayOutputStream();
        DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

        try {
            method_1345(var0, var2);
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
            method_1345(var0, var2);
        } finally {
            var2.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public static NbtCompound method_1349(File var0) {
        if (!var0.exists()) {
            return null;
        }

        DataInputStream var1 = new DataInputStream(new FileInputStream(var0));

        try {
            return read(var1);
        } finally {
            var1.close();
        }
    }

    public static NbtCompound read(DataInput var0) {
        NbtElement var1 = NbtElement.readNbt(var0);
        if (var1 instanceof NbtCompound) {
            return (NbtCompound)var1;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void method_1345(NbtCompound var0, DataOutput var1) {
        NbtElement.writeNbt(var0, var1);
    }
}

