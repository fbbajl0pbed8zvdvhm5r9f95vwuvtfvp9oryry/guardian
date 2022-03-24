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
import net.minecraft.network.chat.TranslatableComponent;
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
        File file, String string, Map<String, String> map, int i, @Nullable ProgressListener progressListener, Proxy proxy
    ) {
        return CompletableFuture.supplyAsync(
            () -> {
                HttpURLConnection httpURLConnection = null;
                InputStream inputStream = null;
                OutputStream outputStream = null;
                if (progressListener != null) {
                    progressListener.progressStart(new TranslatableComponent("resourcepack.downloading"));
                    progressListener.progressStage(new TranslatableComponent("resourcepack.requesting"));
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
                        progressListener.progressStage(
                            new TranslatableComponent("resourcepack.progress", String.format(Locale.ROOT, "%.2f", g / 1000.0F / 1000.0F))
                        );
                    }

                    if (file.exists()) {
                        long l = file.length();
                        if (l == j) {
                            if (progressListener != null) {
                                progressListener.stop();
                            }

                            return null;
                        }

                        LOGGER.warn("Deleting {} as it does not match what we currently have ({} vs our {}).", file, j, l);
                        FileUtils.deleteQuietly(file);
                    } else if (file.getParentFile() != null) {
                        file.getParentFile().mkdirs();
                    }

                    outputStream = new DataOutputStream(new FileOutputStream(file));
                    if (i > 0 && g > i) {
                        if (progressListener != null) {
                            progressListener.stop();
                        }

                        throw new IOException("Filesize is bigger than maximum allowed (file is " + f + ", limit is " + i + ")");
                    } else {
                        int k;
                        while ((k = inputStream.read(bs)) >= 0) {
                            f += k;
                            if (progressListener != null) {
                                progressListener.progressStagePercentage((int)(f / g * 100.0F));
                            }

                            if (i > 0 && f > i) {
                                if (progressListener != null) {
                                    progressListener.stop();
                                }

                                throw new IOException("Filesize was bigger than maximum allowed (got >= " + f + ", limit was " + i + ")");
                            }

                            if (Thread.interrupted()) {
                                LOGGER.error("INTERRUPTED");
                                if (progressListener != null) {
                                    progressListener.stop();
                                }

                                return null;
                            }

                            outputStream.write(bs, 0, k);
                        }

                        if (progressListener != null) {
                            progressListener.stop();
                        }

                        return null;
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

                    if (progressListener != null) {
                        progressListener.stop();
                    }

                    return null;
                } finally {
                    IOUtils.closeQuietly(inputStream);
                    IOUtils.closeQuietly(outputStream);
                }
            },
            DOWNLOAD_EXECUTOR
        );
    }

    public static int getAvailablePort() {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        } catch (IOException iOException) {
            return 25564;
        }
    }
}

