package com.mojang.realmsclient.client;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Iterator;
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
public class FileDownload {
    private static final Logger LOGGER = LogManager.getLogger();
    private volatile boolean cancelled;
    private volatile boolean finished;
    private volatile boolean error;
    private volatile boolean extracting;
    private volatile File tempFile;
    private volatile File resourcePackPath;
    private volatile HttpGet request;
    private Thread currentThread;
    private final RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(120000).setConnectTimeout(120000).build();
    private static final String[] INVALID_FILE_NAMES = new String[]{"CON", "COM", "PRN", "AUX", "CLOCK$", "NUL", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"};

    public long contentLength(String string) {
        CloseableHttpClient closeableHttpClient = null;
        HttpGet httpGet = null;

        long var5;
        try {
            httpGet = new HttpGet(string);
            closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.requestConfig).build();
            CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(httpGet);
            var5 = Long.parseLong(closeableHttpResponse.getFirstHeader("Content-Length").getValue());
            return var5;
        } catch (Throwable var16) {
            LOGGER.error("Unable to get content length for download");
            var5 = 0L;
        } finally {
            if (httpGet != null) {
                httpGet.releaseConnection();
            }

            if (closeableHttpClient != null) {
                try {
                    closeableHttpClient.close();
                } catch (IOException var15) {
                    LOGGER.error((String)"Could not close http client", (Throwable)var15);
                }
            }

        }

        return var5;
    }

