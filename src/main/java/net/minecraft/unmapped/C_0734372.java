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
public class C_0734372 {
    private static final Logger f_4959220 = LogManager.getLogger();
    private final File f_4033763;
    private final long f_1914431;
    private final int f_7986719;
    private final UploadInfo f_9616195;
    private final String f_8187672;
    private final String f_5662808;
    private final String f_6834380;
    private final C_1434518 f_6741994;
    private AtomicBoolean f_5875666 = new AtomicBoolean(false);
    private CompletableFuture<C_7971178> f_4590782;
    private final RequestConfig f_0519916 = RequestConfig.custom()
        .setSocketTimeout((int)TimeUnit.MINUTES.toMillis(10L))
        .setConnectTimeout((int)TimeUnit.SECONDS.toMillis(15L))
        .build();

    public C_0734372(File file, long l, int i, UploadInfo uploadInfo, String string, String string2, String string3, C_1434518 c_1434518) {
        this.f_4033763 = file;
        this.f_1914431 = l;
        this.f_7986719 = i;
        this.f_9616195 = uploadInfo;
        this.f_8187672 = string;
        this.f_5662808 = string2;
        this.f_6834380 = string3;
        this.f_6741994 = c_1434518;
    }

    public void m_6408783(Consumer<C_7971178> consumer) {
        if (this.f_4590782 == null) {
            this.f_4590782 = CompletableFuture.supplyAsync(() -> this.m_9294024(0));
            this.f_4590782.thenAccept(consumer);
        }
    }

    public void m_0077349() {
        this.f_5875666.set(true);
        if (this.f_4590782 != null) {
            this.f_4590782.cancel(false);
            this.f_4590782 = null;
        }
    }

    private C_7971178 m_9294024(int i) {
        C_7971178.C_8401918 c_8401918 = new C_7971178.C_8401918();
        if (this.f_5875666.get()) {
            return c_8401918.m_6748500();
        }

        this.f_6741994.f_7559049 = this.f_4033763.length();
        HttpPost httpPost = new HttpPost(
            "http://" + this.f_9616195.getUploadEndpoint() + ":" + this.f_9616195.getPort() + "/upload" + "/" + this.f_1914431 + "/" + this.f_7986719
        );
        CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.f_0519916).build();

        try {
            this.m_3474828(httpPost);
            HttpResponse httpResponse = closeableHttpClient.execute(httpPost);
            long l = this.m_1178150(httpResponse);
            if (this.m_5830533(l, i)) {
                return this.m_0832503(l, i);
            }

            this.m_8778649(httpResponse, c_8401918);
        } catch (Exception exception) {
            if (!this.f_5875666.get()) {
                f_4959220.error("Caught exception while uploading: ", exception);
            }
        } finally {
            this.m_2389447(httpPost, closeableHttpClient);
        }

        return c_8401918.m_6748500();
    }

    private void m_2389447(HttpPost httpPost, CloseableHttpClient closeableHttpClient) {
        httpPost.releaseConnection();
        if (closeableHttpClient != null) {
            try {
                closeableHttpClient.close();
            } catch (IOException iOException) {
                f_4959220.error("Failed to close Realms upload client");
            }
        }
    }

    private void m_3474828(HttpPost httpPost) throws FileNotFoundException {
        httpPost.setHeader("Cookie", "sid=" + this.f_8187672 + ";token=" + this.f_9616195.getToken() + ";user=" + this.f_5662808 + ";version=" + this.f_6834380);
        C_0734372.C_5904128 c_5904128 = new C_0734372.C_5904128(new FileInputStream(this.f_4033763), this.f_4033763.length(), this.f_6741994);
        c_5904128.setContentType("application/octet-stream");
        httpPost.setEntity(c_5904128);
    }

    private void m_8778649(HttpResponse httpResponse, C_7971178.C_8401918 c_8401918) throws IOException {
        int i = httpResponse.getStatusLine().getStatusCode();
        if (i == 401) {
            f_4959220.debug("Realms server returned 401: " + httpResponse.getFirstHeader("WWW-Authenticate"));
        }

        c_8401918.m_1552180(i);
        if (httpResponse.getEntity() != null) {
            String string = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (string != null) {
                try {
                    JsonParser jsonParser = new JsonParser();
                    JsonElement jsonElement = jsonParser.parse(string).getAsJsonObject().get("errorMsg");
                    Optional<String> optional = Optional.ofNullable(jsonElement).map(JsonElement::getAsString);
                    c_8401918.m_4015295(optional.orElse(null));
                } catch (Exception var8) {
                }
            }
        }
    }

    private boolean m_5830533(long l, int i) {
        return l > 0L && i + 1 < 5;
    }

    private C_7971178 m_0832503(long l, int i) throws InterruptedException {
        Thread.sleep(Duration.ofSeconds(l).toMillis());
        return this.m_9294024(i + 1);
    }

    private long m_1178150(HttpResponse httpResponse) {
        return Optional.ofNullable(httpResponse.getFirstHeader("Retry-After")).map(Header::getValue).map(Long::valueOf).orElse(0L);
    }

    public boolean m_3783267() {
        return this.f_4590782.isDone() || this.f_4590782.isCancelled();
    }

    @Environment(EnvType.CLIENT)
    static class C_5904128 extends InputStreamEntity {
        private final long f_6981195;
        private final InputStream f_3763748;
        private final C_1434518 f_0235947;

        public C_5904128(InputStream inputStream, long l, C_1434518 c_1434518) {
            super(inputStream);
            this.f_3763748 = inputStream;
            this.f_6981195 = l;
            this.f_0235947 = c_1434518;
        }

        @Override
        public void writeTo(OutputStream outputStream) throws IOException {
            Args.notNull(outputStream, "Output stream");
            InputStream inputStream = this.f_3763748;

            try {
                byte[] bs = new byte[4096];
                int i;
                if (this.f_6981195 < 0L) {
                    while ((i = inputStream.read(bs)) != -1) {
                        outputStream.write(bs, 0, i);
                        C_1434518 var12 = this.f_0235947;
                        var12.f_0678195 = var12.f_0678195 + i;
                    }
                } else {
                    long l = this.f_6981195;

                    while (l > 0L) {
                        i = inputStream.read(bs, 0, (int)Math.min(4096L, l));
                        if (i == -1) {
                            break;
                        }

                        outputStream.write(bs, 0, i);
                        C_1434518 var7 = this.f_0235947;
                        var7.f_0678195 = var7.f_0678195 + i;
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

