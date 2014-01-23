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

public class em {
    public static ea a(InputStream var0) {
        DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(var0)));

        try {
            return a(var1, ek.a);
        } finally {
            var1.close();
        }
    }

    public static void a(ea var0, OutputStream var1) {
        DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

        try {
            a(var0, var2);
        } finally {
            var2.close();
        }
    }

    public static ea a(byte[] var0, ek var1) {
        DataInputStream var2 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var0))));

        try {
            return a(var2, var1);
        } finally {
            var2.close();
        }
    }

    public static byte[] a(ea var0) {
        ByteArrayOutputStream var1 = new ByteArrayOutputStream();
        DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

        try {
            a(var0, var2);
        } finally {
            var2.close();
        }

        return var1.toByteArray();
    }

    @Environment(EnvType.CLIENT)
    public static void a(ea var0, File var1) {
        File var2 = new File(var1.getAbsolutePath() + "_tmp");
        if (var2.exists()) {
            var2.delete();
        }

        b(var0, var2);
        if (var1.exists()) {
            var1.delete();
        }

        if (var1.exists()) {
            throw new IOException("Failed to delete " + var1);
        }

        var2.renameTo(var1);
    }

    @Environment(EnvType.CLIENT)
    public static void b(ea var0, File var1) {
        DataOutputStream var2 = new DataOutputStream(new FileOutputStream(var1));

        try {
            a(var0, var2);
        } finally {
            var2.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public static ea a(File var0) {
        if (!var0.exists()) {
            return null;
        }

        DataInputStream var1 = new DataInputStream(new FileInputStream(var0));

        try {
            return a(var1, ek.a);
        } finally {
            var1.close();
        }
    }

    public static ea a(DataInputStream var0) {
        return a(var0, ek.a);
    }

    public static ea a(DataInput var0, ek var1) {
        ep var2 = a(var0, 0, var1);
        if (var2 instanceof ea) {
            return (ea)var2;
        } else {
            throw new IOException("Root tag must be a named compound tag");
        }
    }

    public static void a(ea var0, DataOutput var1) {
        a((ep)var0, var1);
    }

    private static void a(ep var0, DataOutput var1) {
        var1.writeByte(var0.a());
        if (var0.a() != 0) {
            var1.writeUTF("");
            var0.a(var1);
        }
    }

    private static ep a(DataInput var0, int var1, ek var2) {
        byte var3 = var0.readByte();
        if (var3 == 0) {
            return new ee();
        }

        var0.readUTF();
        ep var4 = ep.a(var3);

        try {
            var4.a(var0, var1, var2);
            return var4;
        } catch (IOException var8) {
            b var6 = b.a(var8, "Loading NBT data");
            j var7 = var6.a("NBT Tag");
            var7.a("Tag name", "[UNNAMED TAG]");
            var7.a("Tag type", var3);
            throw new q(var6);
        }
    }
}

