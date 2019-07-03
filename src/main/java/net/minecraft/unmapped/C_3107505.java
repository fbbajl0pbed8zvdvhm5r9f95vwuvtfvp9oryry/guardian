package net.minecraft.unmapped;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mojang.realmsclient.dto.WorldDownload;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsAnvilLevelStorageSource;
import net.minecraft.realms.RealmsLevelSummary;
import net.minecraft.realms.RealmsSharedConstants;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.CountingOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_3107505 {
    private static final Logger f_4335473 = LogManager.getLogger();
    private volatile boolean f_7866141;
    private volatile boolean f_4500953;
    private volatile boolean f_2854239;
    private volatile boolean f_3119350;
    private volatile File f_7407208;
    private volatile File f_4642077;
    private volatile HttpGet f_6085326;
    private Thread f_3342102;
    private final RequestConfig f_7484080 = RequestConfig.custom().setSocketTimeout(120000).setConnectTimeout(120000).build();
    private static final String[] f_1291368 = new String[]{
        "CON",
        "COM",
        "PRN",
        "AUX",
        "CLOCK$",
        "NUL",
        "COM1",
        "COM2",
        "COM3",
        "COM4",
        "COM5",
        "COM6",
        "COM7",
        "COM8",
        "COM9",
        "LPT1",
        "LPT2",
        "LPT3",
        "LPT4",
        "LPT5",
        "LPT6",
        "LPT7",
        "LPT8",
        "LPT9"
    };

    public long m_0458670(String string) {
        CloseableHttpClient closeableHttpClient = null;
        HttpGet httpGet = null;

        try {
            httpGet = new HttpGet(string);
            closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.f_7484080).build();
            CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
            return Long.parseLong(closeableHttpResponse.getFirstHeader("Content-Length").getValue());
        } catch (Throwable throwable) {
            f_4335473.error("Unable to get content length for download");
            return 0L;
        } finally {
            if (httpGet != null) {
                httpGet.releaseConnection();
            }

            if (closeableHttpClient != null) {
                try {
                    closeableHttpClient.close();
                } catch (IOException iOException3) {
                    f_4335473.error("Could not close http client", iOException3);
                }
            }
        }
    }

    public void m_8877008(
        final WorldDownload worldDownload,
        final String string,
        final C_3090157.C_5467512 c_5467512,
        final RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource
    ) {
        if (this.f_3342102 == null) {
            this.f_3342102 = new Thread() {
                @Override
                public void run() {
                    CloseableHttpClient closeableHttpClient = null;

                    try {
                        C_3107505.this.f_7407208 = File.createTempFile("backup", ".tar.gz");
                        C_3107505.this.f_6085326 = new HttpGet(worldDownload.downloadLink);
                        closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(C_3107505.this.f_7484080).build();
                        HttpResponse httpResponse = closeableHttpClient.execute(C_3107505.this.f_6085326);
                        c_5467512.f_4960449 = Long.parseLong(httpResponse.getFirstHeader("Content-Length").getValue());
                        if (httpResponse.getStatusLine().getStatusCode() == 200) {
                            OutputStream outputStream2 = new FileOutputStream(C_3107505.this.f_7407208);
                            C_3107505.C_5935445 c_5935445 = C_3107505.this.new C_5935445(
                                string.trim(), C_3107505.this.f_7407208, realmsAnvilLevelStorageSource, c_5467512, worldDownload
                            );
                            C_3107505.C_8256495 c_82564952 = C_3107505.this.new C_8256495(outputStream2);
                            c_82564952.m_7272856(c_5935445);
                            IOUtils.copy(httpResponse.getEntity().getContent(), c_82564952);
                            return;
                        }

                        C_3107505.this.f_2854239 = true;
                        C_3107505.this.f_6085326.abort();
                    } catch (Exception exception3) {
                        C_3107505.f_4335473.error("Caught exception while downloading: " + exception3.getMessage());
                        C_3107505.this.f_2854239 = true;
                        return;
                    } finally {
                        C_3107505.this.f_6085326.releaseConnection();
                        if (C_3107505.this.f_7407208 != null) {
                            C_3107505.this.f_7407208.delete();
                        }

                        if (!C_3107505.this.f_2854239) {
                            if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                try {
                                    C_3107505.this.f_7407208 = File.createTempFile("resources", ".tar.gz");
                                    C_3107505.this.f_6085326 = new HttpGet(worldDownload.resourcePackUrl);
                                    HttpResponse httpResponse5 = closeableHttpClient.execute(C_3107505.this.f_6085326);
                                    c_5467512.f_4960449 = Long.parseLong(httpResponse5.getFirstHeader("Content-Length").getValue());
                                    if (httpResponse5.getStatusLine().getStatusCode() != 200) {
                                        C_3107505.this.f_2854239 = true;
                                        C_3107505.this.f_6085326.abort();
                                        return;
                                    }

                                    OutputStream outputStream5 = new FileOutputStream(C_3107505.this.f_7407208);
                                    C_3107505.C_6630421 c_66304214 = C_3107505.this.new C_6630421(C_3107505.this.f_7407208, c_5467512, worldDownload);
                                    C_3107505.C_8256495 c_82564955 = C_3107505.this.new C_8256495(outputStream5);
                                    c_82564955.m_7272856(c_66304214);
                                    IOUtils.copy(httpResponse5.getEntity().getContent(), c_82564955);
                                } catch (Exception exception5) {
                                    C_3107505.f_4335473.error("Caught exception while downloading: " + exception5.getMessage());
                                    C_3107505.this.f_2854239 = true;
                                } finally {
                                    C_3107505.this.f_6085326.releaseConnection();
                                    if (C_3107505.this.f_7407208 != null) {
                                        C_3107505.this.f_7407208.delete();
                                    }
                                }
                            } else {
                                C_3107505.this.f_4500953 = true;
                            }
                        }

                        if (closeableHttpClient != null) {
                            try {
                                closeableHttpClient.close();
                            } catch (IOException iOException4) {
                                C_3107505.f_4335473.error("Failed to close Realms download client");
                            }
                        }
                    }
                }
            };
            this.f_3342102.setUncaughtExceptionHandler(new C_6430922(f_4335473));
            this.f_3342102.start();
        }
    }

    public void m_6023244() {
        if (this.f_6085326 != null) {
            this.f_6085326.abort();
        }

        if (this.f_7407208 != null) {
            this.f_7407208.delete();
        }

        this.f_7866141 = true;
    }

    public boolean m_2661684() {
        return this.f_4500953;
    }

    public boolean m_0929245() {
        return this.f_2854239;
    }

    public boolean m_1034969() {
        return this.f_3119350;
    }

    public static String m_9749086(String string) {
        string = string.replaceAll("[\\./\"]", "_");

        for (String string2 : f_1291368) {
            if (string.equalsIgnoreCase(string2)) {
                string = "_" + string + "_";
            }
        }

        return string;
    }

    private void m_9437386(String string, File file, RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource) throws IOException {
        Pattern pattern = Pattern.compile(".*-([0-9]+)$");
        int i = 1;

        for (char c : RealmsSharedConstants.ILLEGAL_FILE_CHARACTERS) {
            string = string.replace(c, '_');
        }

        if (StringUtils.isEmpty(string)) {
            string = "Realm";
        }

        string = m_9749086(string);

        try {
            for (RealmsLevelSummary realmsLevelSummary : realmsAnvilLevelStorageSource.getLevelList()) {
                if (realmsLevelSummary.getLevelId().toLowerCase(Locale.ROOT).startsWith(string.toLowerCase(Locale.ROOT))) {
                    Matcher matcher = pattern.matcher(realmsLevelSummary.getLevelId());
                    if (matcher.matches()) {
                        if (Integer.valueOf(matcher.group(1)) > i) {
                            i = Integer.valueOf(matcher.group(1));
                        }
                    } else {
                        i++;
                    }
                }
            }
        } catch (Exception exception) {
            f_4335473.error("Error getting level list", exception);
            this.f_2854239 = true;
            return;
        }

        String string3;
        if (realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string) && i <= 1) {
            string3 = string;
        } else {
            string3 = string + (i == 1 ? "" : "-" + i);
            if (!realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string3)) {
                boolean bl = false;

                while (!bl) {
                    string3 = string + (++i == 1 ? "" : "-" + i);
                    if (realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string3)) {
                        bl = true;
                    }
                }
            }
        }

        TarArchiveInputStream tarArchiveInputStream = null;
        File file2 = new File(Realms.getGameDirectoryPath(), "saves");

        try {
            file2.mkdir();
            tarArchiveInputStream = new TarArchiveInputStream(new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(file))));

            for (TarArchiveEntry tarArchiveEntry = tarArchiveInputStream.getNextTarEntry();
                tarArchiveEntry != null;
                tarArchiveEntry = tarArchiveInputStream.getNextTarEntry()
            ) {
                File file3 = new File(file2, tarArchiveEntry.getName().replace("world", string3));
                if (tarArchiveEntry.isDirectory()) {
                    file3.mkdirs();
                } else {
                    file3.createNewFile();
                    byte[] bs = new byte[1024];
                    BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file3));
                    int j = 0;

                    while ((j = tarArchiveInputStream.read(bs)) != -1) {
                        bufferedOutputStream.write(bs, 0, j);
                    }

                    bufferedOutputStream.close();
                    Object var32 = null;
                }
            }
        } catch (Exception exception2) {
            f_4335473.error("Error extracting world", exception2);
            this.f_2854239 = true;
        } finally {
            if (tarArchiveInputStream != null) {
                tarArchiveInputStream.close();
            }

            if (file != null) {
                file.delete();
            }

            RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource4 = realmsAnvilLevelStorageSource;
            realmsAnvilLevelStorageSource4.renameLevel(string3, string3.trim());
            File file6 = new File(file2, string3 + File.separator + "level.dat");
            Realms.deletePlayerTag(file6);
            this.f_4642077 = new File(file2, string3 + File.separator + "resources.zip");
        }
    }

    @Environment(EnvType.CLIENT)
    class C_5935445 implements ActionListener {
        private final String f_2005986;
        private final File f_1758165;
        private final RealmsAnvilLevelStorageSource f_2344209;
        private final C_3090157.C_5467512 f_0019556;
        private final WorldDownload f_4967303;

        private C_5935445(
            String string, File file, RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource, C_3090157.C_5467512 c_5467512, WorldDownload worldDownload
        ) {
            this.f_2005986 = string;
            this.f_1758165 = file;
            this.f_2344209 = realmsAnvilLevelStorageSource;
            this.f_0019556 = c_5467512;
            this.f_4967303 = worldDownload;
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            this.f_0019556.f_4805714 = ((C_3107505.C_8256495)actionEvent.getSource()).getByteCount();
            if (this.f_0019556.f_4805714 >= this.f_0019556.f_4960449 && !C_3107505.this.f_7866141 && !C_3107505.this.f_2854239) {
                try {
                    C_3107505.this.f_3119350 = true;
                    C_3107505.this.m_9437386(this.f_2005986, this.f_1758165, this.f_2344209);
                } catch (IOException iOException) {
                    C_3107505.f_4335473.error("Error extracting archive", iOException);
                    C_3107505.this.f_2854239 = true;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6630421 implements ActionListener {
        private final File f_0522876;
        private final C_3090157.C_5467512 f_6259180;
        private final WorldDownload f_5954981;

        private C_6630421(File file, C_3090157.C_5467512 c_5467512, WorldDownload worldDownload) {
            this.f_0522876 = file;
            this.f_6259180 = c_5467512;
            this.f_5954981 = worldDownload;
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            this.f_6259180.f_4805714 = ((C_3107505.C_8256495)actionEvent.getSource()).getByteCount();
            if (this.f_6259180.f_4805714 >= this.f_6259180.f_4960449 && !C_3107505.this.f_7866141) {
                try {
                    String string = Hashing.sha1().hashBytes(Files.toByteArray(this.f_0522876)).toString();
                    if (string.equals(this.f_5954981.resourcePackHash)) {
                        FileUtils.copyFile(this.f_0522876, C_3107505.this.f_4642077);
                        C_3107505.this.f_4500953 = true;
                    } else {
                        C_3107505.f_4335473
                            .error("Resourcepack had wrong hash (expected " + this.f_5954981.resourcePackHash + ", found " + string + "). Deleting it.");
                        FileUtils.deleteQuietly(this.f_0522876);
                        C_3107505.this.f_2854239 = true;
                    }
                } catch (IOException iOException) {
                    C_3107505.f_4335473.error("Error copying resourcepack file", iOException.getMessage());
                    C_3107505.this.f_2854239 = true;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_8256495 extends CountingOutputStream {
        private ActionListener f_0726616;

        public C_8256495(OutputStream outputStream) {
            super(outputStream);
        }

        public void m_7272856(ActionListener actionListener) {
            this.f_0726616 = actionListener;
        }

        @Override
        protected void afterWrite(int i) throws IOException {
            super.afterWrite(i);
            if (this.f_0726616 != null) {
                this.f_0726616.actionPerformed(new ActionEvent(this, 0, null));
            }
        }
    }
}

