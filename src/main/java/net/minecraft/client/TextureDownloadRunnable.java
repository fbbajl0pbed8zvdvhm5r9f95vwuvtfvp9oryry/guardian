package net.minecraft.client;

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
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
final class TextureDownloadRunnable implements Runnable {
    TextureDownloadRunnable(ProgressListener var1, String var2, Map var3, File var4, class_831 var5, int var6) {
        this.listener = var1;
        this.url = var2;
        this.parameters = var3;
        this.destination = var4;
        this.field_3059 = var5;
        this.fileSizeLimit = var6;
    }

    @Override
    public void run() {
        URLConnection var1 = null;
        InputStream var2 = null;
        DataOutputStream var3 = null;
        if (this.listener != null) {
            this.listener.setTitleAndTask("Downloading Texture Pack");
            this.listener.setTask("Making Request...");
        }

        try {
            try {
                byte[] var4 = new byte[4096];
                URL var5 = new URL(this.url);
                var1 = var5.openConnection();
                float var6 = 0.0F;
                float var7 = this.parameters.entrySet().size();

                for (Entry var9 : this.parameters.entrySet()) {
                    var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                    if (this.listener != null) {
                        this.listener.setProgressPercentage((int)(++var6 / var7 * 100.0F));
                    }
                }

                var2 = var1.getInputStream();
                var7 = var1.getContentLength();
                int var30 = var1.getContentLength();
                if (this.listener != null) {
                    this.listener.setTask(String.format("Downloading file (%.2f MB)...", var7 / 1000.0F / 1000.0F));
                }

                if (this.destination.exists()) {
                    long var31 = this.destination.length();
                    if (var31 == var30) {
                        this.field_3059.onDownload(this.destination);
                        if (this.listener != null) {
                            this.listener.setFinished();
                        }

                        return;
                    }

                    System.out.println("Deleting " + this.destination + " as it does not match what we currently have (" + var30 + " vs our " + var31 + ").");
                    this.destination.delete();
                }

                var3 = new DataOutputStream(new FileOutputStream(this.destination));
                if (this.fileSizeLimit > 0 && var7 > this.fileSizeLimit) {
                    if (this.listener != null) {
                        this.listener.setFinished();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + this.fileSizeLimit + ")");
                }

                int var32 = 0;

                while ((var32 = var2.read(var4)) >= 0) {
                    var6 += var32;
                    if (this.listener != null) {
                        this.listener.setProgressPercentage((int)(var6 / var7 * 100.0F));
                    }

                    if (this.fileSizeLimit > 0 && var6 > this.fileSizeLimit) {
                        if (this.listener != null) {
                            this.listener.setFinished();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + this.fileSizeLimit + ")");
                    }

                    var3.write(var4, 0, var32);
                }

                this.field_3059.onDownload(this.destination);
                if (this.listener != null) {
                    this.listener.setFinished();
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

