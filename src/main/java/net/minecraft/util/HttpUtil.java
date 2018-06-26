package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.TranslatableText;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpUtil {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ListeningExecutorService DOWNLOAD_THREAD_FACTORY = MoreExecutors.listeningDecorator(
        Executors.newCachedThreadPool(
            new ThreadFactoryBuilder()
                .setDaemon(true)
                .setUncaughtExceptionHandler(new net.minecraft.util.logging.UncaughtExceptionLogger(LOGGER))
                .setNameFormat("Downloader %d")
                .build()
        )
    );

    @Environment(EnvType.CLIENT)
    public static ListenableFuture<?> downloadServerResourcePack(
        File file, String string, Map<String, String> map, int i, @Nullable ProgressListener progressListener, Proxy proxy
    ) {
        return DOWNLOAD_THREAD_FACTORY.submit(() -> {
            HttpURLConnection httpURLConnection = null;
            InputStream inputStream = null;
            OutputStream outputStream = null;
            if (progressListener != null) {
                progressListener.updateTitle(new TranslatableText("resourcepack.downloading"));
                progressListener.progressStage(new TranslatableText("resourcepack.requesting"));
            }

            try {
                byte[] bs = new byte[4096];
                URL uRL = new URL(string);
                httpURLConnection = (HttpURLConnection)uRL.openConnection(proxy);
                httpURLConnection.setInstanceFollowRedirects(true);
                float f = 0.0F;
                float g = map.entrySet().size();

                for (Entry<String, String> entry : map.entrySet()) {
                    httpURLConnection.setRequestProperty(entry.getKey(), entry.getValue());
                    if (progressListener != null) {
                        progressListener.progressStagePercentage((int)(++f / g * 100.0F));
                    }
                }

                inputStream = httpURLConnection.getInputStream();
                g = httpURLConnection.getContentLength();
                int j = httpURLConnection.getContentLength();
                if (progressListener != null) {
                    progressListener.progressStage(new TranslatableText("resourcepack.progress", String.format(Locale.ROOT, "%.2f", g / 1000.0F / 1000.0F)));
                }

                if (file.exists()) {
                    long l = file.length();
                    if (l == j) {
                        if (progressListener != null) {
                            progressListener.setDone();
                        }

                        return;
                    }

                    LOGGER.warn("Deleting {} as it does not match what we currently have ({} vs our {}).", file, j, l);
                    FileUtils.deleteQuietly(file);
                } else if (file.getParentFile() != null) {
                    file.getParentFile().mkdirs();
                }

                outputStream = new DataOutputStream(new FileOutputStream(file));
                if (i > 0 && g > i) {
                    if (progressListener != null) {
                        progressListener.setDone();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + f + ", limit is " + i + ")");
                }

                while (true) {
                    int k;
                    if ((k = inputStream.read(bs)) < 0) {
                        if (progressListener != null) {
                            progressListener.setDone();
                        }

                        return;
                    }

                    f += k;
                    if (progressListener != null) {
                        progressListener.progressStagePercentage((int)(f / g * 100.0F));
                    }

                    if (i > 0 && f > i) {
                        if (progressListener != null) {
                            progressListener.setDone();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + f + ", limit was " + i + ")");
                    }

                    if (Thread.interrupted()) {
                        LOGGER.error("INTERRUPTED");
                        if (progressListener != null) {
                            progressListener.setDone();
                        }
                        break;
                    }

                    outputStream.write(bs, 0, k);
                }
            } catch (Throwable throwable) {
                throwable.printStackTrace();
                if (httpURLConnection != null) {
                    InputStream inputStream2 = httpURLConnection.getErrorStream();

                    try {
                        LOGGER.error(IOUtils.toString(inputStream2));
                    } catch (IOException iOException) {
                        iOException.printStackTrace();
                    }
                }

                if (progressListener != null) {
                    progressListener.setDone();
                }

                return;
            } finally {
                IOUtils.closeQuietly(inputStream);
                IOUtils.closeQuietly(outputStream);
            }
        });
    }

    public static int getLocalPort() {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        } catch (IOException iOException) {
            return 25564;
        }
    }
}

