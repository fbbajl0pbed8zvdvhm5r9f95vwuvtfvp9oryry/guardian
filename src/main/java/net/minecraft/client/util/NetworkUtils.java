package net.minecraft.client.util;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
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
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4973;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProgressListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetworkUtils {
    public static final ListeningExecutorService downloadExecutor = MoreExecutors.listeningDecorator(
        Executors.newCachedThreadPool(new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Downloader %d").build())
    );
    private static final AtomicInteger ids = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();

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

    public static String post(URL var0, Map var1, boolean var2) {
        return post(var0, urlEncode(var1), var2);
    }

    private static String post(URL var0, String var1, boolean var2) {
        try {
            Proxy var3 = MinecraftServer.getServer() == null ? null : MinecraftServer.getServer().getProxy();
            if (var3 == null) {
                var3 = Proxy.NO_PROXY;
            }

            HttpURLConnection var4 = (HttpURLConnection)var0.openConnection(var3);
            var4.setRequestMethod("POST");
            var4.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            var4.setRequestProperty("Content-Length", "" + var1.getBytes().length);
            var4.setRequestProperty("Content-Language", "en-US");
            var4.setUseCaches(false);
            var4.setDoInput(true);
            var4.setDoOutput(true);
            DataOutputStream var5 = new DataOutputStream(var4.getOutputStream());
            var5.writeBytes(var1);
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
            if (!var2) {
                LOGGER.error("Could not post to " + var0, var9);
            }

            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static ListenableFuture downloadResourcePack(File var0, String var1, Map var2, int var3, ProgressListener var4, Proxy var5) {
        return downloadExecutor.submit(new class_4973(var4, var1, var5, var2, var0, var3));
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