    public void download(final WorldDownload worldDownload, final String string, final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, final RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource) {
        if (this.currentThread == null) {
            this.currentThread = new Thread() {
                public void run() {
                    CloseableHttpClient closeableHttpClient = null;
                    boolean var86 = false;

                    CloseableHttpResponse httpResponse4;
                    FileOutputStream outputStream4;
                    DownloadCountingOutputStream downloadCountingOutputStream4;
                    ResourcePackProgressListener resourcePackProgressListener3;
                    label1405: {
                        label1406: {
                            try {
                                var86 = true;
                                FileDownload.this.tempFile = File.createTempFile("backup", ".tar.gz");
                                FileDownload.this.request = new HttpGet(worldDownload.downloadLink);
                                closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(FileDownload.this.requestConfig).build();
                                httpResponse4 = closeableHttpClient.execute(FileDownload.this.request);
                                downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                                if (httpResponse4.getStatusLine().getStatusCode() == 200) {
                                    outputStream4 = new FileOutputStream(FileDownload.this.tempFile);
                                    ProgressListener progressListener = FileDownload.this.new ProgressListener(string.trim(), FileDownload.this.tempFile, realmsAnvilLevelStorageSource, downloadStatus, worldDownload);
                                    downloadCountingOutputStream4 = FileDownload.this.new DownloadCountingOutputStream(outputStream4);
                                    downloadCountingOutputStream4.setListener(progressListener);
                                    IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                                    var86 = false;
                                    break label1405;
                                }

                                FileDownload.this.error = true;
                                FileDownload.this.request.abort();
                                var86 = false;
                            } catch (Exception var99) {
                                FileDownload.LOGGER.error("Caught exception while downloading: " + var99.getMessage());
                                FileDownload.this.error = true;
                                var86 = false;
                                break label1406;
                            } finally {
                                if (var86) {
                                    FileDownload.this.request.releaseConnection();
                                    if (FileDownload.this.tempFile != null) {
                                        FileDownload.this.tempFile.delete();
                                    }

                                    if (!FileDownload.this.error) {
                                        if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                            try {
                                                FileDownload.this.tempFile = File.createTempFile("resources", ".tar.gz");
                                                FileDownload.this.request = new HttpGet(worldDownload.resourcePackUrl);
                                                HttpResponse httpResponse5 = closeableHttpClient.execute(FileDownload.this.request);
                                                downloadStatus.totalBytes = Long.parseLong(httpResponse5.getFirstHeader("Content-Length").getValue());
                                                if (httpResponse5.getStatusLine().getStatusCode() != 200) {
                                                    FileDownload.this.error = true;
                                                    FileDownload.this.request.abort();
                                                    return;
                                                }

                                                OutputStream outputStream5 = new FileOutputStream(FileDownload.this.tempFile);
                                                ResourcePackProgressListener resourcePackProgressListener4 = FileDownload.this.new ResourcePackProgressListener(FileDownload.this.tempFile, downloadStatus, worldDownload);
                                                DownloadCountingOutputStream downloadCountingOutputStream5 = FileDownload.this.new DownloadCountingOutputStream(outputStream5);
                                                downloadCountingOutputStream5.setListener(resourcePackProgressListener4);
                                                IOUtils.copy((InputStream)httpResponse5.getEntity().getContent(), (OutputStream)downloadCountingOutputStream5);
                                            } catch (Exception var91) {
                                                FileDownload.LOGGER.error("Caught exception while downloading: " + var91.getMessage());
                                                FileDownload.this.error = true;
                                            } finally {
                                                FileDownload.this.request.releaseConnection();
                                                if (FileDownload.this.tempFile != null) {
                                                    FileDownload.this.tempFile.delete();
                                                }

                                            }
                                        } else {
                                            FileDownload.this.finished = true;
                                        }
                                    }

                                    if (closeableHttpClient != null) {
                                        try {
                                            closeableHttpClient.close();
                                        } catch (IOException var87) {
                                            FileDownload.LOGGER.error("Failed to close Realms download client");
                                        }
                                    }

                                }
                            }

                            FileDownload.this.request.releaseConnection();
                            if (FileDownload.this.tempFile != null) {
                                FileDownload.this.tempFile.delete();
                            }

                            if (!FileDownload.this.error) {
                                if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                    try {
                                        FileDownload.this.tempFile = File.createTempFile("resources", ".tar.gz");
                                        FileDownload.this.request = new HttpGet(worldDownload.resourcePackUrl);
                                        HttpResponse httpResponse2 = closeableHttpClient.execute(FileDownload.this.request);
                                        downloadStatus.totalBytes = Long.parseLong(httpResponse2.getFirstHeader("Content-Length").getValue());
                                        if (httpResponse2.getStatusLine().getStatusCode() != 200) {
                                            FileDownload.this.error = true;
                                            FileDownload.this.request.abort();
                                            return;
                                        }

                                        OutputStream outputStream = new FileOutputStream(FileDownload.this.tempFile);
                                        ResourcePackProgressListener resourcePackProgressListener = FileDownload.this.new ResourcePackProgressListener(FileDownload.this.tempFile, downloadStatus, worldDownload);
                                        DownloadCountingOutputStream downloadCountingOutputStream = FileDownload.this.new DownloadCountingOutputStream(outputStream);
                                        downloadCountingOutputStream.setListener(resourcePackProgressListener);
                                        IOUtils.copy((InputStream)httpResponse2.getEntity().getContent(), (OutputStream)downloadCountingOutputStream);
                                    } catch (Exception var93) {
                                        FileDownload.LOGGER.error("Caught exception while downloading: " + var93.getMessage());
                                        FileDownload.this.error = true;
                                    } finally {
                                        FileDownload.this.request.releaseConnection();
                                        if (FileDownload.this.tempFile != null) {
                                            FileDownload.this.tempFile.delete();
                                        }

                                    }
                                } else {
                                    FileDownload.this.finished = true;
                                }
                            }

                            if (closeableHttpClient != null) {
                                try {
                                    closeableHttpClient.close();
                                } catch (IOException var88) {
                                    FileDownload.LOGGER.error("Failed to close Realms download client");
                                }
                            }

                            return;
                        }

                        FileDownload.this.request.releaseConnection();
                        if (FileDownload.this.tempFile != null) {
                            FileDownload.this.tempFile.delete();
                        }

                        if (!FileDownload.this.error) {
                            if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                try {
                                    FileDownload.this.tempFile = File.createTempFile("resources", ".tar.gz");
                                    FileDownload.this.request = new HttpGet(worldDownload.resourcePackUrl);
                                    httpResponse4 = closeableHttpClient.execute(FileDownload.this.request);
                                    downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                                    if (httpResponse4.getStatusLine().getStatusCode() != 200) {
                                        FileDownload.this.error = true;
                                        FileDownload.this.request.abort();
                                        return;
                                    }

                                    outputStream4 = new FileOutputStream(FileDownload.this.tempFile);
                                    resourcePackProgressListener3 = FileDownload.this.new ResourcePackProgressListener(FileDownload.this.tempFile, downloadStatus, worldDownload);
                                    downloadCountingOutputStream4 = FileDownload.this.new DownloadCountingOutputStream(outputStream4);
                                    downloadCountingOutputStream4.setListener(resourcePackProgressListener3);
                                    IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                                } catch (Exception var95) {
                                    FileDownload.LOGGER.error("Caught exception while downloading: " + var95.getMessage());
                                    FileDownload.this.error = true;
                                } finally {
                                    FileDownload.this.request.releaseConnection();
                                    if (FileDownload.this.tempFile != null) {
                                        FileDownload.this.tempFile.delete();
                                    }

                                }
                            } else {
                                FileDownload.this.finished = true;
                            }
                        }

                        if (closeableHttpClient != null) {
                            try {
                                closeableHttpClient.close();
                            } catch (IOException var89) {
                                FileDownload.LOGGER.error("Failed to close Realms download client");
                            }

                            return;
                        }

                        return;
                    }

                    FileDownload.this.request.releaseConnection();
                    if (FileDownload.this.tempFile != null) {
                        FileDownload.this.tempFile.delete();
                    }

                    if (!FileDownload.this.error) {
                        if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                            try {
                                FileDownload.this.tempFile = File.createTempFile("resources", ".tar.gz");
                                FileDownload.this.request = new HttpGet(worldDownload.resourcePackUrl);
                                httpResponse4 = closeableHttpClient.execute(FileDownload.this.request);
                                downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                                if (httpResponse4.getStatusLine().getStatusCode() != 200) {
                                    FileDownload.this.error = true;
                                    FileDownload.this.request.abort();
                                    return;
                                }

                                outputStream4 = new FileOutputStream(FileDownload.this.tempFile);
                                resourcePackProgressListener3 = FileDownload.this.new ResourcePackProgressListener(FileDownload.this.tempFile, downloadStatus, worldDownload);
                                downloadCountingOutputStream4 = FileDownload.this.new DownloadCountingOutputStream(outputStream4);
                                downloadCountingOutputStream4.setListener(resourcePackProgressListener3);
                                IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                            } catch (Exception var97) {
                                FileDownload.LOGGER.error("Caught exception while downloading: " + var97.getMessage());
                                FileDownload.this.error = true;
                            } finally {
                                FileDownload.this.request.releaseConnection();
                                if (FileDownload.this.tempFile != null) {
                                    FileDownload.this.tempFile.delete();
                                }

                            }
                        } else {
                            FileDownload.this.finished = true;
                        }
                    }

