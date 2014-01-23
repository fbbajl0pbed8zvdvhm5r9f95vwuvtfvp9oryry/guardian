import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bcw implements qb {
    private String a = "";
    private bby b;
    private String c = "";
    private long d = bby.K();
    private boolean e;
    private bdi f;
    private bpv g;

    public bcw(bby var1) {
        this.b = var1;
        this.f = new bdi(var1, var1.d, var1.e);
        this.g = new bpv(var1.d, var1.e, false);
        this.g.a(9728);
    }

    @Override
    public void b(String var1) {
        this.e = false;
        this.d(var1);
    }

    @Override
    public void a(String var1) {
        this.e = true;
        this.d(var1);
    }

    public void d(String var1) {
        this.c = var1;
        if (!this.b.A) {
            if (!this.e) {
                throw new bcy();
            }
        } else {
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            if (cbj.g()) {
                int var2 = this.f.e();
                GL11.glOrtho(0.0, this.f.a() * var2, this.f.b() * var2, 0.0, 100.0, 300.0);
            } else {
                bdi var3 = new bdi(this.b, this.b.d, this.b.e);
                GL11.glOrtho(0.0, var3.c(), var3.d(), 0.0, 100.0, 300.0);
            }

            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -200.0F);
        }
    }

    @Override
    public void c(String var1) {
        if (!this.b.A) {
            if (!this.e) {
                throw new bcy();
            }
        } else {
            this.d = 0L;
            this.a = var1;
            this.a(-1);
            this.d = 0L;
        }
    }

    @Override
    public void a(int var1) {
        if (!this.b.A) {
            if (!this.e) {
                throw new bcy();
            }
        } else {
            long var2 = bby.K();
            if (var2 - this.d >= 100L) {
                this.d = var2;
                bdi var4 = new bdi(this.b, this.b.d, this.b.e);
                int var5 = var4.e();
                int var6 = var4.a();
                int var7 = var4.b();
                if (cbj.g()) {
                    this.g.f();
                } else {
                    GL11.glClear(256);
                }

                this.g.a(false);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                GL11.glOrtho(0.0, var4.c(), var4.d(), 0.0, 100.0, 300.0);
                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -200.0F);
                if (!cbj.g()) {
                    GL11.glClear(16640);
                }

                bpw var8 = bpw.a;
                this.b.P().a(bde.b);
                float var9 = 32.0F;
                var8.b();
                var8.c(4210752);
                var8.a(0.0, var7, 0.0, 0.0, var7 / var9);
                var8.a(var6, var7, 0.0, var6 / var9, var7 / var9);
                var8.a(var6, 0.0, 0.0, var6 / var9, 0.0);
                var8.a(0.0, 0.0, 0.0, 0.0, 0.0);
                var8.a();
                if (var1 >= 0) {
                    byte var10 = 100;
                    byte var11 = 2;
                    int var12 = var6 / 2 - var10 / 2;
                    int var13 = var7 / 2 + 16;
                    GL11.glDisable(3553);
                    var8.b();
                    var8.c(8421504);
                    var8.a(var12, var13, 0.0);
                    var8.a(var12, var13 + var11, 0.0);
                    var8.a(var12 + var10, var13 + var11, 0.0);
                    var8.a(var12 + var10, var13, 0.0);
                    var8.c(8454016);
                    var8.a(var12, var13, 0.0);
                    var8.a(var12, var13 + var11, 0.0);
                    var8.a(var12 + var1, var13 + var11, 0.0);
                    var8.a(var12 + var1, var13, 0.0);
                    var8.a();
                    GL11.glEnable(3553);
                }

                GL11.glEnable(3042);
                cbj.c(770, 771, 1, 0);
                this.b.l.a(this.c, (var6 - this.b.l.a(this.c)) / 2, var7 / 2 - 4 - 16, 16777215);
                this.b.l.a(this.a, (var6 - this.b.l.a(this.a)) / 2, var7 / 2 - 4 + 8, 16777215);
                this.g.e();
                if (cbj.g()) {
                    this.g.c(var6 * var5, var7 * var5);
                }

                this.b.g();

                try {
                    Thread.yield();
                } catch (Exception var14) {
                }
            }
        }
    }

    @Override
    public void a() {
    }
}

