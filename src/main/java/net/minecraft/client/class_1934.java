package net.minecraft.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.TwitchAuth;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.util.JsonHelper;
import tv.twitch.AuthToken;

@Environment(EnvType.CLIENT)
class class_1934 extends Thread {
    class_1934(TwitchAuth var1, String var2, String var3) {
        super(var2);
        this.field_8359 = var1;
        this.field_8358 = var3;
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.field_8358, "UTF-8"));
            String var2 = NetworkUtils.get(var1);
            JsonObject var3 = JsonHelper.asObject(new JsonParser().parse(var2), "Response");
            JsonObject var4 = JsonHelper.getObject(var3, "token");
            if (JsonHelper.getBoolean(var4, "valid")) {
                String var5 = JsonHelper.getString(var4, "user_name");
                TwitchAuth.method_7270().debug(TwitchAuth.streamMarker, "Authenticated with twitch; username is {}", var5);
                AuthToken var6 = new AuthToken();
                var6.data = this.field_8358;
                TwitchAuth.method_7272(this.field_8359).setAuthentication(var5, var6);
                TwitchAuth.method_7277(this.field_8359).setUsername(var5);
                TwitchAuth.method_7277(this.field_8359).setAuthToken(var6);
                Runtime.getRuntime().addShutdownHook(new class_1935(this, "Twitch shutdown hook"));
                TwitchAuth.method_7272(this.field_8359).start();
            } else {
                TwitchAuth.method_7273(this.field_8359, class_1932.INVALID_TOKEN);
                TwitchAuth.method_7270().error(TwitchAuth.streamMarker, "Given twitch access token is invalid");
            }
        } catch (IOException var7) {
            TwitchAuth.method_7273(this.field_8359, class_1932.ERROR);
            TwitchAuth.method_7270().error(TwitchAuth.streamMarker, "Could not authenticate with twitch", var7);
        }
    }
}

