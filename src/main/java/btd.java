import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btd extends bub {
    private static final bwp a = new bwp("textures/entity/enderman/enderman_eyes.png");
    private static final bwp e = new bwp("textures/entity/enderman/enderman.png");
    private bkz f;
    private Random g = new Random();

    public btd() {
        super(new bkz(), 0.5F);
        this.f = (bkz)super.h;
        this.a(this.f);
    }

    public void a(yb var1, double var2, double var4, double var6, float var8, float var9) {
        this.f.a = var1.cc().o() != ayc.a;
        this.f.b = var1.ce();
        if (var1.ce()) {
            double var10 = 0.02;
            var2 += this.g.nextGaussian() * var10;
            var6 += this.g.nextGaussian() * var10;
        }

        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(yb var1) {
        return e;
    }

    protected void a(yb var1, float var2) {
        super.c(var1, var2);
        if (var1.cc().o() != ayc.a) {
            GL11.glEnable(32826);
            GL11.glPushMatrix();
            float var3 = 0.5F;
            GL11.glTranslatef(0.0F, 0.6875F, -0.75F);
            var3 *= 1.0F;
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-var3, -var3, var3);
            int var4 = var1.b(var2);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            cbj.a(cbj.c, var5 / 1.0F, var6 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.a(bvr.b);
            bqe.a.a(var1.cc(), var1.cd(), 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
        }
    }

    protected int a(yb var1, int var2, float var3) {
        if (var2 != 0) {
            return 0;
        }

        this.a(a);
        float var4 = 1.0F;
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        GL11.glDisable(2896);
        if (var1.aq()) {
            GL11.glDepthMask(false);
        } else {
            GL11.glDepthMask(true);
        }

        char var5 = '\uf0f0';
        int var6 = var5 % 65536;
        int var7 = var5 / 65536;
        cbj.a(cbj.c, var6 / 1.0F, var7 / 1.0F);
        GL11.glEnable(2896);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }
}

