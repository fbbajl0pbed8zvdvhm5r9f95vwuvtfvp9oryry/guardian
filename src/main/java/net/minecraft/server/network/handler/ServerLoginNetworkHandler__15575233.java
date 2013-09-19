package net.minecraft.server.network.handler;

import com.google.gson.JsonElement;
import java.math.BigInteger;
import java.net.URL;
import java.net.URLEncoder;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.util.HttpUtil;

class ServerLoginNetworkHandler__15575233 extends Thread {
    ServerLoginNetworkHandler__15575233(ServerLoginNetworkHandler var1) {
        this.f_55814992 = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = new BigInteger(
                    EncryptionUtils.digest(
                        ServerLoginNetworkHandler.m_39628368(this.f_55814992),
                        ServerLoginNetworkHandler.m_60634586(this.f_55814992).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.m_48505465(this.f_55814992)
                    )
                )
                .toString(16);
            URL var2 = new URL(
                "https://sessionserver.mojang.com/session/minecraft/hasJoined?username="
                    + URLEncoder.encode(ServerLoginNetworkHandler.m_48983840(this.f_55814992), "UTF-8")
                    + "&serverId="
                    + URLEncoder.encode(var1, "UTF-8")
            );
            String var3 = HttpUtil.get(var2);
            JsonElement var4 = ServerLoginNetworkHandler.m_21169763().parse(var3);
            if (!var4.isJsonObject() || !var4.getAsJsonObject().has("id")) {
                this.f_55814992.disconnect("Failed to verify username!");
                return;
            }

            String var5 = var4.getAsJsonObject().getAsJsonPrimitive("id").getAsString();
            ServerLoginNetworkHandler.m_60634586(this.f_55814992)
                .getLogger()
                .info("UUID of player " + ServerLoginNetworkHandler.m_48983840(this.f_55814992) + " is " + var5);
            ServerLoginNetworkHandler.m_44042324(this.f_55814992, true);
        } catch (Exception var6) {
            this.f_55814992.disconnect("Failed to verify username! [internal error " + var6 + "]");
            var6.printStackTrace();
        }
    }
}

