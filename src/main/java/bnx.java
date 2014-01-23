import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bnx extends bob {
    private static final bwp a = new bwp("textures/entity/explosion.png");
    private int aB;
    private int aC;
    private bvx aD;
    private float aE;

    public bnx(bvx var1, ahn var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.aD = var1;
        this.aC = 6 + this.Z.nextInt(4);
        this.at = this.au = this.av = this.Z.nextFloat() * 0.6F + 0.4F;
        this.aE = 1.0F - (float)var9 * 0.5F;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        int var8 = (int)((this.aB + var2) * 15.0F / this.aC);
        if (var8 <= 15) {
            this.aD.a(a);
            float var9 = var8 % 4 / 4.0F;
            float var10 = var9 + 0.24975F;
            float var11 = var8 / 4 / 4.0F;
            float var12 = var11 + 0.24975F;
            float var13 = 2.0F * this.aE;
            float var14 = (float)(this.p + (this.s - this.p) * var2 - ay);
            float var15 = (float)(this.q + (this.t - this.q) * var2 - az);
            float var16 = (float)(this.r + (this.u - this.r) * var2 - aA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            bbw.a();
            var1.b();
            var1.a(this.at, this.au, this.av, 1.0F);
            var1.c(0.0F, 1.0F, 0.0F);
            var1.b(240);
            var1.a(var14 - var3 * var13 - var6 * var13, var15 - var4 * var13, var16 - var5 * var13 - var7 * var13, var10, var12);
            var1.a(var14 - var3 * var13 + var6 * var13, var15 + var4 * var13, var16 - var5 * var13 + var7 * var13, var10, var11);
            var1.a(var14 + var3 * var13 + var6 * var13, var15 + var4 * var13, var16 + var5 * var13 + var7 * var13, var9, var11);
            var1.a(var14 + var3 * var13 - var6 * var13, var15 - var4 * var13, var16 + var5 * var13 - var7 * var13, var9, var12);
            var1.a();
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glEnable(2896);
        }
    }

    @Override
    public int b(float var1) {
        return 61680;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.aB++;
        if (this.aB == this.aC) {
            this.E();
        }
    }

    @Override
    public int a() {
        return 3;
    }
}

