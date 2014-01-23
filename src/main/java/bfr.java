import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bfr extends bde {
    private static final bwp a = new bwp("textures/gui/achievement/achievement_background.png");
    private bby f;
    private int g;
    private int h;
    private String i;
    private String j;
    private os k;
    private long l;
    private btp m;
    private boolean n;

    public bfr(bby var1) {
        this.f = var1;
        this.m = new btp();
    }

    public void a(os var1) {
        this.i = bxe.a("achievement.get");
        this.j = var1.e().c();
        this.l = bby.K();
        this.k = var1;
        this.n = false;
    }

    public void b(os var1) {
        this.i = var1.e().c();
        this.j = var1.f();
        this.l = bby.K() + 2500L;
        this.k = var1;
        this.n = true;
    }

    private void c() {
        GL11.glViewport(0, 0, this.f.d, this.f.e);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        this.g = this.f.d;
        this.h = this.f.e;
        bdi var1 = new bdi(this.f, this.f.d, this.f.e);
        this.g = var1.a();
        this.h = var1.b();
        GL11.glClear(256);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, this.g, this.h, 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
    }

    public void a() {
        if (this.k != null && this.l != 0L && bby.B().h != null) {
            double var1 = (bby.K() - this.l) / 3000.0;
            if (!this.n) {
                if (var1 < 0.0 || var1 > 1.0) {
                    this.l = 0L;
                    return;
                }
            } else if (var1 > 0.5) {
                var1 = 0.5;
            }

            this.c();
            GL11.glDisable(2929);
            GL11.glDepthMask(false);
            double var3 = var1 * 2.0;
            if (var3 > 1.0) {
                var3 = 2.0 - var3;
            }

            var3 *= 4.0;
            var3 = 1.0 - var3;
            if (var3 < 0.0) {
                var3 = 0.0;
            }

            var3 *= var3;
            var3 *= var3;
            int var5 = this.g - 160;
            int var6 = 0 - (int)(var3 * 36.0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            this.f.P().a(a);
            GL11.glDisable(2896);
            this.b(var5, var6, 96, 202, 160, 32);
            if (this.n) {
                this.f.l.a(this.j, var5 + 30, var6 + 7, 120, -1);
            } else {
                this.f.l.b(this.i, var5 + 30, var6 + 7, -256);
                this.f.l.b(this.j, var5 + 30, var6 + 18, -1);
            }

            bbw.c();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            this.m.b(this.f.l, this.f.P(), this.k.d, var5 + 8, var6 + 8);
            GL11.glDisable(2896);
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
        }
    }

    public void b() {
        this.k = null;
        this.l = 0L;
    }
}

