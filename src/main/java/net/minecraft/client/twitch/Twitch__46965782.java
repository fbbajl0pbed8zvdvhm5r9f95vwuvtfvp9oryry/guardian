package net.minecraft.client.twitch;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.JsonUtils;
import tv.twitch.AuthToken;

@Environment(EnvType.CLIENT)
class Twitch__46965782 extends Thread {
    Twitch__46965782(Twitch var1, String var2, Property var3) {
        super(var2);
        this.f_83244301 = var1;
        this.f_93300490 = var3;
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.f_93300490.getValue(), "UTF-8"));
            String var2 = HttpUtil.getUrlContents(var1);
            JsonObject var3 = JsonUtils.asJsonObject(new JsonParser().parse(var2), "Response");
            JsonObject var4 = JsonUtils.getJsonObject(var3, "token");
            if (JsonUtils.getBoolean(var4, "valid")) {
                String var5 = JsonUtils.getString(var4, "user_name");
                Twitch.m_31222452().debug(Twitch.MARKER, "Authenticated with twitch; username is {}", var5);
                AuthToken var6 = new AuthToken();
                var6.data = this.f_93300490.getValue();
                Twitch.m_40059578(this.f_83244301).authenticate(var5, var6);
                Twitch.m_26825722(this.f_83244301).setUserName(var5);
                Twitch.m_26825722(this.f_83244301).setAuthToken(var6);
                Runtime.getRuntime().addShutdownHook(new Twitch__46965782__51332799(this, "Twitch shutdown hook"));
                Twitch.m_40059578(this.f_83244301).m_92086586();
                Twitch.m_26825722(this.f_83244301).m_11239587();
            } else {
                Twitch.m_40351775(this.f_83244301, TwitchStream__ErrorReason.INVALID_TOKEN);
                Twitch.m_31222452().error(Twitch.MARKER, "Given twitch access token is invalid");
            }
        } catch (IOException var7) {
            Twitch.m_40351775(this.f_83244301, TwitchStream__ErrorReason.ERROR);
            Twitch.m_31222452().error(Twitch.MARKER, "Could not authenticate with twitch", var7);
        }
    }
}

