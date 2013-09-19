package net.minecraft.server.network.handler;

import com.google.gson.JsonElement;
import java.math.BigInteger;
import java.net.URL;
import java.net.URLEncoder;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.util.HttpUtil;

class ServerLoginNetworkHandler__5158551 extends Thread {
    ServerLoginNetworkHandler__5158551(ServerLoginNetworkHandler var1) {
        this.f_6780322 = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = new BigInteger(
                    EncryptionUtils.digest(
                        ServerLoginNetworkHandler.m_8064719(this.f_6780322),
                        ServerLoginNetworkHandler.m_2811029(this.f_6780322).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.m_2234362(this.f_6780322)
                    )
                )
                .toString(16);
            URL var2 = new URL(
                "https://sessionserver.mojang.com/session/minecraft/hasJoined?username="
                    + URLEncoder.encode(ServerLoginNetworkHandler.m_9756412(this.f_6780322), "UTF-8")
                    + "&serverId="
                    + URLEncoder.encode(var1, "UTF-8")
            );
            String var3 = HttpUtil.get(var2);
            JsonElement var4 = ServerLoginNetworkHandler.m_6703418().parse(var3);
            if (!var4.isJsonObject() || !var4.getAsJsonObject().has("id")) {
                this.f_6780322.disconnect("Failed to verify username!");
                return;
            }

            String var5 = var4.getAsJsonObject().getAsJsonPrimitive("id").getAsString();
            ServerLoginNetworkHandler.m_2811029(this.f_6780322)
                .getLogger()
                .info("UUID of player " + ServerLoginNetworkHandler.m_9756412(this.f_6780322) + " is " + var5);
            ServerLoginNetworkHandler.m_8496951(this.f_6780322, true);
        } catch (Exception var6) {
            this.f_6780322.disconnect("Failed to verify username! [internal error " + var6 + "]");
            var6.printStackTrace();
        }
    }
}

