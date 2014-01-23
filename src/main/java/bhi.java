import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bhi extends bfc {
    private aqm a;
    private int f;
    private int g;
    private bdj h;

    public bhi(aqm var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        this.n.clear();
        Keyboard.enableRepeatEvents(true);
        this.n.add(this.h = new bdj(0, this.l / 2 - 100, this.m / 4 + 120, bxe.a("gui.done")));
        this.a.a(false);
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
        bms var1 = this.k.v();
        if (var1 != null) {
            var1.a(new kc(this.a.w(), this.a.a));
        }

        this.a.a(true);
    }

    @Override
    public void c() {
        this.f++;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 0) {
                this.a.f();
                this.k.a((bfc)null);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 200) {
            this.g = this.g - 1 & 3;
        }

        if (var2 == 208 || var2 == 28 || var2 == 156) {
            this.g = this.g + 1 & 3;
        }

        if (var2 == 14 && this.a.a[this.g].length() > 0) {
            this.a.a[this.g] = this.a.a[this.g].substring(0, this.a.a[this.g].length() - 1);
        }

        if (r.a(var1) && this.a.a[this.g].length() < 15) {
            this.a.a[this.g] = this.a.a[this.g] + var1;
        }

        if (var2 == 1) {
            this.a(this.h);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("sign.edit"), this.l / 2, 40, 16777215);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.l / 2, 0.0F, 50.0F);
        float var4 = 93.75F;
        GL11.glScalef(-var4, -var4, -var4);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        aju var5 = this.a.x();
        if (var5 == ajz.an) {
            float var6 = this.a.v() * 360 / 16.0F;
            GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -1.0625F, 0.0F);
        } else {
            int var8 = this.a.v();
            float var7 = 0.0F;
            if (var8 == 2) {
                var7 = 180.0F;
            }

            if (var8 == 4) {
                var7 = 90.0F;
            }

            if (var8 == 5) {
                var7 = -90.0F;
            }

            GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -1.0625F, 0.0F);
        }

        if (this.f / 6 % 2 == 0) {
            this.a.f = this.g;
        }

        bsa.a.a(this.a, -0.5, -0.75, -0.5, 0.0F);
        this.a.f = -1;
        GL11.glPopMatrix();
        super.a(var1, var2, var3);
    }
}

