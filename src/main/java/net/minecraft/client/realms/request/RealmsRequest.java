package net.minecraft.client.realms.request;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClientProxyHandler;

@Environment(EnvType.CLIENT)
public abstract class RealmsRequest {
    protected HttpURLConnection connection;
    private boolean connected;
    protected String url;

    public RealmsRequest(String var1, int var2, int var3) {
        try {
            this.url = var1;
            Proxy var4 = RealmsClientProxyHandler.getProxy();
            if (var4 != null) {
                this.connection = (HttpURLConnection)new URL(var1).openConnection(var4);
            } else {
                this.connection = (HttpURLConnection)new URL(var1).openConnection();
            }

            this.connection.setConnectTimeout(var2);
            this.connection.setReadTimeout(var3);
        } catch (Exception var5) {
            throw new RealmsRequestException("Failed URL: " + var1, var5);
        }
    }

    public void setCookie(String var1, String var2) {
        String var3 = this.connection.getRequestProperty("Cookie");
        if (var3 == null) {
            this.connection.setRequestProperty("Cookie", var1 + "=" + var2);
        } else {
            this.connection.setRequestProperty("Cookie", var3 + ";" + var1 + "=" + var2);
        }
    }

    public int tryConnect() {
        try {
            this.connect();
            return this.connection.getResponseCode();
        } catch (Exception var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }

    public int getRetryTime() {
        String var1 = this.connection.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(var1);
        } catch (Exception var3) {
            return 5;
        }
    }

    public String getResponse() {
        try {
            this.connect();
            String var1 = this.tryConnect() >= 400 ? this.read(this.connection.getErrorStream()) : this.read(this.connection.getInputStream());
            this.flush();
            return var1;
        } catch (IOException var2) {
            throw new RealmsRequestException("Failed URL: " + this.url, var2);
        }
    }

    private String read(InputStream var1) {
        if (var1 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1.read(); var3 != -1; var3 = var1.read()) {
            var2.append((char)var3);
        }

        return var2.toString();
    }

    private void flush() {
        byte[] var1 = new byte[1024];

        try {
            boolean var2 = false;
            InputStream var7 = this.connection.getInputStream();

            while (var7.read(var1) > 0) {
            }

            var7.close();
        } catch (Exception var6) {
            try {
                InputStream var3 = this.connection.getErrorStream();
                boolean var4 = false;
                if (var3 == null) {
                    return;
                }

                while (var3.read(var1) > 0) {
                }

                var3.close();
            } catch (IOException var5) {
            }
        }
    }

    protected RealmsRequest connect() {
        if (!this.connected) {
            RealmsRequest var1 = this.init();
            this.connected = true;
            return var1;
        } else {
            return this;
        }
    }

    protected abstract RealmsRequest init();

    public static RealmsRequest get(String var0) {
        return new GetRequest(var0, 5000, 10000);
    }

    public static RealmsRequest get(String var0, int var1, int var2) {
        return new GetRequest(var0, var1, var2);
    }

    public static RealmsRequest post(String var0, String var1) {
        return new PostRequest(var0, var1.getBytes(), 5000, 10000);
    }

    public static RealmsRequest post(String var0, String var1, int var2, int var3) {
        return new PostRequest(var0, var1.getBytes(), var2, var3);
    }

    public static RealmsRequest delete(String var0) {
        return new DeleteRequest(var0, 5000, 10000);
    }

    public static RealmsRequest put(String var0, String var1) {
        return new PutRequest(var0, var1.getBytes(), 5000, 10000);
    }

    public static RealmsRequest put(String var0, String var1, int var2, int var3) {
        return new PutRequest(var0, var1.getBytes(), var2, var3);
    }

    public int getHeader() {
        try {
            String var1 = this.connection.getHeaderField("Error-Code");
            return Integer.valueOf(var1);
        } catch (Exception var2) {
            return -1;
        }
    }

    public String m_17540550() {
        try {
            return this.connection.getHeaderField("Error-Msg");
        } catch (Exception var2) {
            return "";
        }
    }
}

