import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class cak {
    protected HttpURLConnection a;
    private boolean c;
    protected String b;

    public cak(String var1, int var2, int var3) {
        try {
            this.b = var1;
            Proxy var4 = caj.a();
            if (var4 != null) {
                this.a = (HttpURLConnection)new URL(var1).openConnection(var4);
            } else {
                this.a = (HttpURLConnection)new URL(var1).openConnection();
            }

            this.a.setConnectTimeout(var2);
            this.a.setReadTimeout(var3);
        } catch (Exception var5) {
            throw new cbc("Failed URL: " + var1, var5);
        }
    }

    public void a(String var1, String var2) {
        String var3 = this.a.getRequestProperty("Cookie");
        if (var3 == null) {
            this.a.setRequestProperty("Cookie", var1 + "=" + var2);
        } else {
            this.a.setRequestProperty("Cookie", var3 + ";" + var1 + "=" + var2);
        }
    }

    public int a() {
        try {
            this.e();
            return this.a.getResponseCode();
        } catch (Exception var2) {
            throw new cbc("Failed URL: " + this.b, var2);
        }
    }

    public int b() {
        String var1 = this.a.getHeaderField("Retry-After");

        try {
            return Integer.valueOf(var1);
        } catch (Exception var3) {
            return 5;
        }
    }

    public String d() {
        try {
            this.e();
            String var1 = this.a() >= 400 ? this.a(this.a.getErrorStream()) : this.a(this.a.getInputStream());
            this.i();
            return var1;
        } catch (IOException var2) {
            throw new cbc("Failed URL: " + this.b, var2);
        }
    }

    private String a(InputStream var1) {
        if (var1 == null) {
            return "";
        }

        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1.read(); var3 != -1; var3 = var1.read()) {
            var2.append((char)var3);
        }

        return var2.toString();
    }

    private void i() {
        byte[] var1 = new byte[1024];

        try {
            boolean var2 = false;
            InputStream var7 = this.a.getInputStream();

            while (var7.read(var1) > 0) {
            }

            var7.close();
        } catch (Exception var6) {
            try {
                InputStream var3 = this.a.getErrorStream();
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

    protected cak e() {
        if (!this.c) {
            cak var1 = this.f();
            this.c = true;
            return var1;
        } else {
            return this;
        }
    }

    protected abstract cak f();

    public static cak a(String var0) {
        return new cam(var0, 5000, 10000);
    }

    public static cak a(String var0, int var1, int var2) {
        return new cam(var0, var1, var2);
    }

    public static cak c(String var0, String var1) {
        return new can(var0, var1.getBytes(), 5000, 10000);
    }

    public static cak a(String var0, String var1, int var2, int var3) {
        return new can(var0, var1.getBytes(), var2, var3);
    }

    public static cak b(String var0) {
        return new cal(var0, 5000, 10000);
    }

    public static cak d(String var0, String var1) {
        return new cao(var0, var1.getBytes(), 5000, 10000);
    }

    public static cak b(String var0, String var1, int var2, int var3) {
        return new cao(var0, var1.getBytes(), var2, var3);
    }

    public int g() {
        try {
            String var1 = this.a.getHeaderField("Error-Code");
            return Integer.valueOf(var1);
        } catch (Exception var2) {
            return -1;
        }
    }

    public String h() {
        try {
            return this.a.getHeaderField("Error-Msg");
        } catch (Exception var2) {
            return "";
        }
    }
}

