import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bon extends bou {
    public bon(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6);
        this.i = 0.04F;
        this.g();
        if (var10 == 0.0 && (var8 != 0.0 || var12 != 0.0)) {
            this.v = var8;
            this.w = var10 + 0.1;
            this.x = var12;
        }
    }
}

