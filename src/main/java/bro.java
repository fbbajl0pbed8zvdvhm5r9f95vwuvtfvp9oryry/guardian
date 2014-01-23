import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bro extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        double var3 = 0.1875;
        this.e = true;
        this.a(0.1875, 0.1875, 0.1875, 0.8125, 0.8125, 0.8125);
        this.c(var1, var2);
        this.e = false;
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.c(var1, var2);
        return true;
    }
}

