import java.net.Authenticator;
import java.net.PasswordAuthentication;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class bkk extends Authenticator {
    public bkk(String var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(this.a, this.b.toCharArray());
    }
}

