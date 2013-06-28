package net.minecraft.client;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class class_1508 {
    protected HttpURLConnection field_5899;
    private boolean field_5901;
    protected String field_5900;

    public class_1508(String var1, int var2, int var3) {
        try {
            this.field_5900 = var1;
            this.field_5899 = (HttpURLConnection)new URL(var1).openConnection(MinecraftClient.getInstance().getNetworkProxy());
            this.field_5899.setConnectTimeout(var2);
            this.field_5899.setReadTimeout(var3);
        } catch (Exception var5) {
            throw new class_1507("Failed URL: " + var1, var5);
        }
    }

    public void method_5097(String var1, String var2) {
        String var3 = this.field_5899.getRequestProperty("Cookie");
        if (var3 == null) {
            this.field_5899.setRequestProperty("Cookie", var1 + "=" + var2);
        } else {
            this.field_5899.setRequestProperty("Cookie", var3 + ";" + var1 + "=" + var2);
        }
    }

    public int method_5094() {
        try {
            this.method_5105();
            return this.field_5899.getResponseCode();
        } catch (Exception var2) {
            throw new class_1507("Failed URL: " + this.field_5900, var2);
        }
    }

    public int method_5696() {
        String var1 = this.field_5899.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(var1);
        } catch (Exception var3) {
            return 5;
        }
    }

    public String method_5103() {
        try {
            this.method_5105();
            String var1 = this.method_5094() >= 400 ? this.method_5095(this.field_5899.getErrorStream()) : this.method_5095(this.field_5899.getInputStream());
            this.method_5107();
            return var1;
        } catch (IOException var2) {
            throw new class_1507("Failed URL: " + this.field_5900, var2);
        }
    }

    private String method_5095(InputStream var1) {
        if (var1 == null) {
            throw new IOException("No response (null)");
        }

        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1.read(); var3 != -1; var3 = var1.read()) {
            var2.append((char)var3);
        }

        return var2.toString();
    }

    private void method_5107() {
        byte[] var1 = new byte[1024];

        try {
            boolean var2 = false;
            InputStream var7 = this.field_5899.getInputStream();

            while (var7.read(var1) > 0) {
            }

            var7.close();
        } catch (Exception var6) {
            try {
                InputStream var3 = this.field_5899.getErrorStream();
                boolean var4 = false;

                while (var3.read(var1) > 0) {
                }

                var3.close();
            } catch (IOException var5) {
            }
        }
    }

    protected class_1508 method_5105() {
        if (!this.field_5901) {
            class_1508 var1 = this.method_5106();
            this.field_5901 = true;
            return var1;
        } else {
            return this;
        }
    }

    protected abstract class_1508 method_5106();

    public static class_1508 method_5096(String var0) {
        return new class_1510(var0, 5000, 10000);
    }

    public static class_1508 method_5102(String var0, String var1) {
        return new class_1511(var0, var1.getBytes(), 5000, 10000);
    }

    public static class_1508 method_5098(String var0, String var1, int var2, int var3) {
        return new class_1511(var0, var1.getBytes(), var2, var3);
    }

    public static class_1508 method_5100(String var0) {
        return new class_1509(var0, 5000, 10000);
    }

    public static class_1508 method_5104(String var0, String var1) {
        return new class_1512(var0, var1.getBytes(), 5000, 10000);
    }

    public static class_1508 method_5101(String var0, String var1, int var2, int var3) {
        return new class_1512(var0, var1.getBytes(), var2, var3);
    }

    public int method_5697() {
        String var1 = this.field_5899.getHeaderField("Error-Code");

        try {
            return Integer.valueOf(var1);
        } catch (Exception var3) {
            return -1;
        }
    }
}

