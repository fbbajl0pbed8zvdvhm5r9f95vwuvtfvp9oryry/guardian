package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;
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

    public static String buildString(Map<String, Object> map) {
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

    public static String post(URL uRL, Map<String, Object> map, boolean bl, @Nullable Proxy proxy) {
        return post(uRL, buildString(map), bl, proxy);
    }

    private static String post(URL uRL, String string, boolean bl, @Nullable Proxy proxy) {
        try {
            if (proxy == null) {
                proxy = Proxy.NO_PROXY;
            }

            HttpURLConnection httpURLConnection = (HttpURLConnection)uRL.openConnection(proxy);
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            httpURLConnection.setRequestProperty("Content-Length", "" + string.getBytes().length);
            httpURLConnection.setRequestProperty("Content-Language", "en-US");
            httpURLConnection.setUseCaches(false);
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(string);
            dataOutputStream.flush();
            dataOutputStream.close();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            StringBuffer stringBuffer = new StringBuffer();

            String string2;
            while ((string2 = bufferedReader.readLine()) != null) {
                stringBuffer.append(string2);
                stringBuffer.append('\r');
            }

            bufferedReader.close();
            return stringBuffer.toString();
        } catch (Exception exception) {
            if (!bl) {
                LOGGER.error("Could not post to {}", uRL, exception);
            }

            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public static ListenableFuture<?> downloadServerResourcePack(
        final File file, final String string, final Map<String, String> map, final int i, @Nullable final ProgressListener progressListener, final Proxy proxy
    ) {
        return DOWNLOAD_THREAD_FACTORY.submit(
            new Runnable() {
                @Override
                public void run() {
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
                        int ix = httpURLConnection.getContentLength();
                        if (progressListener != null) {
                            progressListener.progressStage(
                                new TranslatableText("resourcepack.progress", String.format(Locale.ROOT, "%.2f", g / 1000.0F / 1000.0F))
                            );
                        }

                        if (file.exists()) {
                            long l = file.length();
                            if (l == ix) {
                                if (progressListener != null) {
                                    progressListener.setDone();
                                }

                                return;
                            }

                            HttpUtil.LOGGER.warn("Deleting {} as it does not match what we currently have ({} vs our {}).", file, ix, l);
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
                            int j;
                            if ((j = inputStream.read(bs)) < 0) {
                                if (progressListener != null) {
                                    progressListener.setDone();
                                }

                                return;
                            }

                            f += j;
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
                                HttpUtil.LOGGER.error("INTERRUPTED");
                                if (progressListener != null) {
                                    progressListener.setDone();
                                }
                                break;
                            }

                            outputStream.write(bs, 0, j);
                        }
                    } catch (Throwable throwable) {
                        throwable.printStackTrace();
                        if (httpURLConnection != null) {
                            InputStream inputStream2 = httpURLConnection.getErrorStream();

                            try {
                                HttpUtil.LOGGER.error(IOUtils.toString(inputStream2));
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
                }
            }
        );
    }

    public static int getLocalPort() {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        } catch (IOException iOException) {
            return 25564;
        }
    }
}

