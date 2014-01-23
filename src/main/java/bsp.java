import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bsp {
    public float[][] a = new float[16][16];
    public float[] b = new float[16];
    public float[] c = new float[16];
    public float[] d = new float[16];

    public boolean b(double var1, double var3, double var5, double var7, double var9, double var11) {
        for (int var13 = 0; var13 < 6; var13++) {
            if (!(this.a[var13][0] * var1 + this.a[var13][1] * var3 + this.a[var13][2] * var5 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var7 + this.a[var13][1] * var3 + this.a[var13][2] * var5 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var1 + this.a[var13][1] * var9 + this.a[var13][2] * var5 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var7 + this.a[var13][1] * var9 + this.a[var13][2] * var5 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var1 + this.a[var13][1] * var3 + this.a[var13][2] * var11 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var7 + this.a[var13][1] * var3 + this.a[var13][2] * var11 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var1 + this.a[var13][1] * var9 + this.a[var13][2] * var11 + this.a[var13][3] > 0.0)
                && !(this.a[var13][0] * var7 + this.a[var13][1] * var9 + this.a[var13][2] * var11 + this.a[var13][3] > 0.0)) {
                return false;
            }
        }

        return true;
    }
}

