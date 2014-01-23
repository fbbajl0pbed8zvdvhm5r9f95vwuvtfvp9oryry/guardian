import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cam extends cak {
    public cam(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public cam i() {
        try {
            this.a.setDoInput(true);
            this.a.setDoOutput(true);
            this.a.setUseCaches(false);
            this.a.setRequestMethod("GET");
            return this;
        } catch (Exception var2) {
            throw new cbc("Failed URL: " + this.b, var2);
        }
    }
}

