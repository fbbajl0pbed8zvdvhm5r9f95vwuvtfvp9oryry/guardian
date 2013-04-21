package net.minecraft.server.network.handler;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.URL;
import java.net.URLEncoder;
import net.minecraft.network.encryption.EncryptionUtils;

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
                "http://session.minecraft.net/game/checkserver.jsp?user="
                    + URLEncoder.encode(ServerLoginNetworkHandler.m_9756412(this.f_6780322), "UTF-8")
                    + "&serverId="
                    + URLEncoder.encode(var1, "UTF-8")
            );
            BufferedReader var3 = new BufferedReader(
                new InputStreamReader(var2.openConnection(ServerLoginNetworkHandler.m_2811029(this.f_6780322).getProxy()).getInputStream())
            );
            String var4 = var3.readLine();
            var3.close();
            if (!"YES".equals(var4)) {
                this.f_6780322.disconnect("Failed to verify username!");
                return;
            }

            ServerLoginNetworkHandler.m_8496951(this.f_6780322, true);
        } catch (Exception var5) {
            this.f_6780322.disconnect("Failed to verify username! [internal error " + var5 + "]");
            var5.printStackTrace();
        }
    }
}

