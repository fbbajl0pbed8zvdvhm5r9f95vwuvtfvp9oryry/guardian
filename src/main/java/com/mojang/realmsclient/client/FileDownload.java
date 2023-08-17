package com.mojang.realmsclient.client;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.ContentValidationException;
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
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class FileDownload {
    static final Logger LOGGER = LogUtils.getLogger();
    volatile boolean cancelled;
    volatile boolean finished;
    volatile boolean error;
    volatile boolean extracting;
    @Nullable
    private volatile File tempFile;
    volatile File resourcePackPath;
    @Nullable
    private volatile HttpGet request;
    @Nullable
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

    public void download(WorldDownload worldDownload, String string, RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, LevelStorageSource levelStorageSource) {
        if (this.currentThread == null) {
            this.currentThread = new Thread(() -> {
                CloseableHttpClient closeableHttpClient = null;
                boolean var90 = false;

                CloseableHttpResponse httpResponse4;
                FileOutputStream outputStream4;
                DownloadCountingOutputStream downloadCountingOutputStream4;
                ResourcePackProgressListener resourcePackProgressListener3;
                label1404: {
                    label1379: {
                        try {
                            var90 = true;
                            this.tempFile = File.createTempFile("backup", ".tar.gz");
                            this.request = new HttpGet(worldDownload.downloadLink);
                            closeableHttpClient = HttpClientBuilder.create().setDefaultRequestConfig(this.requestConfig).build();
                            httpResponse4 = closeableHttpClient.execute(this.request);
                            downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                            if (httpResponse4.getStatusLine().getStatusCode() == 200) {
                                outputStream4 = new FileOutputStream(this.tempFile);
                                ProgressListener progressListener = new ProgressListener(string.trim(), this.tempFile, levelStorageSource, downloadStatus);
                                downloadCountingOutputStream4 = new DownloadCountingOutputStream(outputStream4);
                                downloadCountingOutputStream4.setListener(progressListener);
                                IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                                var90 = false;
                                break label1404;
                            }

                            this.error = true;
                            this.request.abort();
                            var90 = false;
                        } catch (Exception var103) {
                            LOGGER.error((String)"Caught exception while downloading: {}", (Object)var103.getMessage());
                            this.error = true;
                            var90 = false;
                            break label1379;
                        } finally {
                            if (var90) {
                                this.request.releaseConnection();
                                if (this.tempFile != null) {
                                    this.tempFile.delete();
                                }

                                if (!this.error) {
                                    if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                        try {
                                            this.tempFile = File.createTempFile("resources", ".tar.gz");
                                            this.request = new HttpGet(worldDownload.resourcePackUrl);
                                            HttpResponse httpResponse5 = closeableHttpClient.execute(this.request);
                                            downloadStatus.totalBytes = Long.parseLong(httpResponse5.getFirstHeader("Content-Length").getValue());
                                            if (httpResponse5.getStatusLine().getStatusCode() != 200) {
                                                this.error = true;
                                                this.request.abort();
                                                return;
                                            }

                                            OutputStream outputStream5 = new FileOutputStream(this.tempFile);
                                            ResourcePackProgressListener resourcePackProgressListener4 = new ResourcePackProgressListener(this.tempFile, downloadStatus, worldDownload);
                                            DownloadCountingOutputStream downloadCountingOutputStream5 = new DownloadCountingOutputStream(outputStream5);
                                            downloadCountingOutputStream5.setListener(resourcePackProgressListener4);
                                            IOUtils.copy((InputStream)httpResponse5.getEntity().getContent(), (OutputStream)downloadCountingOutputStream5);
                                        } catch (Exception var95) {
                                            LOGGER.error((String)"Caught exception while downloading: {}", (Object)var95.getMessage());
                                            this.error = true;
                                        } finally {
                                            this.request.releaseConnection();
                                            if (this.tempFile != null) {
                                                this.tempFile.delete();
                                            }

                                        }
                                    } else {
                                        this.finished = true;
                                    }
                                }

                                if (closeableHttpClient != null) {
                                    try {
                                        closeableHttpClient.close();
                                    } catch (IOException var91) {
                                        LOGGER.error("Failed to close Realms download client");
                                    }
                                }

                            }
                        }

                        this.request.releaseConnection();
                        if (this.tempFile != null) {
                            this.tempFile.delete();
                        }

                        if (!this.error) {
                            if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                                label1316: {
                                    try {
                                        this.tempFile = File.createTempFile("resources", ".tar.gz");
                                        this.request = new HttpGet(worldDownload.resourcePackUrl);
                                        HttpResponse httpResponse2 = closeableHttpClient.execute(this.request);
                                        downloadStatus.totalBytes = Long.parseLong(httpResponse2.getFirstHeader("Content-Length").getValue());
                                        if (httpResponse2.getStatusLine().getStatusCode() == 200) {
                                            OutputStream outputStream = new FileOutputStream(this.tempFile);
                                            ResourcePackProgressListener resourcePackProgressListener = new ResourcePackProgressListener(this.tempFile, downloadStatus, worldDownload);
                                            DownloadCountingOutputStream downloadCountingOutputStream = new DownloadCountingOutputStream(outputStream);
                                            downloadCountingOutputStream.setListener(resourcePackProgressListener);
                                            IOUtils.copy((InputStream)httpResponse2.getEntity().getContent(), (OutputStream)downloadCountingOutputStream);
                                            break label1316;
                                        }

                                        this.error = true;
                                        this.request.abort();
                                    } catch (Exception var97) {
                                        LOGGER.error((String)"Caught exception while downloading: {}", (Object)var97.getMessage());
                                        this.error = true;
                                        break label1316;
                                    } finally {
                                        this.request.releaseConnection();
                                        if (this.tempFile != null) {
                                            this.tempFile.delete();
                                        }

                                    }

                                    return;
                                }
                            } else {
                                this.finished = true;
                            }
                        }

                        if (closeableHttpClient != null) {
                            try {
                                closeableHttpClient.close();
                            } catch (IOException var92) {
                                LOGGER.error("Failed to close Realms download client");
                            }
                        }

                        return;
                    }

                    this.request.releaseConnection();
                    if (this.tempFile != null) {
                        this.tempFile.delete();
                    }

                    if (!this.error) {
                        if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                            try {
                                this.tempFile = File.createTempFile("resources", ".tar.gz");
                                this.request = new HttpGet(worldDownload.resourcePackUrl);
                                httpResponse4 = closeableHttpClient.execute(this.request);
                                downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                                if (httpResponse4.getStatusLine().getStatusCode() != 200) {
                                    this.error = true;
                                    this.request.abort();
                                    return;
                                }

                                outputStream4 = new FileOutputStream(this.tempFile);
                                resourcePackProgressListener3 = new ResourcePackProgressListener(this.tempFile, downloadStatus, worldDownload);
                                downloadCountingOutputStream4 = new DownloadCountingOutputStream(outputStream4);
                                downloadCountingOutputStream4.setListener(resourcePackProgressListener3);
                                IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                            } catch (Exception var99) {
                                LOGGER.error((String)"Caught exception while downloading: {}", (Object)var99.getMessage());
                                this.error = true;
                            } finally {
                                this.request.releaseConnection();
                                if (this.tempFile != null) {
                                    this.tempFile.delete();
                                }

                            }
                        } else {
                            this.finished = true;
                        }
                    }

                    if (closeableHttpClient != null) {
                        try {
                            closeableHttpClient.close();
                        } catch (IOException var93) {
                            LOGGER.error("Failed to close Realms download client");
                        }

                        return;
                    }

                    return;
                }

                this.request.releaseConnection();
                if (this.tempFile != null) {
                    this.tempFile.delete();
                }

                if (!this.error) {
                    if (!worldDownload.resourcePackUrl.isEmpty() && !worldDownload.resourcePackHash.isEmpty()) {
                        try {
                            this.tempFile = File.createTempFile("resources", ".tar.gz");
                            this.request = new HttpGet(worldDownload.resourcePackUrl);
                            httpResponse4 = closeableHttpClient.execute(this.request);
                            downloadStatus.totalBytes = Long.parseLong(httpResponse4.getFirstHeader("Content-Length").getValue());
                            if (httpResponse4.getStatusLine().getStatusCode() != 200) {
                                this.error = true;
                                this.request.abort();
                                return;
                            }

                            outputStream4 = new FileOutputStream(this.tempFile);
                            resourcePackProgressListener3 = new ResourcePackProgressListener(this.tempFile, downloadStatus, worldDownload);
                            downloadCountingOutputStream4 = new DownloadCountingOutputStream(outputStream4);
                            downloadCountingOutputStream4.setListener(resourcePackProgressListener3);
                            IOUtils.copy((InputStream)httpResponse4.getEntity().getContent(), (OutputStream)downloadCountingOutputStream4);
                        } catch (Exception var101) {
                            LOGGER.error((String)"Caught exception while downloading: {}", (Object)var101.getMessage());
                            this.error = true;
                        } finally {
                            this.request.releaseConnection();
                            if (this.tempFile != null) {
                                this.tempFile.delete();
                            }

                        }
                    } else {
                        this.finished = true;
                    }
                }

                if (closeableHttpClient != null) {
                    try {
                        closeableHttpClient.close();
                    } catch (IOException var94) {
                        LOGGER.error("Failed to close Realms download client");
                    }

                }
            });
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

    void untarGzipArchive(String string, @Nullable File file, LevelStorageSource levelStorageSource) throws IOException {
        Pattern pattern = Pattern.compile(".*-([0-9]+)$");
        int i = 1;
        char[] var7 = SharedConstants.ILLEGAL_FILE_CHARACTERS;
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
            Iterator var53 = levelStorageSource.findLevelCandidates().iterator();

            while(var53.hasNext()) {
                LevelStorageSource.LevelDirectory levelDirectory = (LevelStorageSource.LevelDirectory)var53.next();
                String string2 = levelDirectory.directoryName();
                if (string2.toLowerCase(Locale.ROOT).startsWith(string.toLowerCase(Locale.ROOT))) {
                    Matcher matcher = pattern.matcher(string2);
                    if (matcher.matches()) {
                        int j = Integer.parseInt(matcher.group(1));
                        if (j > i) {
                            i = j;
                        }
                    } else {
                        ++i;
                    }
                }
            }
        } catch (Exception var52) {
            LOGGER.error((String)"Error getting level list", (Throwable)var52);
            this.error = true;
            return;
        }

        String string4;
        if (levelStorageSource.isNewLevelIdAcceptable(string) && i <= 1) {
            string4 = string;
        } else {
            string4 = string + (i == 1 ? "" : "-" + i);
            if (!levelStorageSource.isNewLevelIdAcceptable(string4)) {
                boolean bl = false;

                while(!bl) {
                    ++i;
                    string4 = string + (i == 1 ? "" : "-" + i);
                    if (levelStorageSource.isNewLevelIdAcceptable(string4)) {
                        bl = true;
                    }
                }
            }
        }

        TarArchiveInputStream tarArchiveInputStream = null;
        File file2 = new File(Minecraft.getInstance().gameDirectory.getAbsolutePath(), "saves");
        boolean var35 = false;

        LevelStorageSource.LevelStorageAccess levelStorageAccess2;
        Path path2;
        label463: {
            try {
                var35 = true;
                file2.mkdir();
                tarArchiveInputStream = new TarArchiveInputStream(new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(file))));

                for(TarArchiveEntry tarArchiveEntry = tarArchiveInputStream.getNextTarEntry(); tarArchiveEntry != null; tarArchiveEntry = tarArchiveInputStream.getNextTarEntry()) {
                    File file3 = new File(file2, tarArchiveEntry.getName().replace("world", string4));
                    if (tarArchiveEntry.isDirectory()) {
                        file3.mkdirs();
                    } else {
                        file3.createNewFile();
                        FileOutputStream fileOutputStream = new FileOutputStream(file3);

                        try {
                            IOUtils.copy((InputStream)tarArchiveInputStream, (OutputStream)fileOutputStream);
                        } catch (Throwable var40) {
                            try {
                                fileOutputStream.close();
                            } catch (Throwable var38) {
                                var40.addSuppressed(var38);
                            }

                            throw var40;
                        }

                        fileOutputStream.close();
                    }
                }

                var35 = false;
                break label463;
            } catch (Exception var50) {
                LOGGER.error((String)"Error extracting world", (Throwable)var50);
                this.error = true;
                var35 = false;
            } finally {
                if (var35) {
                    if (tarArchiveInputStream != null) {
                        tarArchiveInputStream.close();
                    }

                    if (file != null) {
                        file.delete();
                    }

                    try {
                        LevelStorageSource.LevelStorageAccess levelStorageAccess3 = levelStorageSource.validateAndCreateAccess(string4);

                        try {
                            levelStorageAccess3.renameLevel(string4.trim());
                            Path path3 = levelStorageAccess3.getLevelPath(LevelResource.LEVEL_DATA_FILE);
                            deletePlayerTag(path3.toFile());
                        } catch (Throwable var41) {
                            if (levelStorageAccess3 != null) {
                                try {
                                    levelStorageAccess3.close();
                                } catch (Throwable var36) {
                                    var41.addSuppressed(var36);
                                }
                            }

                            throw var41;
                        }

                        if (levelStorageAccess3 != null) {
                            levelStorageAccess3.close();
                        }
                    } catch (IOException var42) {
                        LOGGER.error((String)"Failed to rename unpacked realms level {}", (Object)string4, (Object)var42);
                    } catch (ContentValidationException var43) {
                        LOGGER.warn((String)"{}", (Object)var43.getMessage());
                    }

                    this.resourcePackPath = new File(file2, string4 + File.separator + "resources.zip");
                }
            }

            if (tarArchiveInputStream != null) {
                tarArchiveInputStream.close();
            }

            if (file != null) {
                file.delete();
            }

            try {
                levelStorageAccess2 = levelStorageSource.validateAndCreateAccess(string4);

                try {
                    levelStorageAccess2.renameLevel(string4.trim());
                    path2 = levelStorageAccess2.getLevelPath(LevelResource.LEVEL_DATA_FILE);
                    deletePlayerTag(path2.toFile());
                } catch (Throwable var44) {
                    if (levelStorageAccess2 != null) {
                        try {
                            levelStorageAccess2.close();
                        } catch (Throwable var37) {
                            var44.addSuppressed(var37);
                        }
                    }

                    throw var44;
                }

                if (levelStorageAccess2 != null) {
                    levelStorageAccess2.close();
                }
            } catch (IOException var45) {
                LOGGER.error((String)"Failed to rename unpacked realms level {}", (Object)string4, (Object)var45);
            } catch (ContentValidationException var46) {
                LOGGER.warn((String)"{}", (Object)var46.getMessage());
            }

            this.resourcePackPath = new File(file2, string4 + File.separator + "resources.zip");
            return;
        }

        if (tarArchiveInputStream != null) {
            tarArchiveInputStream.close();
        }

        if (file != null) {
            file.delete();
        }

        try {
            levelStorageAccess2 = levelStorageSource.validateAndCreateAccess(string4);

            try {
                levelStorageAccess2.renameLevel(string4.trim());
                path2 = levelStorageAccess2.getLevelPath(LevelResource.LEVEL_DATA_FILE);
                deletePlayerTag(path2.toFile());
            } catch (Throwable var47) {
                if (levelStorageAccess2 != null) {
                    try {
                        levelStorageAccess2.close();
                    } catch (Throwable var39) {
                        var47.addSuppressed(var39);
                    }
                }

                throw var47;
            }

            if (levelStorageAccess2 != null) {
                levelStorageAccess2.close();
            }
        } catch (IOException var48) {
            LOGGER.error((String)"Failed to rename unpacked realms level {}", (Object)string4, (Object)var48);
        } catch (ContentValidationException var49) {
            LOGGER.warn((String)"{}", (Object)var49.getMessage());
        }

        this.resourcePackPath = new File(file2, string4 + File.separator + "resources.zip");
    }

    private static void deletePlayerTag(File file) {
        if (file.exists()) {
            try {
                CompoundTag compoundTag = NbtIo.readCompressed(file);
                CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                compoundTag2.remove("Player");
                NbtIo.writeCompressed(compoundTag, file);
            } catch (Exception var3) {
                LOGGER.info((String)"Exception while removing player tag", (Throwable)var3);
            }
        }

    }

    @Environment(EnvType.CLIENT)
    private class ResourcePackProgressListener implements ActionListener {
        private final File tempFile;
        private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;
        private final WorldDownload worldDownload;

        ResourcePackProgressListener(File file, RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, WorldDownload worldDownload) {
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
                        FileDownload.LOGGER.error((String)"Resourcepack had wrong hash (expected {}, found {}). Deleting it.", (Object)this.worldDownload.resourcePackHash, (Object)string);
                        FileUtils.deleteQuietly(this.tempFile);
                        FileDownload.this.error = true;
                    }
                } catch (IOException var3) {
                    FileDownload.LOGGER.error((String)"Error copying resourcepack file: {}", (Object)var3.getMessage());
                    FileDownload.this.error = true;
                }
            }

        }
    }

    @Environment(EnvType.CLIENT)
    static class DownloadCountingOutputStream extends CountingOutputStream {
        @Nullable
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
    private class ProgressListener implements ActionListener {
        private final String worldName;
        private final File tempFile;
        private final LevelStorageSource levelStorageSource;
        private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;

        ProgressListener(String string, File file, LevelStorageSource levelStorageSource, RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus) {
            this.worldName = string;
            this.tempFile = file;
            this.levelStorageSource = levelStorageSource;
            this.downloadStatus = downloadStatus;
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