                    if (closeableHttpClient != null) {
                        try {
                            closeableHttpClient.close();
                        } catch (IOException var90) {
                            FileDownload.LOGGER.error("Failed to close Realms download client");
                        }

                    }
                }
            };
            this.currentThread.setUncaughtExceptionHandler(new RealmsDefaultUncaughtExceptionHandler(LOGGER));
            this.currentThread.start();
        }
    }

    public void cancel() {
        if (this.request != null) {
            this.request.abort();
        }

        if (this.tempFile != null) {
            this.tempFile.delete();
        }

        this.cancelled = true;
    }

    public boolean isFinished() {
        return this.finished;
    }

    public boolean isError() {
        return this.error;
    }

    public boolean isExtracting() {
        return this.extracting;
    }

    public static String findAvailableFolderName(String string) {
        string = string.replaceAll("[\\./\"]", "_");
        String[] var1 = INVALID_FILE_NAMES;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            String string2 = var1[var3];
            if (string.equalsIgnoreCase(string2)) {
                string = "_" + string + "_";
            }
        }

        return string;
    }

    private void untarGzipArchive(String string, File file, RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource) throws IOException {
        Pattern pattern = Pattern.compile(".*-([0-9]+)$");
        int i = 1;
        char[] var7 = RealmsSharedConstants.ILLEGAL_FILE_CHARACTERS;
        int var8 = var7.length;

        for(int var9 = 0; var9 < var8; ++var9) {
            char c = var7[var9];
            string = string.replace(c, '_');
        }

        if (StringUtils.isEmpty(string)) {
            string = "Realm";
        }

        string = findAvailableFolderName(string);

        try {
            Iterator var24 = realmsAnvilLevelStorageSource.getLevelList().iterator();

            while(var24.hasNext()) {
                RealmsLevelSummary realmsLevelSummary = (RealmsLevelSummary)var24.next();
                if (realmsLevelSummary.getLevelId().toLowerCase(Locale.ROOT).startsWith(string.toLowerCase(Locale.ROOT))) {
                    Matcher matcher = pattern.matcher(realmsLevelSummary.getLevelId());
                    if (matcher.matches()) {
                        if (Integer.valueOf(matcher.group(1)) > i) {
                            i = Integer.valueOf(matcher.group(1));
                        }
                    } else {
                        ++i;
                    }
                }
            }
        } catch (Exception var23) {
            LOGGER.error((String)"Error getting level list", (Throwable)var23);
            this.error = true;
            return;
        }

        String string3;
        if (realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string) && i <= 1) {
            string3 = string;
        } else {
            string3 = string + (i == 1 ? "" : "-" + i);
            if (!realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string3)) {
                boolean bl = false;

                while(!bl) {
                    ++i;
                    string3 = string + (i == 1 ? "" : "-" + i);
                    if (realmsAnvilLevelStorageSource.isNewLevelIdAcceptable(string3)) {
                        bl = true;
                    }
                }
            }
        }

        TarArchiveInputStream tarArchiveInputStream = null;
        File file2 = new File(Realms.getGameDirectoryPath(), "saves");
        boolean var20 = false;

        File file5;
        label301: {
            try {
                var20 = true;
                file2.mkdir();
                tarArchiveInputStream = new TarArchiveInputStream(new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(file))));

                for(TarArchiveEntry tarArchiveEntry = tarArchiveInputStream.getNextTarEntry(); tarArchiveEntry != null; tarArchiveEntry = tarArchiveInputStream.getNextTarEntry()) {
                    file5 = new File(file2, tarArchiveEntry.getName().replace("world", string3));
                    if (tarArchiveEntry.isDirectory()) {
                        file5.mkdirs();
                    } else {
                        file5.createNewFile();
                        byte[] bs = new byte[1024];
                        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file5));
                        int j = false;

                        int j;
                        while((j = tarArchiveInputStream.read(bs)) != -1) {
                            bufferedOutputStream.write(bs, 0, j);
                        }

                        bufferedOutputStream.close();
                        Object var32 = null;
                    }
                }

                var20 = false;
                break label301;
            } catch (Exception var21) {
                LOGGER.error((String)"Error extracting world", (Throwable)var21);
                this.error = true;
                var20 = false;
            } finally {
                if (var20) {
                    if (tarArchiveInputStream != null) {
                        tarArchiveInputStream.close();
                    }

                    if (file != null) {
                        file.delete();
                    }

                    realmsAnvilLevelStorageSource.renameLevel(string3, string3.trim());
                    File file6 = new File(file2, string3 + File.separator + "level.dat");
                    Realms.deletePlayerTag(file6);
                    this.resourcePackPath = new File(file2, string3 + File.separator + "resources.zip");
                }
            }

            if (tarArchiveInputStream != null) {
                tarArchiveInputStream.close();
            }

            if (file != null) {
                file.delete();
            }

            realmsAnvilLevelStorageSource.renameLevel(string3, string3.trim());
            file5 = new File(file2, string3 + File.separator + "level.dat");
            Realms.deletePlayerTag(file5);
            this.resourcePackPath = new File(file2, string3 + File.separator + "resources.zip");
            return;
        }

        if (tarArchiveInputStream != null) {
            tarArchiveInputStream.close();
        }

        if (file != null) {
            file.delete();
        }

        realmsAnvilLevelStorageSource.renameLevel(string3, string3.trim());
        file5 = new File(file2, string3 + File.separator + "level.dat");
        Realms.deletePlayerTag(file5);
        this.resourcePackPath = new File(file2, string3 + File.separator + "resources.zip");
    }

    @Environment(EnvType.CLIENT)
    class DownloadCountingOutputStream extends CountingOutputStream {
        private ActionListener listener;

        public DownloadCountingOutputStream(OutputStream outputStream) {
            super(outputStream);
        }

        public void setListener(ActionListener actionListener) {
            this.listener = actionListener;
        }

        protected void afterWrite(int i) throws IOException {
            super.afterWrite(i);
            if (this.listener != null) {
                this.listener.actionPerformed(new ActionEvent(this, 0, (String)null));
            }

        }
    }

    @Environment(EnvType.CLIENT)
    class ResourcePackProgressListener implements ActionListener {
        private final File tempFile;
        private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;
        private final WorldDownload worldDownload;

        private ResourcePackProgressListener(File file, RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, WorldDownload worldDownload) {
            this.tempFile = file;
            this.downloadStatus = downloadStatus;
            this.worldDownload = worldDownload;
        }

        public void actionPerformed(ActionEvent actionEvent) {
            this.downloadStatus.bytesWritten = ((DownloadCountingOutputStream)actionEvent.getSource()).getByteCount();
            if (this.downloadStatus.bytesWritten >= this.downloadStatus.totalBytes && !FileDownload.this.cancelled) {
                try {
                    String string = Hashing.sha1().hashBytes(Files.toByteArray(this.tempFile)).toString();
                    if (string.equals(this.worldDownload.resourcePackHash)) {
                        FileUtils.copyFile(this.tempFile, FileDownload.this.resourcePackPath);
                        FileDownload.this.finished = true;
                    } else {
                        FileDownload.LOGGER.error("Resourcepack had wrong hash (expected " + this.worldDownload.resourcePackHash + ", found " + string + "). Deleting it.");
                        FileUtils.deleteQuietly(this.tempFile);
                        FileDownload.this.error = true;
                    }
                } catch (IOException var3) {
                    FileDownload.LOGGER.error((String)"Error copying resourcepack file", (Object)var3.getMessage());
                    FileDownload.this.error = true;
                }
            }

        }
    }

    @Environment(EnvType.CLIENT)
    class ProgressListener implements ActionListener {
        private final String worldName;
        private final File tempFile;
        private final RealmsAnvilLevelStorageSource levelStorageSource;
        private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;
        private final WorldDownload worldDownload;

        private ProgressListener(String string, File file, RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource, RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, WorldDownload worldDownload) {
            this.worldName = string;
            this.tempFile = file;
            this.levelStorageSource = realmsAnvilLevelStorageSource;
            this.downloadStatus = downloadStatus;
            this.worldDownload = worldDownload;
        }

        public void actionPerformed(ActionEvent actionEvent) {
            this.downloadStatus.bytesWritten = ((DownloadCountingOutputStream)actionEvent.getSource()).getByteCount();
            if (this.downloadStatus.bytesWritten >= this.downloadStatus.totalBytes && !FileDownload.this.cancelled && !FileDownload.this.error) {
                try {
                    FileDownload.this.extracting = true;
                    FileDownload.this.untarGzipArchive(this.worldName, this.tempFile, this.levelStorageSource);
                } catch (IOException var3) {
                    FileDownload.LOGGER.error((String)"Error extracting archive", (Throwable)var3);
                    FileDownload.this.error = true;
                }
            }

        }
    }
}

