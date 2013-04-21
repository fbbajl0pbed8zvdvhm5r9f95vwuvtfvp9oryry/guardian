package net.minecraft.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public class HttpUtil {
    public static String buildString(Map var0) {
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

    public static String post(Logger var0, URL var1, Map var2, boolean var3) {
        return post(var0, var1, buildString(var2), var3);
    }

    private static String post(Logger var0, URL var1, String var2, boolean var3) {
        try {
            HttpURLConnection var4 = (HttpURLConnection)var1.openConnection(MinecraftServer.getInstance().getProxy());
            var4.setRequestMethod("POST");
            var4.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            var4.setRequestProperty("Content-Length", "" + var2.getBytes().length);
            var4.setRequestProperty("Content-Language", "en-US");
            var4.setUseCaches(false);
            var4.setDoInput(true);
            var4.setDoOutput(true);
            DataOutputStream var5 = new DataOutputStream(var4.getOutputStream());
            var5.writeBytes(var2);
            var5.flush();
            var5.close();
            BufferedReader var6 = new BufferedReader(new InputStreamReader(var4.getInputStream()));
            StringBuffer var8 = new StringBuffer();

            String var7;
            while ((var7 = var6.readLine()) != null) {
                var8.append(var7);
                var8.append('\r');
            }

            var6.close();
            return var8.toString();
        } catch (Exception var9) {
            if (!var3) {
                if (var0 != null) {
                    var0.severe("Could not post to " + var1, var9);
                } else {
                    java.util.logging.Logger.getAnonymousLogger().log(Level.SEVERE, "Could not post to " + var1, var9);
                }
            }

            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static void downloadTexturePack(File var0, String var1, DownloadCallback var2, Map var3, int var4, ProgressListener var5) {
        Thread var6 = new Thread(new HttpUtil__7458415(var5, var1, var3, var0, var2, var4));
        var6.setDaemon(true);
        var6.start();
    }

    @Environment(EnvType.CLIENT)
    public static int getLocalPort() {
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

    @Environment(EnvType.CLIENT)
    public static String get(URL var0) {
        HttpURLConnection var1 = (HttpURLConnection)var0.openConnection();
        var1.setRequestMethod("GET");
        BufferedReader var2 = new BufferedReader(new InputStreamReader(var1.getInputStream()));
        StringBuilder var4 = new StringBuilder();

        String var3;
        while ((var3 = var2.readLine()) != null) {
            var4.append(var3);
            var4.append('\r');
        }

        var2.close();
        return var4.toString();
    }
}

