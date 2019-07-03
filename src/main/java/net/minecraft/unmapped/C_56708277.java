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
public class C_56708277 {
    private static final Logger f_97247334 = LogManager.getLogger();
    private volatile boolean f_17619916;
    private volatile boolean f_79167090;
    private volatile boolean f_42400001;
    private volatile boolean f_03918194;
    private volatile File f_55619824;
    private volatile File f_83848410;
    private volatile HttpGet f_71731196;
    private Thread f_79160521;
    private final RequestConfig f_52205209 = RequestConfig.custom().setSocketTimeout(120000).setConnectTimeout(120000).build();
    private static final String[] f_27214947 = new String[]{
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

    public long m_04995911(String string) {
        CloseableHttpClient closeableHttpClient = null;
        HttpGet httpGet = null;

        try {
            httpGet = new HttpGet(string);
            closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.f_52205209).build();
            CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
            return Long.parseLong(closeableHttpResponse.getFirstHeader("Content-Length").getValue());
        } catch (Throwable throwable) {
            f_97247334.error("Unable to get content length for download");
            return 0L;
        } finally {
            if (httpGet != null) {
                httpGet.releaseConnection();
            }

            if (closeableHttpClient != null) {
                try {
                    closeableHttpClient.close();
                } catch (IOException iOException3) {
                    f_97247334.error("Could not close http client", iOException3);
                }
            }
        }
    }

    public void m_48071494(
        final WorldDownload worldDownload,
        final String string,
        final C_66271541.C_05877045 c_05877045,
        final RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource
    ) {
        if (this.f_79160521 == null) {
            this.f_79160521 = new Thread() {
                @Override
                public void run() {
                    CloseableHttpClient closeableHttpClient = null;

                    try {
                        C_56708277.this.f_55619824 = File.createTempFile("backup", ".tar.gz");
                        C_56708277.this.f_71731196 = new HttpGet(worldDownload.f_75941806);
                        closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(C_56708277.this.f_52205209).build();
                        HttpResponse httpResponse = closeableHttpClient.execute(C_56708277.this.f_71731196);
                        c_05877045.f_62328415 = Long.parseLong(httpResponse.getFirstHeader("Content-Length").getValue());
                        if (httpResponse.getStatusLine().getStatusCode() == 200) {
                            OutputStream outputStream2 = new FileOutputStream(C_56708277.this.f_55619824);
                            C_56708277.C_12444317 c_12444317 = C_56708277.this.new C_12444317(
                                string.trim(), C_56708277.this.f_55619824, realmsAnvilLevelStorageSource, c_05877045, worldDownload
                            );
                            C_56708277.C_49345436 c_493454362 = C_56708277.this.new C_49345436(outputStream2);
                            c_493454362.m_72858341(c_12444317);
                            IOUtils.copy(httpResponse.getEntity().getContent(), c_493454362);
                            return;
                        }

                        C_56708277.this.f_42400001 = true;
                        C_56708277.this.f_71731196.abort();
                    } catch (Exception exception3) {
                        C_56708277.f_97247334.error("Caught exception while downloading: " + exception3.getMessage());
                        C_56708277.this.f_42400001 = true;
                        return;
                    } finally {
                        C_56708277.this.f_71731196.releaseConnection();
                        if (C_56708277.this.f_55619824 != null) {
                            C_56708277.this.f_55619824.delete();
                        }

                        if (!C_56708277.this.f_42400001) {
                            if (!worldDownload.f_42431509.isEmpty() && !worldDownload.f_22050051.isEmpty()) {
                                try {
                                    C_56708277.this.f_55619824 = File.createTempFile("resources", ".tar.gz");
                                    C_56708277.this.f_71731196 = new HttpGet(worldDownload.f_42431509);
                                    HttpResponse httpResponse5 = closeableHttpClient.execute(C_56708277.this.f_71731196);
                                    c_05877045.f_62328415 = Long.parseLong(httpResponse5.getFirstHeader("Content-Length").getValue());
                                    if (httpResponse5.getStatusLine().getStatusCode() != 200) {
                                        C_56708277.this.f_42400001 = true;
                                        C_56708277.this.f_71731196.abort();
                                        return;
                                    }

                                    OutputStream outputStream5 = new FileOutputStream(C_56708277.this.f_55619824);
                                    C_56708277.C_12836099 c_128360994 = C_56708277.this.new C_12836099(C_56708277.this.f_55619824, c_05877045, worldDownload);
                                    C_56708277.C_49345436 c_493454365 = C_56708277.this.new C_49345436(outputStream5);
                                    c_493454365.m_72858341(c_128360994);
                                    IOUtils.copy(httpResponse5.getEntity().getContent(), c_493454365);
                                } catch (Exception exception5) {
                                    C_56708277.f_97247334.error("Caught exception while downloading: " + exception5.getMessage());
                                    C_56708277.this.f_42400001 = true;
                                } finally {
                                    C_56708277.this.f_71731196.releaseConnection();
                                    if (C_56708277.this.f_55619824 != null) {
                                        C_56708277.this.f_55619824.delete();
                                    }
                                }
                            } else {
                                C_56708277.this.f_79167090 = true;
                            }
                        }

                        if (closeableHttpClient != null) {
                            try {
                                closeableHttpClient.close();
                            } catch (IOException iOException4) {
                                C_56708277.f_97247334.error("Failed to close Realms download client");
                            }
                        }
                    }
                }
            };
            this.f_79160521.setUncaughtExceptionHandler(new C_17835138(f_97247334));
            this.f_79160521.start();
        }
    }

