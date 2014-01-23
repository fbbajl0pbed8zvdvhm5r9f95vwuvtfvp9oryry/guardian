import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bvv implements qu {
    private final String i;
    protected List a = Lists.newArrayList();
    private bxp j;
    protected boolean b;
    private boolean k;
    protected int c;
    protected int d;
    protected int e;
    protected int f;
    private float l;
    private float m;
    private float n;
    private float o;
    protected int g;
    protected int h;

    protected bvv(String var1) {
        this.i = var1;
    }

    public void a(int var1, int var2, int var3, int var4, boolean var5) {
        this.c = var3;
        this.d = var4;
        this.b = var5;
        float var6 = (float)(0.01F / var1);
        float var7 = (float)(0.01F / var2);
        this.l = var3 / (float)var1 + var6;
        this.m = (var3 + this.e) / (float)var1 - var6;
        this.n = (float)var4 / var2 + var7;
        this.o = (float)(var4 + this.f) / var2 - var7;
        if (this.k) {
            float var8 = 8.0F / var1;
            float var9 = 8.0F / var2;
            this.l += var8;
            this.m -= var8;
            this.n += var9;
            this.o -= var9;
        }
    }

    public void a(bvv var1) {
        this.c = var1.c;
        this.d = var1.d;
        this.e = var1.e;
        this.f = var1.f;
        this.b = var1.b;
        this.l = var1.l;
        this.m = var1.m;
        this.n = var1.n;
        this.o = var1.o;
    }

    public int h() {
        return this.c;
    }

    public int i() {
        return this.d;
    }

    @Override
    public int a() {
        return this.e;
    }

    @Override
    public int b() {
        return this.f;
    }

    @Override
    public float c() {
        return this.l;
    }

    @Override
    public float d() {
        return this.m;
    }

    @Override
    public float a(double var1) {
        float var3 = this.m - this.l;
        return this.l + var3 * (float)var1 / 16.0F;
    }

    @Override
    public float e() {
        return this.n;
    }

    @Override
    public float f() {
        return this.o;
    }

    @Override
    public float b(double var1) {
        float var3 = this.o - this.n;
        return this.n + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String g() {
        return this.i;
    }

    public void j() {
        this.h++;
        if (this.h >= this.j.a(this.g)) {
            int var1 = this.j.c(this.g);
            int var2 = this.j.c() == 0 ? this.a.size() : this.j.c();
            this.g = (this.g + 1) % var2;
            this.h = 0;
            int var3 = this.j.c(this.g);
            if (var1 != var3 && var3 >= 0 && var3 < this.a.size()) {
                bwa.a((int[][])this.a.get(var3), this.e, this.f, this.c, this.d, false, false);
            }
        }
    }

    public int[][] a(int var1) {
        return (int[][])this.a.get(var1);
    }

    public int k() {
        return this.a.size();
    }

    public void b(int var1) {
        this.e = var1;
    }

    public void c(int var1) {
        this.f = var1;
    }

    public void a(BufferedImage[] var1, bxp var2, boolean var3) {
        this.n();
        this.k = var3;
        int var4 = var1[0].getWidth();
        int var5 = var1[0].getHeight();
        this.e = var4;
        this.f = var5;
        if (var3) {
            this.e += 16;
            this.f += 16;
        }

        int[][] var6 = new int[var1.length][];

        for (int var7 = 0; var7 < var1.length; var7++) {
            BufferedImage var8 = var1[var7];
            if (var8 != null) {
                if (var7 > 0 && (var8.getWidth() != var4 >> var7 || var8.getHeight() != var5 >> var7)) {
                    throw new RuntimeException(
                        String.format(
                            "Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d",
                            var7,
                            var8.getWidth(),
                            var8.getHeight(),
                            var4 >> var7,
                            var5 >> var7
                        )
                    );
                }

                var6[var7] = new int[var8.getWidth() * var8.getHeight()];
                var8.getRGB(0, 0, var8.getWidth(), var8.getHeight(), var6[var7], 0, var8.getWidth());
            }
        }

        if (var2 == null) {
            if (var5 != var4) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }

            this.a(var6);
            this.a.add(this.a(var6, var4, var5));
        } else {
            int var12 = var5 / var4;
            int var13 = var4;
            int var9 = var4;
            this.f = this.e;
            if (var2.c() > 0) {
                for (int var11 : var2.e()) {
                    if (var11 >= var12) {
                        throw new RuntimeException("invalid frameindex " + var11);
                    }

                    this.e(var11);
                    this.a.set(var11, this.a(a(var6, var13, var9, var11), var13, var9));
                }

                this.j = var2;
            } else {
                ArrayList var14 = Lists.newArrayList();

                for (int var15 = 0; var15 < var12; var15++) {
                    this.a.add(this.a(a(var6, var13, var9, var15), var13, var9));
                    var14.add(new bxo(var15, -1));
                }

                this.j = new bxp(var14, this.e, this.f, var2.d());
            }
        }
    }

    public void d(int var1) {
        ArrayList var2 = Lists.newArrayList();

        for (int var3 = 0; var3 < this.a.size(); var3++) {
            int[][] var4 = (int[][])this.a.get(var3);
            if (var4 != null) {
                try {
                    var2.add(bwa.a(var1, this.e, var4));
                } catch (Throwable var8) {
                    b var6 = b.a(var8, "Generating mipmaps for frame");
                    j var7 = var6.a("Frame being iterated");
                    var7.a("Frame index", var3);
                    var7.a("Frame sizes", new bvw(this, var4));
                    throw new q(var6);
                }
            }
        }

        this.a(var2);
    }

    private void a(int[][] var1) {
        int[] var2 = var1[0];
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;

        for (int var7 = 0; var7 < var2.length; var7++) {
            if ((var2[var7] & 0xFF000000) != 0) {
                var4 += var2[var7] >> 16 & 0xFF;
                var5 += var2[var7] >> 8 & 0xFF;
                var6 += var2[var7] >> 0 & 0xFF;
                var3++;
            }
        }

        if (var3 != 0) {
            var4 /= var3;
            var5 /= var3;
            var6 /= var3;

            for (int var11 = 0; var11 < var2.length; var11++) {
                if ((var2[var11] & 0xFF000000) == 0) {
                    var2[var11] = var4 << 16 | var5 << 8 | var6;
                }
            }
        }
    }

    private int[][] a(int[][] var1, int var2, int var3) {
        if (!this.k) {
            return var1;
        }

        int[][] var4 = new int[var1.length][];

        for (int var5 = 0; var5 < var1.length; var5++) {
            int[] var6 = var1[var5];
            if (var6 != null) {
                int[] var7 = new int[(var2 + 16 >> var5) * (var3 + 16 >> var5)];
                System.arraycopy(var6, 0, var7, 0, var6.length);
                var4[var5] = bwa.a(var7, var2 >> var5, var3 >> var5, 8 >> var5);
            }
        }

        return var4;
    }

    private void e(int var1) {
        if (this.a.size() <= var1) {
            for (int var2 = this.a.size(); var2 <= var1; var2++) {
                this.a.add(null);
            }
        }
    }

    private static int[][] a(int[][] var0, int var1, int var2, int var3) {
        int[][] var4 = new int[var0.length][];

        for (int var5 = 0; var5 < var0.length; var5++) {
            int[] var6 = var0[var5];
            if (var6 != null) {
                var4[var5] = new int[(var1 >> var5) * (var2 >> var5)];
                System.arraycopy(var6, var3 * var4[var5].length, var4[var5], 0, var4[var5].length);
            }
        }

        return var4;
    }

    public void l() {
        this.a.clear();
    }

    public boolean m() {
        return this.j != null;
    }

    public void a(List var1) {
        this.a = var1;
    }

    private void n() {
        this.j = null;
        this.a(Lists.newArrayList());
        this.g = 0;
        this.h = 0;
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{name='"
            + this.i
            + '\''
            + ", frameCount="
            + this.a.size()
            + ", rotated="
            + this.b
            + ", x="
            + this.c
            + ", y="
            + this.d
            + ", height="
            + this.f
            + ", width="
            + this.e
            + ", u0="
            + this.l
            + ", u1="
            + this.m
            + ", v0="
            + this.n
            + ", v1="
            + this.o
            + '}';
    }
}

