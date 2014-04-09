package net.minecraft.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class class_5060 {
    protected HttpURLConnection field_22837;
    private boolean field_22839;
    protected String field_22838;

    public class_5060(String var1, int var2, int var3) {
        try {
            this.field_22838 = var1;
            Proxy var4 = class_5059.method_22290();
            if (var4 != null) {
                this.field_22837 = (HttpURLConnection)new URL(var1).openConnection(var4);
            } else {
                this.field_22837 = (HttpURLConnection)new URL(var1).openConnection();
            }

            this.field_22837.setConnectTimeout(var2);
            this.field_22837.setReadTimeout(var3);
        } catch (Exception var5) {
            throw new class_5083("Failed URL: " + var1, var5);
        }
    }

    public void method_22296(String var1, String var2) {
        String var3 = this.field_22837.getRequestProperty("Cookie");
        if (var3 == null) {
            this.field_22837.setRequestProperty("Cookie", var1 + "=" + var2);
        } else {
            this.field_22837.setRequestProperty("Cookie", var3 + ";" + var1 + "=" + var2);
        }
    }

    public int method_22292() {
        try {
            this.method_22303();
            return this.field_22837.getResponseCode();
        } catch (Exception var2) {
            throw new class_5083("Failed URL: " + this.field_22838, var2);
        }
    }

    public int method_22297() {
        String var1 = this.field_22837.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(var1);
        } catch (Exception var3) {
            return 5;
        }
    }

    public String method_22300() {
        try {
            this.method_22303();
            String var1 = null;
            if (this.method_22292() >= 400) {
                var1 = this.method_22293(this.field_22837.getErrorStream());
            } else {
                var1 = this.method_22293(this.field_22837.getInputStream());
            }

            this.method_22308();
            return var1;
        } catch (IOException var2) {
            throw new class_5083("Failed URL: " + this.field_22838, var2);
        }
    }

    private String method_22293(InputStream var1) {
        if (var1 == null) {
            return "";
        }

        InputStreamReader var2 = new InputStreamReader(var1, "UTF-8");
        StringBuilder var3 = new StringBuilder();

        for (int var4 = var2.read(); var4 != -1; var4 = var2.read()) {
            var3.append((char)var4);
        }

        return var3.toString();
    }

    private void method_22308() {
        byte[] var1 = new byte[1024];

        try {
            boolean var2 = false;
            InputStream var7 = this.field_22837.getInputStream();

            while (var7.read(var1) > 0) {
            }

            var7.close();
        } catch (Exception var6) {
            try {
                InputStream var3 = this.field_22837.getErrorStream();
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

    protected class_5060 method_22303() {
        if (!this.field_22839) {
            class_5060 var1 = this.method_22305();
            this.field_22839 = true;
            return var1;
        } else {
            return this;
        }
    }

    protected abstract class_5060 method_22305();

    public static class_5060 method_22294(String var0) {
        return new class_5062(var0, 5000, 60000);
    }

    public static class_5060 method_22295(String var0, int var1, int var2) {
        return new class_5062(var0, var1, var2);
    }

    public static class_5060 method_22302(String var0, String var1) {
        return new class_5063(var0, var1.getBytes(), 5000, 60000);
    }

    public static class_5060 method_22298(String var0) {
        return new class_5061(var0, 5000, 60000);
    }

    public static class_5060 method_22304(String var0, String var1) {
        return new class_5064(var0, var1.getBytes(), 5000, 60000);
    }

    public static class_5060 method_22299(String var0, String var1, int var2, int var3) {
        return new class_5064(var0, var1.getBytes(), var2, var3);
    }

    public int method_22306() {
        try {
            String var1 = this.field_22837.getHeaderField("Error-Code");
            return Integer.valueOf(var1);
        } catch (Exception var2) {
            return -1;
        }
    }

    public String method_22301(String var1) {
        try {
            return this.field_22837.getHeaderField(var1);
        } catch (Exception var3) {
            return "";
        }
    }

    public String method_22307() {
        try {
            return this.field_22837.getHeaderField("Error-Msg");
        } catch (Exception var2) {
            return "";
        }
    }
}

