import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hl extends gf {
    private int a;
    private int b;
    private int c;
    private int d;
    private byte[] e;
    private byte[] f;
    private boolean g;
    private int h;
    private static byte[] i = new byte[196864];

    public hl() {
    }

    public hl(aqz var1, boolean var2, int var3) {
        this.a = var1.a;
        this.b = var1.b;
        this.g = var2;
        hm var4 = a(var1, var2, var3);
        Deflater var5 = new Deflater(-1);
        this.d = var4.c;
        this.c = var4.b;

        try {
            this.f = var4.a;
            var5.setInput(var4.a, 0, var4.a.length);
            var5.finish();
            this.e = new byte[var4.a.length];
            this.h = var5.deflate(this.e);
        } finally {
            var5.end();
        }
    }

    public static int c() {
        return 196864;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
        this.b = var1.readInt();
        this.g = var1.readBoolean();
        this.c = var1.readShort();
        this.d = var1.readShort();
        this.h = var1.readInt();
        if (i.length < this.h) {
            i = new byte[this.h];
        }

        var1.readBytes(i, 0, this.h);
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            var2 += this.c >> var3 & 1;
        }

        int var11 = 12288 * var2;
        if (this.g) {
            var11 += 256;
        }

        this.f = new byte[var11];
        Inflater var4 = new Inflater();
        var4.setInput(i, 0, this.h);

        try {
            var4.inflate(this.f);
        } catch (DataFormatException var9) {
            throw new IOException("Bad compressed data format");
        } finally {
            var4.end();
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
        var1.writeInt(this.b);
        var1.writeBoolean(this.g);
        var1.writeShort((short)(this.c & 65535));
        var1.writeShort((short)(this.d & 65535));
        var1.writeInt(this.h);
        var1.writeBytes(this.e, 0, this.h);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("x=%d, z=%d, full=%b, sects=%d, add=%d, size=%d", this.a, this.b, this.g, this.c, this.d, this.h);
    }

    @Environment(EnvType.CLIENT)
    public byte[] d() {
        return this.f;
    }

    public static hm a(aqz var0, boolean var1, int var2) {
        int var3 = 0;
        arc[] var4 = var0.h();
        int var5 = 0;
        hm var6 = new hm();
        byte[] var7 = i;

        for (int var8 = 0; var8 < var4.length; var8++) {
            if (var4[var8] != null && (!var1 || !var4[var8].a()) && (var2 & 1 << var8) != 0) {
                var6.b |= 1 << var8;
                if (var4[var8].i() != null) {
                    var6.c |= 1 << var8;
                    var5++;
                }
            }
        }

        for (int var10 = 0; var10 < var4.length; var10++) {
            if (var4[var10] != null && (!var1 || !var4[var10].a()) && (var2 & 1 << var10) != 0) {
                byte[] var9 = var4[var10].g();
                System.arraycopy(var9, 0, var7, var3, var9.length);
                var3 += var9.length;
            }
        }

        for (int var11 = 0; var11 < var4.length; var11++) {
            if (var4[var11] != null && (!var1 || !var4[var11].a()) && (var2 & 1 << var11) != 0) {
                aqx var16 = var4[var11].j();
                System.arraycopy(var16.b(), 0, var7, var3, var16.b().length);
                var3 += var16.b().length;
            }
        }

        for (int var12 = 0; var12 < var4.length; var12++) {
            if (var4[var12] != null && (!var1 || !var4[var12].a()) && (var2 & 1 << var12) != 0) {
                aqx var17 = var4[var12].k();
                System.arraycopy(var17.b(), 0, var7, var3, var17.b().length);
                var3 += var17.b().length;
            }
        }

        if (!var0.p().s.p()) {
            for (int var13 = 0; var13 < var4.length; var13++) {
                if (var4[var13] != null && (!var1 || !var4[var13].a()) && (var2 & 1 << var13) != 0) {
                    aqx var18 = var4[var13].l();
                    System.arraycopy(var18.b(), 0, var7, var3, var18.b().length);
                    var3 += var18.b().length;
                }
            }
        }

        if (var5 > 0) {
            for (int var14 = 0; var14 < var4.length; var14++) {
                if (var4[var14] != null && (!var1 || !var4[var14].a()) && var4[var14].i() != null && (var2 & 1 << var14) != 0) {
                    aqx var19 = var4[var14].i();
                    System.arraycopy(var19.b(), 0, var7, var3, var19.b().length);
                    var3 += var19.b().length;
                }
            }
        }

        if (var1) {
            byte[] var15 = var0.k();
            System.arraycopy(var15, 0, var7, var3, var15.length);
            var3 += var15.length;
        }

        var6.a = new byte[var3];
        System.arraycopy(var7, 0, var6.a, 0, var3);
        return var6;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int h() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public boolean i() {
        return this.g;
    }
}

