package net.minecraft.client.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.logging.LogManager;

public class NetworkUtils {
    public static String urlEncode(Map var0) {
        StringBuilder var1 = new StringBuilder();

        for (Entry var3 : var0.entrySet()) {
            if (var1.length() > 0) {
                var1.append('&');
            }

            try {
                var1.append(URLEncoder.encode((String)var3.getKey(), "UTF-8"));
            } catch (UnsupportedEncodingException var6) {
                var6.printStackTrace();
            }

            if (var3.getValue() != null) {
                var1.append('=');

                try {
                    var1.append(URLEncoder.encode(var3.getValue().toString(), "UTF-8"));
                } catch (UnsupportedEncodingException var5) {
                    var5.printStackTrace();
                }
            }
        }

        return var1.toString();
    }

    public static String post(LogManager var0, URL var1, Map var2, boolean var3) {
        return post(var0, var1, urlEncode(var2), var3);
    }

    private static String post(LogManager var0, URL var1, String var2, boolean var3) {
        try {
            Proxy var4 = MinecraftServer.getServer() == null ? null : MinecraftServer.getServer().getProxy();
            if (var4 == null) {
                var4 = Proxy.NO_PROXY;
            }

            HttpURLConnection var5 = (HttpURLConnection)var1.openConnection(var4);
            var5.setRequestMethod("POST");
            var5.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            var5.setRequestProperty("Content-Length", "" + var2.getBytes().length);
            var5.setRequestProperty("Content-Language", "en-US");
            var5.setUseCaches(false);
            var5.setDoInput(true);
            var5.setDoOutput(true);
            DataOutputStream var6 = new DataOutputStream(var5.getOutputStream());
            var6.writeBytes(var2);
            var6.flush();
            var6.close();
            BufferedReader var7 = new BufferedReader(new InputStreamReader(var5.getInputStream()));
            StringBuffer var9 = new StringBuffer();

            String var8;
            while ((var8 = var7.readLine()) != null) {
                var9.append(var8);
                var9.append('\r');
            }

            var7.close();
            return var9.toString();
        } catch (Exception var10) {
            if (!var3) {
                if (var0 != null) {
                    var0.severe("Could not post to " + var1, var10);
                } else {
                    Logger.getAnonymousLogger().log(Level.SEVERE, "Could not post to " + var1, var10);
                }
            }

            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static int getFreePort() {
        ServerSocket var0 = null;
        int var1 = -1;

        try {
            var0 = new ServerSocket(0);
            var1 = var0.getLocalPort();
        } finally {
            try {
                if (var0 != null) {
                    var0.close();
                }
            } catch (IOException var8) {
            }
        }

        return var1;
    }
}

