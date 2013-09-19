package net.minecraft.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.pack.ServerResourcePack;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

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
            Proxy var4 = MinecraftServer.getInstance() == null ? null : MinecraftServer.getInstance().getProxy();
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
                    java.util.logging.Logger.getAnonymousLogger().log(Level.SEVERE, "Could not post to " + var1, var10);
                }
            }

            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static void downloadServerResourcePack(File var0, String var1, ServerResourcePack var2, Map var3, int var4, ProgressListener var5, Proxy var6) {
        Thread var7 = new Thread(new HttpUtil__82258824(var5, var1, var6, var3, var0, var2, var4));
        var7.setDaemon(true);
        var7.start();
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

    @Environment(EnvType.CLIENT)
    public static String post(URL var0, String var1, Proxy var2, String var3, boolean var4) {
        HttpURLConnection var5 = (HttpURLConnection)var0.openConnection(var2);
        byte[] var6 = var1.getBytes(Charsets.UTF_8);
        var5.setConnectTimeout(15000);
        var5.setReadTimeout(15000);
        var5.setRequestMethod("POST");
        var5.setRequestProperty("Content-Type", var3 + "; charset=utf-8");
        var5.setRequestProperty("Content-Length", "" + var6.length);
        var5.setRequestProperty("Content-Language", "en-US");
        var5.setUseCaches(false);
        var5.setDoInput(true);
        var5.setDoOutput(true);
        DataOutputStream var7 = new DataOutputStream(var5.getOutputStream());
        var7.write(var6);
        var7.flush();
        var7.close();
        InputStream var8 = null;

        try {
            var8 = var5.getInputStream();
        } catch (IOException var10) {
            if (!var4) {
                throw var10;
            }

            var8 = var5.getErrorStream();
            if (var8 == null) {
                throw var10;
            }
        }

        return IOUtils.toString(var8);
    }
}

