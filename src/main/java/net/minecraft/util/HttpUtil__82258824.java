package net.minecraft.util;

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
import net.minecraft.client.resource.pack.ServerResourcePack;

@Environment(EnvType.CLIENT)
final class HttpUtil__82258824 implements Runnable {
    HttpUtil__82258824(ProgressListener var1, String var2, Proxy var3, Map var4, File var5, ServerResourcePack var6, int var7) {
        this.progressListener = var1;
        this.url = var2;
        this.proxy = var3;
        this.hashMap = var4;
        this.resourcePackFile = var5;
        this.resourcePack = var6;
        this.maxFileSize = var7;
    }

    @Override
    public void run() {
        URLConnection var1 = null;
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.progressListener != null) {
            this.progressListener.updateTitle("Downloading Texture Pack");
            this.progressListener.progressStage("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.url);
                var1 = var5.openConnection(this.proxy);
                float var6 = 0.0F;
                float var7 = this.hashMap.entrySet().size();

                for (Entry var9 : this.hashMap.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.progressListener != null) {
                        this.progressListener.progressStagePercentage((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var30 = var1.getContentLength();
                if (this.progressListener != null) {
                    this.progressListener.progressStage(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.resourcePackFile.exists()) {
                    long var31 = this.resourcePackFile.length();
                    if (var31 == var30) {
                        this.resourcePack.apply(this.resourcePackFile);
                        if (this.progressListener != null) {
                            this.progressListener.setDone();
                        }

                        return;
                    }

                    HttpUtil.getLogger()
                        .warn("Deleting " + this.resourcePackFile + " as it does not match what we currently have (" + var30 + " vs our " + var31 + ").");
                    this.resourcePackFile.delete();
                } else if (this.resourcePackFile.getParentFile() != null) {
                    this.resourcePackFile.getParentFile().mkdirs();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.resourcePackFile));
                if (this.maxFileSize > 0 && var7 > this.maxFileSize) {
                    if (this.progressListener != null) {
                        this.progressListener.setDone();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.maxFileSize + ")");
                }

                int var32 = 0;

                while ((var32 = var2.read(var4)) >= 0) {
                    var6 += var32;
                    if (this.progressListener != null) {
                        this.progressListener.progressStagePercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.maxFileSize > 0 && var6 > this.maxFileSize) {
                        if (this.progressListener != null) {
                            this.progressListener.setDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.maxFileSize + ")");
                    }

                    var3.write(var4, 0, var32);
                }

                this.resourcePack.apply(this.resourcePackFile);
                if (this.progressListener != null) {
                    this.progressListener.setDone();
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

