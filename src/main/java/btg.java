import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btg extends btf {
    private static final bwp a = new bwp("textures/entity/experience_orb.png");

    public btg() {
        this.c = 0.15F;
        this.d = 0.75F;
    }

    public void a(sm var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        this.b(var1);
        int var10 = var1.f();
        float var11 = (var10 % 4 * 16 + 0) / 64.0F;
        float var12 = (var10 % 4 * 16 + 16) / 64.0F;
        float var13 = (var10 / 4 * 16 + 0) / 64.0F;
        float var14 = (var10 / 4 * 16 + 16) / 64.0F;
        float var15 = 1.0F;
        float var16 = 0.5F;
        float var17 = 0.25F;
        int var18 = var1.b(var9);
        int var19 = var18 % 65536;
        int var20 = var18 / 65536;
        cbj.a(cbj.c, var19 / 1.0F, var20 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var26 = 255.0F;
        float var27 = (var1.a + var9) / 2.0F;
        var20 = (int)((py.a(var27 + 0.0F) + 1.0F) * 0.5F * var26);
        int var21 = (int)var26;
        int var22 = (int)((py.a(var27 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * var26);
        int var23 = var20 << 16 | var21 << 8 | var22;
        GL11.glRotatef(180.0F - this.b.j, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.b.k, 1.0F, 0.0F, 0.0F);
        float var24 = 0.3F;
        GL11.glScalef(var24, var24, var24);
        bpw var25 = bpw.a;
        var25.b();
        var25.a(var23, 128);
        var25.c(0.0F, 1.0F, 0.0F);
        var25.a(0.0F - var16, 0.0F - var17, 0.0, var11, var14);
        var25.a(var15 - var16, 0.0F - var17, 0.0, var12, var14);
        var25.a(var15 - var16, 1.0F - var17, 0.0, var12, var13);
        var25.a(0.0F - var16, 1.0F - var17, 0.0, var11, var13);
        var25.a();
        GL11.glDisable(3042);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    protected bwp a(sm var1) {
        return a;
    }
}

