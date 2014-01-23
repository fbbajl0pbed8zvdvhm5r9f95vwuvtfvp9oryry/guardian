import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bla extends bli {
    bmo a;
    bmo[] b = new bmo[9];

    public bla() {
        byte var1 = -16;
        this.a = new bmo(this, 0, 0);
        this.a.a(-8.0F, -8.0F, -8.0F, 16, 16, 16);
        this.a.d += 24 + var1;
        Random var2 = new Random(1660L);

        for (int var3 = 0; var3 < this.b.length; var3++) {
            this.b[var3] = new bmo(this, 0, 0);
            float var4 = ((var3 % 3 - var3 / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
            float var5 = (var3 / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
            int var6 = var2.nextInt(7) + 8;
            this.b[var3].a(-1.0F, 0.0F, -1.0F, 2, var6, 2);
            this.b[var3].c = var4;
            this.b[var3].e = var5;
            this.b[var3].d = 31 + var1;
        }
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        for (int var8 = 0; var8 < this.b.length; var8++) {
            this.b[var8].f = 0.2F * py.a(var3 * 0.3F + var8) + 0.4F;
        }
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.a(var2, var3, var4, var5, var6, var7, var1);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.6F, 0.0F);
        this.a.a(var7);

        for (bmo var11 : this.b) {
            var11.a(var7);
        }

        GL11.glPopMatrix();
    }
}

