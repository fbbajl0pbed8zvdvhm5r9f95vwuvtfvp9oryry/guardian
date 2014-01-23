import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdk extends bde {
    private static final Logger a = LogManager.getLogger();
    private final bby f;
    private final List g = Lists.newArrayList();
    private final List h = Lists.newArrayList();
    private final List i = Lists.newArrayList();
    private int j;
    private boolean k;

    public bdk(bby var1) {
        this.f = var1;
    }

    public void a(int var1) {
        if (this.f.u.m != zk.c) {
            int var2 = this.i();
            boolean var3 = false;
            int var4 = 0;
            int var5 = this.i.size();
            float var6 = this.f.u.q * 0.9F + 0.1F;
            if (var5 > 0) {
                if (this.e()) {
                    var3 = true;
                }

                float var7 = this.h();
                int var8 = py.f(this.f() / var7);
                GL11.glPushMatrix();
                GL11.glTranslatef(2.0F, 20.0F, 0.0F);
                GL11.glScalef(var7, var7, 1.0F);

                for (int var9 = 0; var9 + this.j < this.i.size() && var9 < var2; var9++) {
                    bbu var10 = (bbu)this.i.get(var9 + this.j);
                    if (var10 != null) {
                        int var11 = var1 - var10.b();
                        if (var11 < 200 || var3) {
                            double var12 = var11 / 200.0;
                            var12 = 1.0 - var12;
                            var12 *= 10.0;
                            if (var12 < 0.0) {
                                var12 = 0.0;
                            }

                            if (var12 > 1.0) {
                                var12 = 1.0;
                            }

                            var12 *= var12;
                            int var14 = (int)(255.0 * var12);
                            if (var3) {
                                var14 = 255;
                            }

                            var14 = (int)(var14 * var6);
                            var4++;
                            if (var14 > 3) {
                                byte var15 = 0;
                                int var16 = -var9 * 9;
                                a(var15, var16 - 9, var15 + var8 + 4, var16, var14 / 2 << 24);
                                String var17 = var10.a().d();
                                this.f.l.a(var17, var15, var16 - 8, 16777215 + (var14 << 24));
                                GL11.glDisable(3008);
                            }
                        }
                    }
                }

                if (var3) {
                    int var18 = this.f.l.a;
                    GL11.glTranslatef(-3.0F, 0.0F, 0.0F);
                    int var19 = var5 * var18 + var5;
                    int var20 = var4 * var18 + var4;
                    int var24 = this.j * var20 / var5;
                    int var13 = var20 * var20 / var19;
                    if (var19 != var20) {
                        int var26 = var24 > 0 ? 170 : 96;
                        int var27 = this.k ? 13382451 : 3355562;
                        a(0, -var24, 2, -var24 - var13, var27 + (var26 << 24));
                        a(2, -var24, 1, -var24 - var13, 13421772 + (var26 << 24));
                    }
                }

                GL11.glPopMatrix();
            }
        }
    }

    public void a() {
        this.i.clear();
        this.h.clear();
        this.g.clear();
    }

    public void a(fv var1) {
        this.a(var1, 0);
    }

    public void a(fv var1, int var2) {
        this.a(var1, var2, this.f.r.c(), false);
        a.info("[CHAT] " + var1.c());
    }

    private String b(String var1) {
        return bby.B().u.n ? var1 : a.a(var1);
    }

    private void a(fv var1, int var2, int var3, boolean var4) {
        if (var2 != 0) {
            this.c(var2);
        }

        int var5 = py.d(this.f() / this.h());
        int var6 = 0;
        gc var7 = new gc("");
        ArrayList var8 = Lists.newArrayList();
        ArrayList var9 = Lists.newArrayList(var1);

        for (int var10 = 0; var10 < var9.size(); var10++) {
            fv var11 = (fv)var9.get(var10);
            String var12 = this.b(var11.b().k() + var11.e());
            int var13 = this.f.l.a(var12);
            gc var14 = new gc(var12);
            var14.a(var11.b().m());
            boolean var15 = false;
            if (var6 + var13 > var5) {
                String var16 = this.f.l.a(var12, var5 - var6, false);
                String var17 = var16.length() < var12.length() ? var12.substring(var16.length()) : null;
                if (var17 != null && var17.length() > 0) {
                    int var18 = var16.lastIndexOf(" ");
                    if (var18 >= 0 && this.f.l.a(var12.substring(0, var18)) > 0) {
                        var16 = var12.substring(0, var18);
                        var17 = var12.substring(var18);
                    }

                    gc var19 = new gc(var17);
                    var19.a(var11.b().m());
                    var9.add(var10 + 1, var19);
                }

                var12 = var16;
                var13 = this.f.l.a(var12);
                var14 = new gc(var12);
                var14.a(var11.b().m());
                var15 = true;
            }

            if (var6 + var13 <= var5) {
                var6 += var13;
                var7.a(var14);
            } else {
                var15 = true;
            }

            if (var15) {
                var8.add(var7);
                var6 = 0;
                var7 = new gc("");
            }
        }

        var8.add(var7);
        boolean var20 = this.e();

        for (fv var23 : var8) {
            if (var20 && this.j > 0) {
                this.k = true;
                this.b(1);
            }

            this.i.add(0, new bbu(var3, var23, var2));
        }

        while (this.i.size() > 100) {
            this.i.remove(this.i.size() - 1);
        }

        if (!var4) {
            this.h.add(0, new bbu(var3, var1, var2));

            while (this.h.size() > 100) {
                this.h.remove(this.h.size() - 1);
            }
        }
    }

    public void b() {
        this.i.clear();
        this.d();

        for (int var1 = this.h.size() - 1; var1 >= 0; var1--) {
            bbu var2 = (bbu)this.h.get(var1);
            this.a(var2.a(), var2.c(), var2.b(), true);
        }
    }

    public List c() {
        return this.g;
    }

    public void a(String var1) {
        if (this.g.isEmpty() || !((String)this.g.get(this.g.size() - 1)).equals(var1)) {
            this.g.add(var1);
        }
    }

    public void d() {
        this.j = 0;
        this.k = false;
    }

    public void b(int var1) {
        this.j += var1;
        int var2 = this.i.size();
        if (this.j > var2 - this.i()) {
            this.j = var2 - this.i();
        }

        if (this.j <= 0) {
            this.j = 0;
            this.k = false;
        }
    }

    public fv a(int var1, int var2) {
        if (!this.e()) {
            return null;
        }

        bdi var3 = new bdi(this.f, this.f.d, this.f.e);
        int var4 = var3.e();
        float var5 = this.h();
        int var6 = var1 / var4 - 3;
        int var7 = var2 / var4 - 27;
        var6 = py.d(var6 / var5);
        var7 = py.d(var7 / var5);
        if (var6 >= 0 && var7 >= 0) {
            int var8 = Math.min(this.i(), this.i.size());
            if (var6 <= py.d(this.f() / this.h()) && var7 < this.f.l.a * var8 + var8) {
                int var9 = var7 / this.f.l.a + this.j;
                if (var9 >= 0 && var9 < this.i.size()) {
                    bbu var10 = (bbu)this.i.get(var9);
                    int var11 = 0;

                    for (fv var13 : var10.a()) {
                        if (var13 instanceof gc) {
                            var11 += this.f.l.a(this.b(((gc)var13).g()));
                            if (var11 > var6) {
                                return var13;
                            }
                        }
                    }
                }

                return null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public boolean e() {
        return this.f.n instanceof bea;
    }

    public void c(int var1) {
        Iterator var2 = this.i.iterator();

        while (var2.hasNext()) {
            bbu var3 = (bbu)var2.next();
            if (var3.c() == var1) {
                var2.remove();
            }
        }

        var2 = this.h.iterator();

        while (var2.hasNext()) {
            bbu var5 = (bbu)var2.next();
            if (var5.c() == var1) {
                var2.remove();
                break;
            }
        }
    }

    public int f() {
        return a(this.f.u.D);
    }

    public int g() {
        return b(this.e() ? this.f.u.F : this.f.u.E);
    }

    public float h() {
        return this.f.u.C;
    }

    public static int a(float var0) {
        short var1 = 320;
        byte var2 = 40;
        return py.d(var0 * (var1 - var2) + var2);
    }

    public static int b(float var0) {
        short var1 = 180;
        byte var2 = 20;
        return py.d(var0 * (var1 - var2) + var2);
    }

    public int i() {
        return this.g() / 9;
    }
}

