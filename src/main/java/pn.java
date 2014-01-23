import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
final class pn implements Runnable {
    pn(qb var1, String var2, Proxy var3, Map var4, File var5, po var6, int var7) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
        this.f = var6;
        this.g = var7;
    }

    @Override
    public void run() {
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.a != null) {
            this.a.b("Downloading Texture Pack");
            this.a.c("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.b);
                URLConnection var1 = var5.openConnection(this.c);
                float var6 = 0.0F;
                float var7 = this.d.entrySet().size();

                for (Entry var9 : this.d.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.a != null) {
                        this.a.a((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var17 = var1.getContentLength();
                if (this.a != null) {
                    this.a.c(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.e.exists()) {
                    long var18 = this.e.length();
                    if (var18 == var17) {
                        this.f.a(this.e);
                        if (this.a != null) {
                            this.a.a();
                        }

                        return;
                    }

                    pm.b().warn("Deleting " + this.e + " as it does not match what we currently have (" + var17 + " vs our " + var18 + ").");
                    FileUtils.deleteQuietly(this.e);
                } else if (this.e.getParentFile() != null) {
                    this.e.getParentFile().mkdirs();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.e));
                if (this.g > 0 && var7 > this.g) {
                    if (this.a != null) {
                        this.a.a();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.g + ")");
                }

                int var19 = 0;

                while ((var19 = var2.read(var4)) >= 0) {
                    var6 += var19;
                    if (this.a != null) {
                        this.a.a((int)(var6 / var7 * 100.0F));
                    }

                    if (this.g > 0 && var6 > this.g) {
                        if (this.a != null) {
                            this.a.a();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.g + ")");
                    }

                    var3.write(var4, 0, var19);
                }

                this.f.a(this.e);
                if (this.a != null) {
                    this.a.a();
                    return;
                }
            } catch (Throwable var14) {
                var14.printStackTrace();
            }
        } finally {
            IOUtils.closeQuietly(var2);
            IOUtils.closeQuietly(var3);
        }
    }
}

