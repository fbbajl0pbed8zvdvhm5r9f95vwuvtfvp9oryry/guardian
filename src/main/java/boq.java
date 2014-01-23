import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class boq extends bob {
    private ru a;
    private ru aB;
    private int aC;
    private int aD;
    private float aE;

    public boq(ahn var1, ru var2, ru var3, float var4) {
        super(var1, var2.s, var2.t, var2.u, var2.v, var2.w, var2.x);
        this.a = var2;
        this.aB = var3;
        this.aD = 3;
        this.aE = var4;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.aC + var2) / this.aD;
        var8 *= var8;
        double var9 = this.a.s;
        double var11 = this.a.t;
        double var13 = this.a.u;
        double var15 = this.aB.S + (this.aB.s - this.aB.S) * var2;
        double var17 = this.aB.T + (this.aB.t - this.aB.T) * var2 + this.aE;
        double var19 = this.aB.U + (this.aB.u - this.aB.U) * var2;
        double var21 = var9 + (var15 - var9) * var8;
        double var23 = var11 + (var17 - var11) * var8;
        double var25 = var13 + (var19 - var13) * var8;
        int var27 = this.b(var2);
        int var28 = var27 % 65536;
        int var29 = var27 / 65536;
        cbj.a(cbj.c, var28 / 1.0F, var29 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var21 -= ay;
        var23 -= az;
        var25 -= aA;
        bte.a.a(this.a, (float)var21, (float)var23, (float)var25, this.a.y, var2);
    }

    @Override
    public void m_() {
        this.aC++;
        if (this.aC == this.aD) {
            this.E();
        }
    }

    @Override
    public int a() {
        return 3;
    }
}

