package net.minecraft.server.network.handler;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.URL;
import java.net.URLEncoder;
import net.minecraft.network.encryption.EncryptionUtils;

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
                "http://session.minecraft.net/game/checkserver.jsp?user="
                    + URLEncoder.encode(ServerLoginNetworkHandler.m_48983840(this.f_55814992), "UTF-8")
                    + "&serverId="
                    + URLEncoder.encode(var1, "UTF-8")
            );
            BufferedReader var3 = new BufferedReader(
                new InputStreamReader(var2.openConnection(ServerLoginNetworkHandler.m_60634586(this.f_55814992).getProxy()).getInputStream())
            );
            String var4 = var3.readLine();
            var3.close();
            if (!"YES".equals(var4)) {
                this.f_55814992.disconnect("Failed to verify username!");
                return;
            }

            ServerLoginNetworkHandler.m_44042324(this.f_55814992, true);
        } catch (Exception var5) {
            this.f_55814992.disconnect("Failed to verify username! [internal error " + var5 + "]");
            var5.printStackTrace();
        }
    }
}

