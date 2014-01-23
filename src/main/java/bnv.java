import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bnv extends bob {
    private static final bwp a = new bwp("textures/particle/footprint.png");
    private int aB;
    private int aC;
    private bvx aD;

    public bnv(bvx var1, ahn var2, double var3, double var5, double var7) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.aD = var1;
        this.v = this.w = this.x = 0.0;
        this.aC = 200;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.aB + var2) / this.aC;
        var8 *= var8;
        float var9 = 2.0F - var8 * 2.0F;
        if (var9 > 1.0F) {
            var9 = 1.0F;
        }

        var9 *= 0.2F;
        GL11.glDisable(2896);
        float var10 = 0.125F;
        float var11 = (float)(this.s - ay);
        float var12 = (float)(this.t - az);
        float var13 = (float)(this.u - aA);
        float var14 = this.o.o(new cw(this));
        this.aD.a(a);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        var1.b();
        var1.a(var14, var14, var14, var9);
        var1.a(var11 - var10, var12, var13 + var10, 0.0, 1.0);
        var1.a(var11 + var10, var12, var13 + var10, 1.0, 1.0);
        var1.a(var11 + var10, var12, var13 - var10, 1.0, 0.0);
        var1.a(var11 - var10, var12, var13 - var10, 0.0, 0.0);
        var1.a();
        GL11.glDisable(3042);
        GL11.glEnable(2896);
    }

    @Override
    public void m_() {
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

