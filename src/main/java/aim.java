import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aim {
    private ayw b;
    private ayw c;
    private aij d = new aij(this);
    private List e = Lists.newArrayList();

    protected aim() {
        this.e.add(aif.s);
        this.e.add(aif.p);
        this.e.add(aif.t);
        this.e.add(aif.H);
        this.e.add(aif.G);
        this.e.add(aif.J);
        this.e.add(aif.K);
    }

    public aim(long var1, ahx var3) {
        this();
        ayw[] var4 = ayw.a(var1, var3);
        this.b = var4[0];
        this.c = var4[1];
    }

    public aim(ahn var1) {
        this(var1.I(), var1.O().u());
    }

    public List a() {
        return this.e;
    }

    public aif a(cw var1) {
        return this.a(var1, null);
    }

    public aif a(cw var1, aif var2) {
        return this.d.a(var1.n(), var1.p(), var2);
    }

    public float[] a(float[] var1, int var2, int var3, int var4, int var5) {
        ayu.a();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new float[var4 * var5];
        }

        int[] var6 = this.c.a(var2, var3, var4, var5);

        for (int var7 = 0; var7 < var4 * var5; var7++) {
            try {
                float var8 = aif.a(var6[var7], aif.ac).h() / 65536.0F;
                if (var8 > 1.0F) {
                    var8 = 1.0F;
                }

                var1[var7] = var8;
            } catch (Throwable var11) {
                b var9 = b.a(var11, "Invalid Biome id");
                j var10 = var9.a("DownfallBlock");
                var10.a("biome id", var7);
                var10.a("downfalls[] size", var1.length);
                var10.a("x", var2);
                var10.a("z", var3);
                var10.a("w", var4);
                var10.a("h", var5);
                throw new q(var9);
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public float a(float var1, int var2) {
        return var1;
    }

    public aif[] a(aif[] var1, int var2, int var3, int var4, int var5) {
        ayu.a();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new aif[var4 * var5];
        }

        int[] var6 = this.b.a(var2, var3, var4, var5);

        try {
            for (int var7 = 0; var7 < var4 * var5; var7++) {
                var1[var7] = aif.a(var6[var7], aif.ac);
            }

            return var1;
        } catch (Throwable var10) {
            b var8 = b.a(var10, "Invalid Biome id");
            j var9 = var8.a("RawBiomeBlock");
            var9.a("biomes[] size", var1.length);
            var9.a("x", var2);
            var9.a("z", var3);
            var9.a("w", var4);
            var9.a("h", var5);
            throw new q(var8);
        }
    }

    public aif[] b(aif[] var1, int var2, int var3, int var4, int var5) {
        return this.a(var1, var2, var3, var4, var5, true);
    }

    public aif[] a(aif[] var1, int var2, int var3, int var4, int var5, boolean var6) {
        ayu.a();
        if (var1 == null || var1.length < var4 * var5) {
            var1 = new aif[var4 * var5];
        }

        if (var6 && var4 == 16 && var5 == 16 && (var2 & 15) == 0 && (var3 & 15) == 0) {
            aif[] var9 = this.d.c(var2, var3);
            System.arraycopy(var9, 0, var1, 0, var4 * var5);
            return var1;
        }

        int[] var7 = this.c.a(var2, var3, var4, var5);

        for (int var8 = 0; var8 < var4 * var5; var8++) {
            var1[var8] = aif.a(var7[var8], aif.ac);
        }

        return var1;
    }

    public boolean a(int var1, int var2, int var3, List var4) {
        ayu.a();
        int var5 = var1 - var3 >> 2;
        int var6 = var2 - var3 >> 2;
        int var7 = var1 + var3 >> 2;
        int var8 = var2 + var3 >> 2;
        int var9 = var7 - var5 + 1;
        int var10 = var8 - var6 + 1;
        int[] var11 = this.b.a(var5, var6, var9, var10);

        try {
            for (int var12 = 0; var12 < var9 * var10; var12++) {
                aif var16 = aif.d(var11[var12]);
                if (!var4.contains(var16)) {
                    return false;
                }
            }

            return true;
        } catch (Throwable var15) {
            b var13 = b.a(var15, "Invalid Biome id");
            j var14 = var13.a("Layer");
            var14.a("Layer", this.b.toString());
            var14.a("x", var1);
            var14.a("z", var2);
            var14.a("radius", var3);
            var14.a("allowed", var4);
            throw new q(var13);
        }
    }

    public cw a(int var1, int var2, int var3, List var4, Random var5) {
        ayu.a();
        int var6 = var1 - var3 >> 2;
        int var7 = var2 - var3 >> 2;
        int var8 = var1 + var3 >> 2;
        int var9 = var2 + var3 >> 2;
        int var10 = var8 - var6 + 1;
        int var11 = var9 - var7 + 1;
        int[] var12 = this.b.a(var6, var7, var10, var11);
        cw var13 = null;
        int var14 = 0;

        for (int var15 = 0; var15 < var10 * var11; var15++) {
            int var16 = var6 + var15 % var10 << 2;
            int var17 = var7 + var15 / var10 << 2;
            aif var18 = aif.d(var12[var15]);
            if (var4.contains(var18) && (var13 == null || var5.nextInt(var14 + 1) == 0)) {
                var13 = new cw(var16, 0, var17);
                var14++;
            }
        }

        return var13;
    }

    public void b() {
        this.d.a();
    }
}

