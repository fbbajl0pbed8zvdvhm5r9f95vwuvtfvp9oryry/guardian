import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdy {
    private static final bwp a = new bwp("textures/gui/stream_indicator.png");
    private final bby b;
    private float c = 1.0F;
    private int d = 1;

    public bdy(bby var1) {
        this.b = var1;
    }

    public void a(int var1, int var2) {
        if (this.b.Z().n()) {
            GL11.glEnable(3042);
            int var3 = this.b.Z().A();
            if (var3 > 0) {
                String var4 = "" + var3;
                int var5 = this.b.l.a(var4);
                byte var6 = 20;
                int var7 = var1 - var5 - 1;
                int var8 = var2 + 20 - 1;
                int var9 = var1;
                int var10 = var2 + 20 + this.b.l.a - 1;
                GL11.glDisable(3553);
                bpw var11 = bpw.a;
                GL11.glColor4f(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.c) / 2.0F);
                var11.b();
                var11.a(var7, var10, 0.0);
                var11.a(var9, var10, 0.0);
                var11.a(var9, var8, 0.0);
                var11.a(var7, var8, 0.0);
                var11.a();
                GL11.glEnable(3553);
                this.b.l.b(var4, var1 - var5, var2 + 20, 16777215);
            }

            this.a(var1, var2, this.b(), 0);
            this.a(var1, var2, this.c(), 17);
        }
    }

    private void a(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.c);
        this.b.P().a(a);
        float var5 = 150.0F;
        float var6 = 0.0F;
        float var7 = var3 * 0.015625F;
        float var8 = 1.0F;
        float var9 = (var3 + 16) * 0.015625F;
        bpw var10 = bpw.a;
        var10.b();
        var10.a(var1 - 16 - var4, var2 + 16, var5, var6, var9);
        var10.a(var1 - var4, var2 + 16, var5, var8, var9);
        var10.a(var1 - var4, var2 + 0, var5, var8, var7);
        var10.a(var1 - 16 - var4, var2 + 0, var5, var6, var7);
        var10.a();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int b() {
        return this.b.Z().o() ? 16 : 0;
    }

    private int c() {
        return this.b.Z().G() ? 48 : 32;
    }

    public void a() {
        if (this.b.Z().n()) {
            this.c = this.c + 0.025F * this.d;
            if (this.c < 0.0F) {
                this.d *= -1;
                this.c = 0.0F;
            } else if (this.c > 1.0F) {
                this.d *= -1;
                this.c = 1.0F;
            }
        } else {
            this.c = 1.0F;
            this.d = 1;
        }
    }
}

