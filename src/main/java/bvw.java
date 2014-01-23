import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bvw implements Callable {
    bvw(bvv var1, int[][] var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        StringBuilder var1 = new StringBuilder();

        for (int[] var5 : this.a) {
            if (var1.length() > 0) {
                var1.append(", ");
            }

            var1.append(var5 == null ? "null" : var5.length);
        }

        return var1.toString();
    }
}

