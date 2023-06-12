package net.minecraft.util;

import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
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
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import javax.annotation.Nullable;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.network.chat.Component;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class HttpUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ListeningExecutorService DOWNLOAD_EXECUTOR = MoreExecutors.listeningDecorator(
        Executors.newCachedThreadPool(
            new ThreadFactoryBuilder()
                .setDaemon(true)
                .setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER))
                .setNameFormat("Downloader %d")
                .build()
        )
    );

    private HttpUtil() {
    }

    public static CompletableFuture<?> downloadTo(
        File saveFile, URL packUrl, Map<String, String> requestProperties, int maxSize, @Nullable ProgressListener progressCallback, Proxy proxy
    ) {
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection httpURLConnection = null;
            InputStream inputStream = null;
            OutputStream outputStream = null;
            if (progressCallback != null) {
                progressCallback.progressStart(Component.translatable("resourcepack.downloading"));
                progressCallback.progressStage(Component.translatable("resourcepack.requesting"));
            }

            try {
                byte[] bs = new byte[4096];
                httpURLConnection = (HttpURLConnection)packUrl.openConnection(proxy);
                httpURLConnection.setInstanceFollowRedirects(true);
                float f = 0.0F;
                float g = requestProperties.entrySet().size();

                for (Entry<String, String> entry : requestProperties.entrySet()) {
                    httpURLConnection.setRequestProperty(entry.getKey(), entry.getValue());
                    if (progressCallback != null) {
                        progressCallback.progressStagePercentage((int)(++f / g * 100.0F));
                    }
                }

                inputStream = httpURLConnection.getInputStream();
                g = httpURLConnection.getContentLength();
                int j = httpURLConnection.getContentLength();
                if (progressCallback != null) {
                    progressCallback.progressStage(Component.translatable("resourcepack.progress", String.format(Locale.ROOT, "%.2f", g / 1000.0F / 1000.0F)));
                }

                if (saveFile.exists()) {
                    long l = saveFile.length();
                    if (l == j) {
                        if (progressCallback != null) {
                            progressCallback.stop();
                        }

                        return null;
                    }

                    LOGGER.warn("Deleting {} as it does not match what we currently have ({} vs our {}).", saveFile, j, l);
                    FileUtils.deleteQuietly(saveFile);
                } else if (saveFile.getParentFile() != null) {
                    saveFile.getParentFile().mkdirs();
                }

                outputStream = new DataOutputStream(new FileOutputStream(saveFile));
                if (maxSize > 0 && g > maxSize) {
                    if (progressCallback != null) {
                        progressCallback.stop();
                    }

                    throw new IOException("Filesize is bigger than maximum allowed (file is " + f + ", limit is " + maxSize + ")");
                }

                int k;
                while ((k = inputStream.read(bs)) >= 0) {
                    f += k;
                    if (progressCallback != null) {
                        progressCallback.progressStagePercentage((int)(f / g * 100.0F));
                    }

                    if (maxSize > 0 && f > maxSize) {
                        if (progressCallback != null) {
                            progressCallback.stop();
                        }

                        throw new IOException("Filesize was bigger than maximum allowed (got >= " + f + ", limit was " + maxSize + ")");
                    }

                    if (Thread.interrupted()) {
                        LOGGER.error("INTERRUPTED");
                        if (progressCallback != null) {
                            progressCallback.stop();
                        }

                        return null;
                    }

                    outputStream.write(bs, 0, k);
                }

                if (progressCallback != null) {
                    progressCallback.stop();
                }
            } catch (Throwable throwable) {
                LOGGER.error("Failed to download file", throwable);
                if (httpURLConnection != null) {
                    InputStream inputStream2 = httpURLConnection.getErrorStream();

                    try {
                        LOGGER.error("HTTP response error: {}", IOUtils.toString(inputStream2, StandardCharsets.UTF_8));
                    } catch (IOException iOException) {
                        LOGGER.error("Failed to read response from server");
                    }
                }

                if (progressCallback != null) {
                    progressCallback.stop();
                }
            } finally {
                IOUtils.closeQuietly(inputStream);
                IOUtils.closeQuietly(outputStream);
            }

            return null;
        }, DOWNLOAD_EXECUTOR);
    }

    public static int getAvailablePort() {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        } catch (IOException iOException) {
            return 25564;
        }
    }

    public static boolean isPortAvailable(int port) {
        if (port >= 0 && port <= 65535) {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                return serverSocket.getLocalPort() == port;
            } catch (IOException iOException) {
                return false;
            }
        } else {
            return false;
        }
    }
}

