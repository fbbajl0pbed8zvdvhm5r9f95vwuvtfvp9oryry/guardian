import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;

@Environment(EnvType.CLIENT)
class caf extends Thread {
    caf(cae var1, String var2, String var3) {
        super(var2);
        this.b = var1;
        this.a = var3;
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.a, "UTF-8"));
            String var2 = pm.a(var1);
            JsonObject var3 = pl.l(new JsonParser().parse(var2), "Response");
            JsonObject var4 = pl.s(var3, "token");
            if (pl.i(var4, "valid")) {
                String var5 = pl.h(var4, "user_name");
                cae.J().debug(cae.a, "Authenticated with twitch; username is {}", var5);
                AuthToken var6 = new AuthToken();
                var6.data = this.a;
                cae.a(this.b).a(var5, var6);
                cae.b(this.b).c(var5);
                cae.b(this.b).a(var6);
                Runtime.getRuntime().addShutdownHook(new cag(this, "Twitch shutdown hook"));
                cae.a(this.b).A();
            } else {
                cae.a(this.b, cad.b);
                cae.J().error(cae.a, "Given twitch access token is invalid");
            }
        } catch (IOException var7) {
            cae.a(this.b, cad.a);
            cae.J().error(cae.a, "Could not authenticate with twitch", var7);
        }
    }
}

