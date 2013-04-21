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
final class HttpUtil__7458415 implements Runnable {
    HttpUtil__7458415(ProgressListener var1, String var2, Map var3, File var4, DownloadCallback var5, int var6) {
        this.f_1329736 = var1;
        this.f_3575589 = var2;
        this.f_1997651 = var3;
        this.f_0078405 = var4;
        this.f_5270690 = var5;
        this.f_0269798 = var6;
    }

    @Override
    public void run() {
        URLConnection var1 = null;
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.f_1329736 != null) {
            this.f_1329736.progressStart("Downloading Texture Pack");
            this.f_1329736.progressStage("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.f_3575589);
                var1 = var5.openConnection(MinecraftServer.getInstance().getProxy());
                float var6 = 0.0F;
                float var7 = this.f_1997651.entrySet().size();

                for (Entry var9 : this.f_1997651.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.f_1329736 != null) {
                        this.f_1329736.progressStagePercentage((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var30 = var1.getContentLength();
                if (this.f_1329736 != null) {
                    this.f_1329736.progressStage(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.f_0078405.exists()) {
                    long var31 = this.f_0078405.length();
                    if (var31 == var30) {
                        this.f_5270690.fileAvailable(this.f_0078405);
                        if (this.f_1329736 != null) {
                            this.f_1329736.progressDone();
                        }

                        return;
                    }

                    System.out.println("Deleting " + this.f_0078405 + " as it does not match what we currently have (" + var30 + " vs our " + var31 + ").");
                    this.f_0078405.delete();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.f_0078405));
                if (this.f_0269798 > 0 && var7 > this.f_0269798) {
                    if (this.f_1329736 != null) {
                        this.f_1329736.progressDone();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.f_0269798 + ")");
                }

                int var32 = 0;

                while ((var32 = var2.read(var4)) >= 0) {
                    var6 += var32;
                    if (this.f_1329736 != null) {
                        this.f_1329736.progressStagePercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.f_0269798 > 0 && var6 > this.f_0269798) {
                        if (this.f_1329736 != null) {
                            this.f_1329736.progressDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.f_0269798 + ")");
                    }

                    var3.write(var4, 0, var32);
                }

                this.f_5270690.fileAvailable(this.f_0078405);
                if (this.f_1329736 != null) {
                    this.f_1329736.progressDone();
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

