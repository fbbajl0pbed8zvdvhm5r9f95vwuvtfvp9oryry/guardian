package net.minecraft;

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
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
final class class_4973 implements Runnable {
    class_4973(ProgressListener var1, String var2, Proxy var3, Map var4, File var5, int var6) {
        this.field_9051 = var1;
        this.field_9052 = var2;
        this.field_9053 = var3;
        this.field_9054 = var4;
        this.field_9055 = var5;
        this.field_9057 = var6;
    }

    @Override
    public void run() {
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.field_9051 != null) {
            this.field_9051.setTitleAndTask("Downloading Resource Pack");
            this.field_9051.setTask("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.field_9052);
                URLConnection var1 = var5.openConnection(this.field_9053);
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
                int var17 = var1.getContentLength();
                if (this.field_9051 != null) {
                    this.field_9051.setTask(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.field_9055.exists()) {
                    long var18 = this.field_9055.length();
                    if (var18 == var17) {
                        if (this.field_9051 != null) {
                            this.field_9051.setDone();
                        }

                        return;
                    }

                    NetworkUtils.getLogger()
                        .warn("Deleting " + this.field_9055 + " as it does not match what we currently have (" + var17 + " vs our " + var18 + ").");
                    FileUtils.deleteQuietly(this.field_9055);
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

                int var19 = 0;

                while ((var19 = var2.read(var4)) >= 0) {
                    var6 += var19;
                    if (this.field_9051 != null) {
                        this.field_9051.setProgressPercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.field_9057 > 0 && var6 > this.field_9057) {
                        if (this.field_9051 != null) {
                            this.field_9051.setDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.field_9057 + ")");
                    }

                    var3.write(var4, 0, var19);
                }

                if (this.field_9051 != null) {
                    this.field_9051.setDone();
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

