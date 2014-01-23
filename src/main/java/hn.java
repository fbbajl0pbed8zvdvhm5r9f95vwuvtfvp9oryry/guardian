import java.io.IOException;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hn extends gf {
    private int[] a;
    private int[] b;
    private int[] c;
    private int[] d;
    private byte[] e;
    private byte[][] f;
    private int g;
    private boolean h;
    private static byte[] i = new byte[0];

    public hn() {
    }

    public hn(List var1) {
        int var2 = var1.size();
        this.a = new int[var2];
        this.b = new int[var2];
        this.c = new int[var2];
        this.d = new int[var2];
        this.f = new byte[var2][];
        this.h = !var1.isEmpty() && !((aqz)var1.get(0)).p().s.p();
        int var3 = 0;

        for (int var4 = 0; var4 < var2; var4++) {
            aqz var5 = (aqz)var1.get(var4);
            hm var6 = hl.a(var5, true, 65535);
            if (i.length < var3 + var6.a.length) {
                byte[] var7 = new byte[var3 + var6.a.length];
                System.arraycopy(i, 0, var7, 0, i.length);
                i = var7;
            }

            System.arraycopy(var6.a, 0, i, var3, var6.a.length);
            var3 += var6.a.length;
            this.a[var4] = var5.a;
            this.b[var4] = var5.b;
            this.c[var4] = var6.b;
            this.d[var4] = var6.c;
            this.f[var4] = var6.a;
        }

        Deflater var11 = new Deflater(-1);

        try {
            var11.setInput(i, 0, var3);
            var11.finish();
            this.e = new byte[var3];
            this.g = var11.deflate(this.e);
        } finally {
            var11.end();
        }
    }

    public static int c() {
        return 5;
    }

    @Override
    public void a(fk var1) {
        short var2 = var1.readShort();
        this.g = var1.readInt();
        this.h = var1.readBoolean();
        this.a = new int[var2];
        this.b = new int[var2];
        this.c = new int[var2];
        this.d = new int[var2];
        this.f = new byte[var2][];
        if (i.length < this.g) {
            i = new byte[this.g];
        }

        var1.readBytes(i, 0, this.g);
        byte[] var3 = new byte[hl.c() * var2];
        Inflater var4 = new Inflater();
        var4.setInput(i, 0, this.g);

        try {
            var4.inflate(var3);
        } catch (DataFormatException var12) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var2; var6++) {
            this.a[var6] = var1.readInt();
            this.b[var6] = var1.readInt();
            this.c[var6] = var1.readShort();
            this.d[var6] = var1.readShort();
            int var7 = 0;
            int var8 = 0;

            for (int var9 = 0; var9 < 16; var9++) {
                var7 += this.c[var6] >> var9 & 1;
                var8 += this.d[var6] >> var9 & 1;
            }

            int var14 = 2048 * 4 * var7 + 256;
            var14 += 2048 * var8;
            if (this.h) {
                var14 += 2048 * var7;
            }

            this.f[var6] = new byte[var14];
            System.arraycopy(var3, var5, this.f[var6], 0, var14);
            var5 += var14;
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeShort(this.a.length);
        var1.writeInt(this.g);
        var1.writeBoolean(this.h);
        var1.writeBytes(this.e, 0, this.g);

        for (int var2 = 0; var2 < this.a.length; var2++) {
            var1.writeInt(this.a[var2]);
            var1.writeInt(this.b[var2]);
            var1.writeShort((short)(this.c[var2] & 65535));
            var1.writeShort((short)(this.d[var2] & 65535));
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int a(int var1) {
        return this.a[var1];
    }

    @Environment(EnvType.CLIENT)
    public int b(int var1) {
        return this.b[var1];
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a.length;
    }

    @Environment(EnvType.CLIENT)
    public byte[] c(int var1) {
        return this.f[var1];
    }

    @Override
    public String b() {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < this.a.length; var2++) {
            if (var2 > 0) {
                var1.append(", ");
            }

            var1.append(
                String.format("{x=%d, z=%d, sections=%d, adds=%d, data=%d}", this.a[var2], this.b[var2], this.c[var2], this.d[var2], this.f[var2].length)
            );
        }

        return String.format("size=%d, chunks=%d[%s]", this.g, this.a.length, var1);
    }

    @Environment(EnvType.CLIENT)
    public int[] e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int[] f() {
        return this.d;
    }
}

