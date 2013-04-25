package net.minecraft.util;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
final class HttpUtil__65391538 implements Runnable {
    HttpUtil__65391538(ProgressListener var1, String var2, Map var3, File var4, DownloadCallback var5, int var6) {
        this.f_89596114 = var1;
        this.f_29335150 = var2;
        this.f_80615421 = var3;
        this.f_50749118 = var4;
        this.f_83016610 = var5;
        this.f_74686701 = var6;
    }

    @Override
    public void run() {
        URLConnection var1 = null;
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.f_89596114 != null) {
            this.f_89596114.progressStart("Downloading Texture Pack");
            this.f_89596114.progressStage("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.f_29335150);
                var1 = var5.openConnection(MinecraftServer.getInstance().getProxy());
                float var6 = 0.0F;
                float var7 = this.f_80615421.entrySet().size();

                for (Entry var9 : this.f_80615421.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.f_89596114 != null) {
                        this.f_89596114.progressStagePercentage((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var30 = var1.getContentLength();
                if (this.f_89596114 != null) {
                    this.f_89596114.progressStage(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.f_50749118.exists()) {
                    long var31 = this.f_50749118.length();
                    if (var31 == var30) {
                        this.f_83016610.fileAvailable(this.f_50749118);
                        if (this.f_89596114 != null) {
                            this.f_89596114.progressDone();
                        }

                        return;
                    }

                    System.out.println("Deleting " + this.f_50749118 + " as it does not match what we currently have (" + var30 + " vs our " + var31 + ").");
                    this.f_50749118.delete();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.f_50749118));
                if (this.f_74686701 > 0 && var7 > this.f_74686701) {
                    if (this.f_89596114 != null) {
                        this.f_89596114.progressDone();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.f_74686701 + ")");
                }

                int var32 = 0;

                while ((var32 = var2.read(var4)) >= 0) {
                    var6 += var32;
                    if (this.f_89596114 != null) {
                        this.f_89596114.progressStagePercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.f_74686701 > 0 && var6 > this.f_74686701) {
                        if (this.f_89596114 != null) {
                            this.f_89596114.progressDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.f_74686701 + ")");
                    }

                    var3.write(var4, 0, var32);
                }

                this.f_83016610.fileAvailable(this.f_50749118);
                if (this.f_89596114 != null) {
                    this.f_89596114.progressDone();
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

