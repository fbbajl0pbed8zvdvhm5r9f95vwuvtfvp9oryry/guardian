import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cal extends cak {
    public cal(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public cal i() {
        try {
            this.a.setDoOutput(true);
            this.a.setRequestMethod("DELETE");
            this.a.connect();
            return this;
        } catch (Exception var2) {
            throw new cbc("Failed URL: " + this.b, var2);
        }
    }
}

