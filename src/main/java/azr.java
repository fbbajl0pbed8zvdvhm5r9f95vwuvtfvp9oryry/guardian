import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class azr extends azu {
    public int a;
    public int b;
    public byte c;
    public byte d;
    public byte[] e = new byte[16384];
    public List f = Lists.newArrayList();
    private Map i = Maps.newHashMap();
    public Map g = Maps.newLinkedHashMap();

    public azr(String var1) {
        super(var1);
    }

    @Override
    public void a(ea var1) {
        this.c = var1.d("dimension");
        this.a = var1.f("xCenter");
        this.b = var1.f("zCenter");
        this.d = var1.d("scale");
        if (this.d < 0) {
            this.d = 0;
        }

        if (this.d > 4) {
            this.d = 4;
        }

        short var2 = var1.e("width");
        short var3 = var1.e("height");
        if (var2 == 128 && var3 == 128) {
            this.e = var1.k("colors");
        } else {
            byte[] var4 = var1.k("colors");
            this.e = new byte[16384];
            int var5 = (128 - var2) / 2;
            int var6 = (128 - var3) / 2;

            for (int var7 = 0; var7 < var3; var7++) {
                int var8 = var7 + var6;
                if (var8 >= 0 || var8 < 128) {
                    for (int var9 = 0; var9 < var2; var9++) {
                        int var10 = var9 + var5;
                        if (var10 >= 0 || var10 < 128) {
                            this.e[var10 + var8 * 128] = var4[var9 + var7 * var2];
                        }
                    }
                }
            }
        }
    }

    @Override
    public void b(ea var1) {
        var1.a("dimension", this.c);
        var1.a("xCenter", this.a);
        var1.a("zCenter", this.b);
        var1.a("scale", this.d);
        var1.a("width", (short)128);
        var1.a("height", (short)128);
        var1.a("colors", this.e);
    }

    public void a(zh var1, ado var2) {
        if (!this.i.containsKey(var1)) {
            azs var3 = new azs(this, var1);
            this.i.put(var1, var3);
            this.f.add(var3);
        }

        if (!var1.bm.c(var2)) {
            this.g.remove(var1.b_());
        }

        for (int var6 = 0; var6 < this.f.size(); var6++) {
            azs var4 = (azs)this.f.get(var6);
            if (!var4.a.K && (var4.a.bm.c(var2) || var2.A())) {
                if (!var2.A() && var4.a.ap == this.c) {
                    this.a(0, var4.a.o, var4.a.b_(), var4.a.s, var4.a.u, var4.a.y);
                }
            } else {
                this.i.remove(var4.a);
                this.f.remove(var4);
            }
        }

        if (var2.A()) {
            this.a(1, var1.o, "frame-" + var2.B().A(), var2.B().b, var2.B().d, var2.B().a.b() * 90);
        }

        if (var2.p() && var2.q().b("Decorations", 9)) {
            ei var7 = var2.q().c("Decorations", 10);

            for (int var8 = 0; var8 < var7.c(); var8++) {
                ea var5 = var7.b(var8);
                if (!this.g.containsKey(var5.j("id"))) {
                    this.a(var5.d("type"), var1.o, var5.j("id"), var5.i("x"), var5.i("z"), var5.i("rot"));
                }
            }
        }
    }

    private void a(int var1, ahn var2, String var3, double var4, double var6, double var8) {
        int var10 = 1 << this.d;
        float var11 = (float)(var4 - this.a) / var10;
        float var12 = (float)(var6 - this.b) / var10;
        byte var13 = (byte)(var11 * 2.0F + 0.5);
        byte var14 = (byte)(var12 * 2.0F + 0.5);
        byte var16 = 63;
        byte var15;
        if (var11 >= -var16 && var12 >= -var16 && var11 <= var16 && var12 <= var16) {
            var8 += var8 < 0.0 ? -8.0 : 8.0;
            var15 = (byte)(var8 * 16.0 / 360.0);
            if (this.c < 0) {
                int var17 = (int)(var2.O().g() / 10L);
                var15 = (byte)(var17 * var17 * 34187121 + var17 * 121 >> 15 & 15);
            }
        } else {
            if (!(Math.abs(var11) < 320.0F) || !(Math.abs(var12) < 320.0F)) {
                this.g.remove(var3);
                return;
            }

            var1 = 6;
            var15 = 0;
            if (var11 <= -var16) {
                var13 = (byte)(var16 * 2 + 2.5);
            }

            if (var12 <= -var16) {
                var14 = (byte)(var16 * 2 + 2.5);
            }

            if (var11 >= var16) {
                var13 = (byte)(var16 * 2 + 1);
            }

            if (var12 >= var16) {
                var14 = (byte)(var16 * 2 + 1);
            }
        }

        this.g.put(var3, new azt(this, (byte)var1, var13, var14, var15));
    }

    public byte[] a(ado var1, ahn var2, zh var3) {
        azs var4 = (azs)this.i.get(var3);
        return var4 == null ? null : var4.a(var1);
    }

    public void a(int var1, int var2, int var3) {
        super.c();

        for (int var4 = 0; var4 < this.f.size(); var4++) {
            azs var5 = (azs)this.f.get(var4);
            if (var5.b[var1] < 0 || var5.b[var1] > var2) {
                var5.b[var1] = var2;
            }

            if (var5.c[var1] < 0 || var5.c[var1] < var3) {
                var5.c[var1] = var3;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void a(byte[] var1) {
        if (var1[0] == 0) {
            int var2 = var1[1] & 255;
            int var3 = var1[2] & 255;

            for (int var4 = 0; var4 < var1.length - 3; var4++) {
                this.e[(var4 + var3) * 128 + var2] = var1[var4 + 3];
            }

            this.c();
        } else if (var1[0] == 1) {
            this.g.clear();

            for (int var7 = 0; var7 < (var1.length - 1) / 3; var7++) {
                byte var8 = (byte)(var1[var7 * 3 + 1] >> 4);
                byte var9 = var1[var7 * 3 + 2];
                byte var5 = var1[var7 * 3 + 3];
                byte var6 = (byte)(var1[var7 * 3 + 1] & 15);
                this.g.put("icon-" + var7, new azt(this, var8, var9, var5, var6));
            }
        } else if (var1[0] == 2) {
            this.d = var1[1];
        }
    }

    public azs a(zh var1) {
        azs var2 = (azs)this.i.get(var1);
        if (var2 == null) {
            var2 = new azs(this, var1);
            this.i.put(var1, var2);
            this.f.add(var2);
        }

        return var2;
    }
}

