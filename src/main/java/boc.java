import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class boc {
    private static final bwp b = new bwp("textures/particle/particles.png");
    protected ahn a;
    private List[] c = new List[4];
    private bvx d;
    private Random e = new Random();

    public boc(ahn var1, bvx var2) {
        if (var1 != null) {
            this.a = var1;
        }

        this.d = var2;

        for (int var3 = 0; var3 < 4; var3++) {
            this.c[var3] = Lists.newArrayList();
        }
    }

    public void a(bob var1) {
        int var2 = var1.a();
        if (this.c[var2].size() >= 4000) {
            this.c[var2].remove(0);
        }

        this.c[var2].add(var1);
    }

    public void a() {
        for (int var1 = 0; var1 < 4; var1++) {
            for (int var2 = 0; var2 < this.c[var1].size(); var2++) {
                bob var3 = (bob)this.c[var1].get(var2);

                try {
                    var3.m_();
                } catch (Throwable var8) {
                    b var5 = b.a(var8, "Ticking Particle");
                    j var6 = var5.a("Particle being ticked");
                    int var7 = var1;
                    var6.a("Particle", new bod(this, var3));
                    var6.a("Particle Type", new boe(this, var7));
                    throw new q(var5);
                }

                if (var3.K) {
                    this.c[var1].remove(var2--);
                }
            }
        }
    }

    public void a(ru var1, float var2) {
        float var3 = bbt.d;
        float var4 = bbt.f;
        float var5 = bbt.g;
        float var6 = bbt.h;
        float var7 = bbt.e;
        bob.ay = var1.S + (var1.s - var1.S) * var2;
        bob.az = var1.T + (var1.t - var1.T) * var2;
        bob.aA = var1.U + (var1.u - var1.U) * var2;

        for (int var8 = 0; var8 < 3; var8++) {
            if (!this.c[var8].isEmpty()) {
                switch (var8) {
                    case 0:
                    default:
                        this.d.a(b);
                        break;
                    case 1:
                        this.d.a(bvr.b);
                        break;
                    case 2:
                        this.d.a(bvr.c);
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDepthMask(false);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glAlphaFunc(516, 0.003921569F);
                bpw var9 = bpw.a;
                var9.b();

                for (int var10 = 0; var10 < this.c[var8].size(); var10++) {
                    bob var11 = (bob)this.c[var8].get(var10);
                    var9.b(var11.b(var2));

                    try {
                        var11.a(var9, var2, var3, var7, var4, var5, var6);
                    } catch (Throwable var16) {
                        b var13 = b.a(var16, "Rendering Particle");
                        j var14 = var13.a("Particle being rendered");
                        int var15 = var8;
                        var14.a("Particle", new bof(this, var11));
                        var14.a("Particle Type", new bog(this, var15));
                        throw new q(var13);
                    }
                }

                var9.a();
                GL11.glDisable(3042);
                GL11.glDepthMask(true);
                GL11.glAlphaFunc(516, 0.1F);
            }
        }
    }

    public void b(ru var1, float var2) {
        float var3 = (float) (Math.PI / 180.0);
        float var4 = py.b(var1.y * (float) (Math.PI / 180.0));
        float var5 = py.a(var1.y * (float) (Math.PI / 180.0));
        float var6 = -var5 * py.a(var1.z * (float) (Math.PI / 180.0));
        float var7 = var4 * py.a(var1.z * (float) (Math.PI / 180.0));
        float var8 = py.b(var1.z * (float) (Math.PI / 180.0));
        byte var9 = 3;
        List var10 = this.c[var9];
        if (!var10.isEmpty()) {
            bpw var11 = bpw.a;

            for (int var12 = 0; var12 < var10.size(); var12++) {
                bob var13 = (bob)var10.get(var12);
                var11.b(var13.b(var2));
                var13.a(var11, var2, var4, var8, var5, var6, var7);
            }
        }
    }

    public void a(ahn var1) {
        this.a = var1;

        for (int var2 = 0; var2 < 4; var2++) {
            this.c[var2].clear();
        }
    }

    public void a(cw var1, aju var2, int var3) {
        if (var2.o() != ayc.a) {
            byte var4 = 4;

            for (int var5 = 0; var5 < var4; var5++) {
                for (int var6 = 0; var6 < var4; var6++) {
                    for (int var7 = 0; var7 < var4; var7++) {
                        double var8 = var1.n() + (var5 + 0.5) / var4;
                        double var10 = var1.o() + (var6 + 0.5) / var4;
                        double var12 = var1.p() + (var7 + 0.5) / var4;
                        this.a(new bos(this.a, var8, var10, var12, var8 - var1.n() - 0.5, var10 - var1.o() - 0.5, var12 - var1.p() - 0.5, var2, var3).a(var1));
                    }
                }
            }
        }
    }

    public void a(cw var1, de var2) {
        aju var3 = this.a.c(var1);
        if (var3.o() != ayc.a) {
            int var4 = var1.n();
            int var5 = var1.o();
            int var6 = var1.p();
            float var7 = 0.1F;
            double var8 = var4 + this.e.nextDouble() * (var3.y() - var3.x() - var7 * 2.0F) + var7 + var3.x();
            double var10 = var5 + this.e.nextDouble() * (var3.A() - var3.z() - var7 * 2.0F) + var7 + var3.z();
            double var12 = var6 + this.e.nextDouble() * (var3.C() - var3.B() - var7 * 2.0F) + var7 + var3.B();
            if (var2 == de.a) {
                var10 = var5 + var3.z() - var7;
            }

            if (var2 == de.b) {
                var10 = var5 + var3.A() + var7;
            }

            if (var2 == de.c) {
                var12 = var6 + var3.B() - var7;
            }

            if (var2 == de.d) {
                var12 = var6 + var3.C() + var7;
            }

            if (var2 == de.e) {
                var8 = var4 + var3.x() - var7;
            }

            if (var2 == de.f) {
                var8 = var4 + var3.y() + var7;
            }

            this.a(new bos(this.a, var8, var10, var12, 0.0, 0.0, 0.0, var3, this.a.g(var1)).a(var1).a(0.2F).e(0.6F));
        }
    }

    public String b() {
        return "" + (this.c[0].size() + this.c[1].size() + this.c[2].size());
    }
}

