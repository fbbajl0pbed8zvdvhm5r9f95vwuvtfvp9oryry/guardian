import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bte {
    private Map q = Maps.newHashMap();
    public static bte a = new bte();
    private bdc r;
    public static double b;
    public static double c;
    public static double d;
    public bvx e;
    public bpn f;
    public ahn g;
    public sr h;
    public ru i;
    public float j;
    public float k;
    public bcr l;
    public double m;
    public double n;
    public double o;
    public static boolean p;

    private bte() {
        this.q.put(xz.class, new bsw());
        this.q.put(yo.class, new bun());
        this.q.put(wn.class, new buf(new blk(), new blk(0.5F), 0.7F));
        this.q.put(wo.class, new bui(new blp(), new blo(), 0.7F));
        this.q.put(wg.class, new bsy(new bkx(), 0.7F));
        this.q.put(wl.class, new buc(new bkx(), 0.7F));
        this.q.put(wu.class, new buw(new bmf(), new bmf(), 0.5F));
        this.q.put(wf.class, new bsx(new bkw(), 0.3F));
        this.q.put(wm.class, new bud(new blj(), 0.4F));
        this.q.put(yl.class, new buj());
        this.q.put(ya.class, new bsz());
        this.q.put(yb.class, new btd());
        this.q.put(wq.class, new bum());
        this.q.put(ym.class, new buk());
        this.q.put(yq.class, new but());
        this.q.put(xy.class, new bsu());
        this.q.put(yi.class, new bug());
        this.q.put(yr.class, new bux());
        this.q.put(yn.class, new bul(new blv(16), new blv(0), 0.25F));
        this.q.put(yg.class, new btv());
        this.q.put(zh.class, new buh());
        this.q.put(yf.class, new btl(new bmg(), 0.5F, 6.0F));
        this.q.put(ye.class, new btk());
        this.q.put(wr.class, new buo(new bly(), 0.7F));
        this.q.put(yw.class, new bus());
        this.q.put(ws.class, new bur());
        this.q.put(wd.class, new bst());
        this.q.put(wz.class, new btc());
        this.q.put(wy.class, new btb());
        this.q.put(xb.class, new buu());
        this.q.put(ru.class, new bta());
        this.q.put(sx.class, new bue());
        this.q.put(sp.class, new bto());
        this.q.put(sq.class, new btw());
        this.q.put(zm.class, new bss());
        this.q.put(zt.class, new btu(adp.ay));
        this.q.put(zw.class, new btu(adp.bi));
        this.q.put(zn.class, new btu(adp.bv));
        this.q.put(zv.class, new btu(adp.aK));
        this.q.put(zy.class, new btu(adp.bn, 16384));
        this.q.put(zx.class, new btu(adp.by));
        this.q.put(zp.class, new btu(adp.bP));
        this.q.put(zq.class, new bti(2.0F));
        this.q.put(zs.class, new bti(0.5F));
        this.q.put(zz.class, new buv());
        this.q.put(xj.class, new btp());
        this.q.put(sm.class, new btg());
        this.q.put(xx.class, new buq());
        this.q.put(xi.class, new bth());
        this.q.put(xw.class, new bup());
        this.q.put(xu.class, new bua());
        this.q.put(xk.class, new btz());
        this.q.put(xh.class, new bsv());
        this.q.put(xd.class, new btj());
        this.q.put(wh.class, new btm(new blb(), 0.75F));
        this.q.put(xg.class, new btx());

        for (btf var2 : this.q.values()) {
            var2.a(this);
        }
    }

    public btf a(Class var1) {
        btf var2 = (btf)this.q.get(var1);
        if (var2 == null && var1 != ru.class) {
            var2 = this.a(var1.getSuperclass());
            this.q.put(var1, var2);
        }

        return var2;
    }

    public btf a(ru var1) {
        return this.a(var1.getClass());
    }

    public void a(ahn var1, bvx var2, bdc var3, sr var4, ru var5, bcr var6, float var7) {
        this.g = var1;
        this.e = var2;
        this.l = var6;
        this.h = var4;
        this.i = var5;
        this.r = var3;
        if (var4.bp()) {
            aju var8 = var1.c(new cw(var4));
            if (var8 == ajz.C) {
                int var9 = var1.g(new cw(var4));
                int var10 = var9 & 3;
                this.j = var10 * 90 + 180;
                this.k = 0.0F;
            }
        } else {
            this.j = var4.A + (var4.y - var4.A) * var7;
            this.k = var4.B + (var4.z - var4.B) * var7;
        }

        if (var6.aw == 2) {
            this.j += 180.0F;
        }

        this.m = var4.S + (var4.s - var4.S) * var7;
        this.n = var4.T + (var4.t - var4.T) * var7;
        this.o = var4.U + (var4.u - var4.U) * var7;
    }

    public boolean a(ru var1, float var2) {
        return this.a(var1, var2, false);
    }

    public boolean a(ru var1, float var2, boolean var3) {
        if (var1.aa == 0) {
            var1.S = var1.s;
            var1.T = var1.t;
            var1.U = var1.u;
        }

        double var4 = var1.S + (var1.s - var1.S) * var2;
        double var6 = var1.T + (var1.t - var1.T) * var2;
        double var8 = var1.U + (var1.u - var1.U) * var2;
        float var10 = var1.A + (var1.y - var1.A) * var2;
        int var11 = var1.b(var2);
        if (var1.am()) {
            var11 = 15728880;
        }

        int var12 = var11 % 65536;
        int var13 = var11 / 65536;
        cbj.a(cbj.c, var12 / 1.0F, var13 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return this.a(var1, var4 - b, var6 - c, var8 - d, var10, var2, var3);
    }

    public boolean a(ru var1, double var2, double var4, double var6, float var8, float var9) {
        return this.a(var1, var2, var4, var6, var8, var9, false);
    }

    public boolean a(ru var1, double var2, double var4, double var6, float var8, float var9, boolean var10) {
        btf var11 = null;

        try {
            var11 = this.a(var1);
            if (var11 != null && this.e != null) {
                if (!var11.a() || var10) {
                    try {
                        var11.a(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var18) {
                        throw new q(b.a(var18, "Rendering entity in world"));
                    }

                    try {
                        var11.b(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var17) {
                        throw new q(b.a(var17, "Post-rendering entity in world"));
                    }

                    if (p && !var1.aq() && !var10) {
                        try {
                            this.b(var1, var2, var4, var6, var8, var9);
                        } catch (Throwable var16) {
                            throw new q(b.a(var16, "Rendering entity hitbox in world"));
                        }
                    }
                }
            } else if (this.e != null) {
                return false;
            }

            return true;
        } catch (Throwable var19) {
            b var13 = b.a(var19, "Rendering entity in world");
            j var14 = var13.a("Entity being rendered");
            var1.a(var14);
            j var15 = var13.a("Renderer details");
            var15.a("Assigned renderer", var11);
            var15.a("Location", j.a(var2, var4, var6));
            var15.a("Rotation", var8);
            var15.a("Delta", var9);
            throw new q(var13);
        }
    }

    private void b(ru var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glDepthMask(false);
        GL11.glDisable(3553);
        GL11.glDisable(2896);
        GL11.glDisable(2884);
        GL11.glDisable(3042);
        float var10 = var1.M / 2.0F;
        bbd var11 = new bbd(var2 - var10, var4, var6 - var10, var2 + var10, var4 + var1.N, var6 + var10);
        bpp.a(var11, 16777215);
        GL11.glEnable(3553);
        GL11.glEnable(2896);
        GL11.glEnable(2884);
        GL11.glDisable(3042);
        GL11.glDepthMask(true);
    }

    public void a(ahn var1) {
        this.g = var1;
    }

    public double a(double var1, double var3, double var5) {
        double var7 = var1 - this.m;
        double var9 = var3 - this.n;
        double var11 = var5 - this.o;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public bdc a() {
        return this.r;
    }

    public void a(qv var1) {
        for (btf var3 : this.q.values()) {
            var3.a(var1);
        }
    }
}

