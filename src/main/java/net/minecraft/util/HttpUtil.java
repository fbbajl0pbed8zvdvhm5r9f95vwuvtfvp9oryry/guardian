package net.minecraft.util;

import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLEncoder;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpUtil {
    private static final Logger LOGGER = LogManager.getLogger();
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

    public static String buildQuery(Map<String, Object> map) {
        StringBuilder stringBuilder = new StringBuilder();

        for (Entry<String, Object> entry : map.entrySet()) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append('&');
            }

            try {
                stringBuilder.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                unsupportedEncodingException.printStackTrace();
            }

            if (entry.getValue() != null) {
                stringBuilder.append('=');

                try {
                    stringBuilder.append(URLEncoder.encode(entry.getValue().toString(), "UTF-8"));
                } catch (UnsupportedEncodingException unsupportedEncodingException2) {
                    unsupportedEncodingException2.printStackTrace();
                }
            }
        }

        return stringBuilder.toString();
    }

    public static String performPost(URL uRL, Map<String, Object> map, boolean bl, @Nullable Proxy proxy) {
        return performPost(uRL, buildQuery(map), bl, proxy);
    }

    private static String performPost(URL uRL, String string, boolean bl, @Nullable Proxy proxy) {
        try {
            if (proxy == null) {
                proxy = Proxy.NO_PROXY;
            }

            HttpURLConnection httpURLConnection = (HttpURLConnection)uRL.openConnection(proxy);
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            httpURLConnection.setRequestProperty("Content-Length", string.getBytes().length + "");
            httpURLConnection.setRequestProperty("Content-Language", "en-US");
            httpURLConnection.setUseCaches(false);
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(string);
            dataOutputStream.flush();
            dataOutputStream.close();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            StringBuilder stringBuilder = new StringBuilder();

            String string2;
            while ((string2 = bufferedReader.readLine()) != null) {
                stringBuilder.append(string2);
                stringBuilder.append('\r');
            }

            bufferedReader.close();
            return stringBuilder.toString();
        } catch (Exception exception) {
            if (!bl) {
                LOGGER.error("Could not post to {}", uRL, exception);
            }

            return "";
        }
    }

    public static CompletableFuture<?> downloadTo(
        File saveFile, String packUrl, Map<String, String> requestProperties, int maxSize, @Nullable ProgressListener progressCallback, Proxy proxy
    ) {
        return CompletableFuture.supplyAsync(
            () -> {
                HttpURLConnection httpURLConnection = null;
                InputStream inputStream = null;
                OutputStream outputStream = null;
                if (progressCallback != null) {
                    progressCallback.progressStart(new TranslatableComponent("resourcepack.downloading"));
                    progressCallback.progressStage(new TranslatableComponent("resourcepack.requesting"));
                }

                try {
                    byte[] bs = new byte[4096];
                    URL uRL = new URL(packUrl);
                    httpURLConnection = (HttpURLConnection)uRL.openConnection(proxy);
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
                        progressCallback.progressStage(
                            new TranslatableComponent("resourcepack.progress", String.format(Locale.ROOT, "%.2f", g / 1000.0F / 1000.0F))
                        );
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
                    throwable.printStackTrace();
                    if (httpURLConnection != null) {
                        InputStream inputStream2 = httpURLConnection.getErrorStream();

                        try {
                            LOGGER.error(IOUtils.toString(inputStream2));
                        } catch (IOException iOException) {
                            iOException.printStackTrace();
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

