package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1932;
import net.minecraft.client.twitch.TwitchAuth;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.util.JsonHelper;
import tv.twitch.AuthToken;

@Environment(EnvType.CLIENT)
class class_4866 extends Thread {
    class_4866(TwitchAuth var1, String var2, Property var3) {
        super(var2);
        this.field_8359 = var1;
        this.field_11391 = var3;
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.field_11391.getValue(), "UTF-8"));
            String var2 = NetworkUtils.get(var1);
            JsonObject var3 = JsonHelper.asObject(new JsonParser().parse(var2), "Response");
            JsonObject var4 = JsonHelper.getObject(var3, "token");
            if (JsonHelper.getBoolean(var4, "valid")) {
                String var5 = JsonHelper.getString(var4, "user_name");
                TwitchAuth.method_7270().debug(TwitchAuth.streamMarker, "Authenticated with twitch; username is {}", var5);
                AuthToken var6 = new AuthToken();
                var6.data = this.field_11391.getValue();
                TwitchAuth.method_7272(this.field_8359).setAuthentication(var5, var6);
                TwitchAuth.method_7277(this.field_8359).setUsername(var5);
                TwitchAuth.method_7277(this.field_8359).setAuthToken(var6);
                Runtime.getRuntime().addShutdownHook(new class_4867(this, "Twitch shutdown hook"));
                TwitchAuth.method_7272(this.field_8359).start();
                TwitchAuth.method_7277(this.field_8359).method_10444();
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

