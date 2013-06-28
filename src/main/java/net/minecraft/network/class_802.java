package net.minecraft.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.URL;
import java.net.URLEncoder;

class class_802 extends Thread {
    class_802(PendingConnection var1) {
        this.field_2892 = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = new BigInteger(
                    NetworkEncryptionUtils.generateServerId(
                        PendingConnection.method_2188(this.field_2892),
                        PendingConnection.method_2191(this.field_2892).getKeyPair().getPublic(),
                        PendingConnection.method_2193(this.field_2892)
                    )
                )
                .toString(16);
            URL var2 = new URL(
                "http://session.minecraft.net/game/checkserver.jsp?user="
                    + URLEncoder.encode(PendingConnection.method_2195(this.field_2892), "UTF-8")
                    + "&serverId="
                    + URLEncoder.encode(var1, "UTF-8")
            );
            BufferedReader var3 = new BufferedReader(
                new InputStreamReader(var2.openConnection(PendingConnection.method_2191(this.field_2892).getProxy()).getInputStream())
            );
            String var4 = var3.readLine();
            var3.close();
            if (!"YES".equals(var4)) {
                this.field_2892.disconnect("Failed to verify username!");
                return;
            }

            PendingConnection.method_2189(this.field_2892, true);
        } catch (Exception var5) {
            this.field_2892.disconnect("Failed to verify username! [internal error " + var5 + "]");
            var5.printStackTrace();
        }
    }
}

