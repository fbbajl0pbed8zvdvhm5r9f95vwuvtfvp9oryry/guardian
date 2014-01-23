import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buo extends bub {
    private static final bwp a = new bwp("textures/entity/squid.png");

    public buo(bli var1, float var2) {
        super(var1, var2);
    }

    public void a(wr var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(wr var1) {
        return a;
    }

    protected void a(wr var1, float var2, float var3, float var4) {
        float var5 = var1.b + (var1.a - var1.b) * var4;
        float var6 = var1.bs + (var1.br - var1.bs) * var4;
        GL11.glTranslatef(0.0F, 0.5F, 0.0F);
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var5, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, -1.2F, 0.0F);
    }

    protected float a(wr var1, float var2) {
        return var1.bw + (var1.bv - var1.bw) * var2;
    }
}

