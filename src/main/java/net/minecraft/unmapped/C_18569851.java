package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.realmsclient.dto.UploadInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.Args;
import org.apache.http.util.EntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_18569851 {
    private static final Logger f_51731239 = LogManager.getLogger();
    private final File f_62557996;
    private final long f_06873077;
    private final int f_75425435;
    private final UploadInfo f_88718702;
    private final String f_27655321;
    private final String f_83121731;
    private final String f_53548437;
    private final C_79205201 f_09041429;
    private AtomicBoolean f_44380098 = new AtomicBoolean(false);
    private CompletableFuture<C_06979176> f_54475947;
    private final RequestConfig f_60538281 = RequestConfig.custom()
        .setSocketTimeout((int)TimeUnit.MINUTES.toMillis(10L))
        .setConnectTimeout((int)TimeUnit.SECONDS.toMillis(15L))
        .build();

    public C_18569851(File file, long l, int i, UploadInfo uploadInfo, String string, String string2, String string3, C_79205201 c_79205201) {
        this.f_62557996 = file;
        this.f_06873077 = l;
        this.f_75425435 = i;
        this.f_88718702 = uploadInfo;
        this.f_27655321 = string;
        this.f_83121731 = string2;
        this.f_53548437 = string3;
        this.f_09041429 = c_79205201;
    }

    public void m_29558206(Consumer<C_06979176> consumer) {
        if (this.f_54475947 == null) {
            this.f_54475947 = CompletableFuture.supplyAsync(() -> this.m_24136304(0));
            this.f_54475947.thenAccept(consumer);
        }
    }

    public void m_01802955() {
        this.f_44380098.set(true);
        if (this.f_54475947 != null) {
            this.f_54475947.cancel(false);
            this.f_54475947 = null;
        }
    }

    private C_06979176 m_24136304(int i) {
        C_06979176.C_15791535 c_15791535 = new C_06979176.C_15791535();
        if (this.f_44380098.get()) {
            return c_15791535.m_84235312();
        }

        this.f_09041429.f_47782706 = this.f_62557996.length();
        HttpPost httpPost = new HttpPost(
            "http://" + this.f_88718702.m_49345177() + ":" + this.f_88718702.m_17884705() + "/upload" + "/" + this.f_06873077 + "/" + this.f_75425435
        );
        CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.f_60538281).build();

        try {
            this.m_51793977(httpPost);
            HttpResponse httpResponse = closeableHttpClient.execute(httpPost);
            long l = this.m_54362704(httpResponse);
            if (this.m_90428145(l, i)) {
                return this.m_84703560(l, i);
            }

            this.m_76183238(httpResponse, c_15791535);
        } catch (Exception exception) {
            if (!this.f_44380098.get()) {
                f_51731239.error("Caught exception while uploading: ", exception);
            }
        } finally {
            this.m_46943318(httpPost, closeableHttpClient);
        }

        return c_15791535.m_84235312();
    }

    private void m_46943318(HttpPost httpPost, CloseableHttpClient closeableHttpClient) {
        httpPost.releaseConnection();
        if (closeableHttpClient != null) {
            try {
                closeableHttpClient.close();
            } catch (IOException iOException) {
                f_51731239.error("Failed to close Realms upload client");
            }
        }
    }

    private void m_51793977(HttpPost httpPost) throws FileNotFoundException {
        httpPost.setHeader(
            "Cookie", "sid=" + this.f_27655321 + ";token=" + this.f_88718702.m_37929641() + ";user=" + this.f_83121731 + ";version=" + this.f_53548437
        );
        C_18569851.C_40400117 c_40400117 = new C_18569851.C_40400117(new FileInputStream(this.f_62557996), this.f_62557996.length(), this.f_09041429);
        c_40400117.setContentType("application/octet-stream");
        httpPost.setEntity(c_40400117);
    }

    private void m_76183238(HttpResponse httpResponse, C_06979176.C_15791535 c_15791535) throws IOException {
        int i = httpResponse.getStatusLine().getStatusCode();
        if (i == 401) {
            f_51731239.debug("Realms server returned 401: " + httpResponse.getFirstHeader("WWW-Authenticate"));
        }

        c_15791535.m_89821285(i);
        if (httpResponse.getEntity() != null) {
            String string = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (string != null) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonElement jsonElement = jsonParser.parse(string).getAsJsonObject().get("errorMsg");
                    Optional<String> optional = Optional.ofNullable(jsonElement).map(JsonElement::getAsString);
                    c_15791535.m_76039774(optional.orElse(null));
                } catch (Exception var8) {
                }
            }
        }
    }

    private boolean m_90428145(long l, int i) {
        return l > 0L && i + 1 < 5;
    }

    private C_06979176 m_84703560(long l, int i) throws InterruptedException {
        Thread.sleep(Duration.ofSeconds(l).toMillis());
        return this.m_24136304(i + 1);
    }

    private long m_54362704(HttpResponse httpResponse) {
        return Optional.ofNullable(httpResponse.getFirstHeader("Retry-After")).map(Header::getValue).map(Long::valueOf).orElse(0L);
    }

    public boolean m_69783216() {
        return this.f_54475947.isDone() || this.f_54475947.isCancelled();
    }

    @Environment(EnvType.CLIENT)
    static class C_40400117 extends InputStreamEntity {
        private final long f_78632849;
        private final InputStream f_91628204;
        private final C_79205201 f_68221988;

        public C_40400117(InputStream inputStream, long l, C_79205201 c_79205201) {
            super(inputStream);
            this.f_91628204 = inputStream;
            this.f_78632849 = l;
            this.f_68221988 = c_79205201;
        }

        @Override
        public void writeTo(OutputStream outputStream) throws IOException {
            Args.notNull(outputStream, "Output stream");
            InputStream inputStream = this.f_91628204;

            try {
                byte[] bs = new byte[4096];
                int i;
                if (this.f_78632849 < 0L) {
                    while ((i = inputStream.read(bs)) != -1) {
                        outputStream.write(bs, 0, i);
                        C_79205201 var12 = this.f_68221988;
                        var12.f_10469203 = var12.f_10469203 + i;
                    }
                } else {
                    long l = this.f_78632849;

                    while (l > 0L) {
                        i = inputStream.read(bs, 0, (int)Math.min(4096L, l));
                        if (i == -1) {
                            break;
                        }

                        outputStream.write(bs, 0, i);
                        C_79205201 var7 = this.f_68221988;
                        var7.f_10469203 = var7.f_10469203 + i;
                        l -= i;
                        outputStream.flush();
                    }
                }
            } finally {
                inputStream.close();
            }
        }
    }
}

