import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bkt extends bli {
    public bmo[] a = new bmo[5];

    public bkt() {
        this.a[0] = new bmo(this, 0, 8);
        this.a[1] = new bmo(this, 0, 0);
        this.a[2] = new bmo(this, 0, 0);
        this.a[3] = new bmo(this, 0, 0);
        this.a[4] = new bmo(this, 0, 0);
        byte var1 = 24;
        byte var2 = 6;
        byte var3 = 20;
        byte var4 = 4;
        this.a[0].a(-var1 / 2, -var3 / 2 + 2, -3.0F, var1, var3 - 4, 4, 0.0F);
        this.a[0].a(0.0F, var4, 0.0F);
        this.a[1].a(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.a[1].a(-var1 / 2 + 1, var4, 0.0F);
        this.a[2].a(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.a[2].a(var1 / 2 - 1, var4, 0.0F);
        this.a[3].a(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.a[3].a(0.0F, var4, -var3 / 2 + 1);
        this.a[4].a(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.a[4].a(0.0F, var4, var3 / 2 - 1);
        this.a[0].f = (float) (Math.PI / 2);
        this.a[1].g = (float) (Math.PI * 3.0 / 2.0);
        this.a[2].g = (float) (Math.PI / 2);
        this.a[3].g = (float) Math.PI;
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        for (int var8 = 0; var8 < 5; var8++) {
            this.a[var8].a(var7);
        }
    }
}