    public void m_03090739() {
        if (this.f_71731196 != null) {
            this.f_71731196.abort();
        }

        if (this.f_55619824 != null) {
            this.f_55619824.delete();
        }

        this.f_17619916 = true;
    }

    public boolean m_46232761() {
        return this.f_79167090;
    }

    public boolean m_08920260() {
        return this.f_42400001;
    }

    public boolean m_75074686() {
        return this.f_03918194;
    }

    public static String m_92428500(String string) {
        string = string.replaceAll("[\\./\"]", "_");

        for (String string2 : f_27214947) {
            if (string.equalsIgnoreCase(string2)) {
                string = "_" + string + "_";
            }
        }

        return string;
    }

    private void m_04897780(String string, File file, RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource) throws IOException {
        Pattern pattern = Pattern.compile(".*-([0-9]+)$");
        int i = 1;

        for (char c : RealmsSharedConstants.INVALID_FILE_CHARS) {
            string = string.replace(c, '_');
        }

        if (StringUtils.isEmpty(string)) {
            string = "Realm";
        }

        string = m_92428500(string);

        try {
            for (RealmsLevelSummary realmsLevelSummary : realmsAnvilLevelStorageSource.m_27842058()) {
                if (realmsLevelSummary.getSaveName().toLowerCase(Locale.ROOT).startsWith(string.toLowerCase(Locale.ROOT))) {
                    Matcher matcher = pattern.matcher(realmsLevelSummary.getSaveName());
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
            f_97247334.error("Error getting level list", exception);
            this.f_42400001 = true;
            return;
        }

        String string3;
        if (realmsAnvilLevelStorageSource.m_58047813(string) && i <= 1) {
            string3 = string;
        } else {
            string3 = string + (i == 1 ? "" : "-" + i);
            if (!realmsAnvilLevelStorageSource.m_58047813(string3)) {
                boolean bl = false;

                while (!bl) {
                    string3 = string + (++i == 1 ? "" : "-" + i);
                    if (realmsAnvilLevelStorageSource.m_58047813(string3)) {
                        bl = true;
                    }
                }
            }
        }

        TarArchiveInputStream tarArchiveInputStream = null;
        File file2 = new File(Realms.m_29950367(), "saves");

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
            f_97247334.error("Error extracting world", exception2);
            this.f_42400001 = true;
        } finally {
            if (tarArchiveInputStream != null) {
                tarArchiveInputStream.close();
            }

            if (file != null) {
                file.delete();
            }

            RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource4 = realmsAnvilLevelStorageSource;
            realmsAnvilLevelStorageSource4.m_08281079(string3, string3.trim());
            File file6 = new File(file2, string3 + File.separator + "level.dat");
            Realms.m_48283926(file6);
            this.f_83848410 = new File(file2, string3 + File.separator + "resources.zip");
        }
    }

    @Environment(EnvType.CLIENT)
    class C_12444317 implements ActionListener {
        private final String f_73172112;
        private final File f_42834629;
        private final RealmsAnvilLevelStorageSource f_45949705;
        private final C_66271541.C_05877045 f_14407721;
        private final WorldDownload f_14852304;

        private C_12444317(
            String string,
            File file,
            RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource,
            C_66271541.C_05877045 c_05877045,
            WorldDownload worldDownload
        ) {
            this.f_73172112 = string;
            this.f_42834629 = file;
            this.f_45949705 = realmsAnvilLevelStorageSource;
            this.f_14407721 = c_05877045;
            this.f_14852304 = worldDownload;
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            this.f_14407721.f_09703686 = ((C_56708277.C_49345436)actionEvent.getSource()).getByteCount();
            if (this.f_14407721.f_09703686 >= this.f_14407721.f_62328415 && !C_56708277.this.f_17619916 && !C_56708277.this.f_42400001) {
                try {
                    C_56708277.this.f_03918194 = true;
                    C_56708277.this.m_04897780(this.f_73172112, this.f_42834629, this.f_45949705);
                } catch (IOException iOException) {
                    C_56708277.f_97247334.error("Error extracting archive", iOException);
                    C_56708277.this.f_42400001 = true;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_12836099 implements ActionListener {
        private final File f_01036918;
        private final C_66271541.C_05877045 f_14857860;
        private final WorldDownload f_09856863;

        private C_12836099(File file, C_66271541.C_05877045 c_05877045, WorldDownload worldDownload) {
            this.f_01036918 = file;
            this.f_14857860 = c_05877045;
            this.f_09856863 = worldDownload;
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            this.f_14857860.f_09703686 = ((C_56708277.C_49345436)actionEvent.getSource()).getByteCount();
            if (this.f_14857860.f_09703686 >= this.f_14857860.f_62328415 && !C_56708277.this.f_17619916) {
                try {
                    String string = Hashing.sha1().hashBytes(Files.toByteArray(this.f_01036918)).toString();
                    if (string.equals(this.f_09856863.f_22050051)) {
                        FileUtils.copyFile(this.f_01036918, C_56708277.this.f_83848410);
                        C_56708277.this.f_79167090 = true;
                    } else {
                        C_56708277.f_97247334
                            .error("Resourcepack had wrong hash (expected " + this.f_09856863.f_22050051 + ", found " + string + "). Deleting it.");
                        FileUtils.deleteQuietly(this.f_01036918);
                        C_56708277.this.f_42400001 = true;
                    }
                } catch (IOException iOException) {
                    C_56708277.f_97247334.error("Error copying resourcepack file", iOException.getMessage());
                    C_56708277.this.f_42400001 = true;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_49345436 extends CountingOutputStream {
        private ActionListener f_24362593;

        public C_49345436(OutputStream outputStream) {
            super(outputStream);
        }

        public void m_72858341(ActionListener actionListener) {
            this.f_24362593 = actionListener;
        }

        @Override
        protected void afterWrite(int i) throws IOException {
            super.afterWrite(i);
            if (this.f_24362593 != null) {
                this.f_24362593.actionPerformed(new ActionEvent(this, 0, null));
            }
        }
    }
}

