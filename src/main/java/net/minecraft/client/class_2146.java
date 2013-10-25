package net.minecraft.client;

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
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
final class class_2146 implements Runnable {
    class_2146(ProgressListener var1, String var2, Proxy var3, Map var4, File var5, class_2147 var6, int var7) {
        this.field_9051 = var1;
        this.field_9052 = var2;
        this.field_9053 = var3;
        this.field_9054 = var4;
        this.field_9055 = var5;
        this.field_9056 = var6;
        this.field_9057 = var7;
    }

    @Override
    public void run() {
        URLConnection var1 = null;
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.field_9051 != null) {
            this.field_9051.setTitleAndTask("Downloading Texture Pack");
            this.field_9051.setTask("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.field_9052);
                var1 = var5.openConnection(this.field_9053);
                float var6 = 0.0F;
                float var7 = this.field_9054.entrySet().size();

                for (Entry var9 : this.field_9054.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.field_9051 != null) {
                        this.field_9051.setProgressPercentage((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var30 = var1.getContentLength();
                if (this.field_9051 != null) {
                    this.field_9051.setTask(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.field_9055.exists()) {
                    long var31 = this.field_9055.length();
                    if (var31 == var30) {
                        this.field_9056.method_8333(this.field_9055);
                        if (this.field_9051 != null) {
                            this.field_9051.setDone();
                        }

                        return;
                    }

                    NetworkUtils.getLogger()
                        .warn("Deleting " + this.field_9055 + " as it does not match what we currently have (" + var30 + " vs our " + var31 + ").");
                    this.field_9055.delete();
                } else if (this.field_9055.getParentFile() != null) {
                    this.field_9055.getParentFile().mkdirs();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.field_9055));
                if (this.field_9057 > 0 && var7 > this.field_9057) {
                    if (this.field_9051 != null) {
                        this.field_9051.setDone();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.field_9057 + ")");
                }

                int var32 = 0;

                while ((var32 = var2.read(var4)) >= 0) {
                    var6 += var32;
                    if (this.field_9051 != null) {
                        this.field_9051.setProgressPercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.field_9057 > 0 && var6 > this.field_9057) {
                        if (this.field_9051 != null) {
                            this.field_9051.setDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.field_9057 + ")");
                    }

                    var3.write(var4, 0, var32);
                }

                this.field_9056.method_8333(this.field_9055);
                if (this.field_9051 != null) {
                    this.field_9051.setDone();
                    return;
                }
            } catch (Throwable var26) {
                var26.printStackTrace();
            }
        } finally {
            try {
                if (var2 != null) {
                    var2.close();
                }
            } catch (IOException var25) {
            }

            try {
                if (var3 != null) {
                    var3.close();
                }
            } catch (IOException var24) {
            }
        }
    }
}

