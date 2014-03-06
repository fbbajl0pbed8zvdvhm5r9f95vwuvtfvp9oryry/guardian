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
class Twitch__9220821 extends Thread {
    Twitch__9220821(Twitch var1, String var2, Property var3) {
        super(var2);
        this.f_2965796 = var1;
        this.f_3959844 = var3;
    }

    @Override
    public void run() {
        try {
            URL var1 = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(this.f_3959844.getValue(), "UTF-8"));
            String var2 = HttpUtil.getUrlContents(var1);
            JsonObject var3 = JsonUtils.asJsonObject(new JsonParser().parse(var2), "Response");
            JsonObject var4 = JsonUtils.getJsonObject(var3, "token");
            if (JsonUtils.getBoolean(var4, "valid")) {
                String var5 = JsonUtils.getString(var4, "user_name");
                Twitch.m_0043637().debug(Twitch.MARKER, "Authenticated with twitch; username is {}", var5);
                AuthToken var6 = new AuthToken();
                var6.data = this.f_3959844.getValue();
                Twitch.m_9764858(this.f_2965796).authenticate(var5, var6);
                Twitch.m_1784486(this.f_2965796).setUserName(var5);
                Twitch.m_1784486(this.f_2965796).setAuthToken(var6);
                Runtime.getRuntime().addShutdownHook(new Twitch__46965782__9620726(this, "Twitch shutdown hook"));
                Twitch.m_9764858(this.f_2965796).m_1098794();
                Twitch.m_1784486(this.f_2965796).m_0094708();
            } else {
                Twitch.m_7516569(this.f_2965796, TwitchStream__ErrorReason.INVALID_TOKEN);
                Twitch.m_0043637().error(Twitch.MARKER, "Given twitch access token is invalid");
            }
        } catch (IOException var7) {
            Twitch.m_7516569(this.f_2965796, TwitchStream__ErrorReason.ERROR);
            Twitch.m_0043637().error(Twitch.MARKER, "Could not authenticate with twitch", var7);
        }
    }
}

