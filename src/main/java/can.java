import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class can extends cak {
    private byte[] c;

    public can(String var1, byte[] var2, int var3, int var4) {
        super(var1, var3, var4);
        this.c = var2;
    }

    public can i() {
        try {
            this.a.setDoInput(true);
            this.a.setDoOutput(true);
            this.a.setUseCaches(false);
            this.a.setRequestMethod("POST");
            OutputStream var1 = this.a.getOutputStream();
            var1.write(this.c);
            var1.flush();
            return this;
        } catch (Exception var2) {
            throw new cbc("Failed URL: " + this.b, var2);
        }
    }
}

