import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsc extends bsb {
    private static final bwp b = new bwp("textures/entity/chest/trapped_double.png");
    private static final bwp c = new bwp("textures/entity/chest/christmas_double.png");
    private static final bwp d = new bwp("textures/entity/chest/normal_double.png");
    private static final bwp e = new bwp("textures/entity/chest/trapped.png");
    private static final bwp f = new bwp("textures/entity/chest/christmas.png");
    private static final bwp g = new bwp("textures/entity/chest/normal.png");
    private bkv h = new bkv();
    private bkv i = new ble();
    private boolean j;

    public bsc() {
        Calendar var1 = Calendar.getInstance();
        if (var1.get(2) + 1 == 12 && var1.get(5) >= 24 && var1.get(5) <= 26) {
            this.j = true;
        }
    }

    public void a(apu var1, double var2, double var4, double var6, float var8) {
        int var9;
        if (!var1.u()) {
            var9 = 0;
        } else {
            aju var10 = var1.x();
            var9 = var1.v();
            if (var10 instanceof akk && var9 == 0) {
                ((akk)var10).l(var1.aG(), var1.w());
                var9 = var1.v();
            }

            var1.o();
        }

        if (var1.f == null && var1.h == null) {
            bkv var14;
            if (var1.g == null && var1.i == null) {
                var14 = this.h;
                if (var1.p() == 1) {
                    this.a(e);
                } else if (this.j) {
                    this.a(f);
                } else {
                    this.a(g);
                }
            } else {
                var14 = this.i;
                if (var1.p() == 1) {
                    this.a(b);
                } else if (this.j) {
                    this.a(c);
                } else {
                    this.a(d);
                }
            }

            GL11.glPushMatrix();
            GL11.glEnable(32826);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glTranslatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
            GL11.glScalef(1.0F, -1.0F, -1.0F);
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            short var11 = 0;
            if (var9 == 2) {
                var11 = 180;
            }

            if (var9 == 3) {
                var11 = 0;
            }

            if (var9 == 4) {
                var11 = 90;
            }

            if (var9 == 5) {
                var11 = -90;
            }

            if (var9 == 2 && var1.g != null) {
                GL11.glTranslatef(1.0F, 0.0F, 0.0F);
            }

            if (var9 == 5 && var1.i != null) {
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
            }

            GL11.glRotatef(var11, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            float var12 = var1.k + (var1.j - var1.k) * var8;
            if (var1.f != null) {
                float var13 = var1.f.k + (var1.f.j - var1.f.k) * var8;
                if (var13 > var12) {
                    var12 = var13;
                }
            }

            if (var1.h != null) {
                float var17 = var1.h.k + (var1.h.j - var1.h.k) * var8;
                if (var17 > var12) {
                    var12 = var17;
                }
            }

            var12 = 1.0F - var12;
            var12 = 1.0F - var12 * var12 * var12;
            var14.a.f = -(var12 * (float) Math.PI / 2.0F);
            var14.a();
            GL11.glDisable(32826);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}

