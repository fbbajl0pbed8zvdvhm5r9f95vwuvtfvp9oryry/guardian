import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buv extends btf {
    private static final bwp a = new bwp("textures/entity/wither/wither_invulnerable.png");
    private static final bwp e = new bwp("textures/entity/wither/wither.png");
    private final bls f = new bls();

    private float a(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void a(zz var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        float var10 = this.a(var1.A, var1.y, var9);
        float var11 = var1.B + (var1.z - var1.B) * var9;
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var12 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        this.b(var1);
        this.f.a(var1, 0.0F, 0.0F, 0.0F, var10, var11, var12);
        GL11.glPopMatrix();
    }

    protected bwp a(zz var1) {
        return var1.f() ? a : e;
    }
}

