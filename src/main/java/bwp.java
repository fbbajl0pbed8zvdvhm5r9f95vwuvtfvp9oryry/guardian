import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class bwp {
    private final String a;
    private final String b;

    public bwp(String var1, String var2) {
        Validate.notNull(var2);
        if (var1 != null && var1.length() != 0) {
            this.a = var1;
        } else {
            this.a = "minecraft";
        }

        this.b = var2;
    }

    public bwp(String var1) {
        String var2 = "minecraft";
        String var3 = var1;
        int var4 = var1.indexOf(58);
        if (var4 >= 0) {
            var3 = var1.substring(var4 + 1, var1.length());
            if (var4 > 1) {
                var2 = var1.substring(0, var4);
            }
        }

        this.a = var2.toLowerCase();
        this.b = var3;
    }

    public String a() {
        return this.b;
    }

    public String b() {
        return this.a;
    }

    @Override
    public String toString() {
        return this.a + ":" + this.b;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof bwp)) {
            return false;
        }

        bwp var2 = (bwp)var1;
        return this.a.equals(var2.a) && this.b.equals(var2.b);
    }

    @Override
    public int hashCode() {
        return 31 * this.a.hashCode() + this.b.hashCode();
    }
}

