package net.minecraft.client.render.texture;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class HttpTexture extends SimpleTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger threadIdCounter = new AtomicInteger(0);
    @Nullable
    private final File fle;
    private final String url;
    @Nullable
    private final HttpImageProcessor processor;
    @Nullable
    private Thread downloader;
    private volatile boolean uploaded;

    public HttpTexture(@Nullable File file, String string, Identifier identifier, @Nullable HttpImageProcessor httpImageProcessor) {
        super(identifier);
        this.fle = file;
        this.url = string;
        this.processor = httpImageProcessor;
    }

    private void uploadImage(NativeImage nativeImage) {
        TextureUtil.prepareImage(this.getGlId(), nativeImage.getWidth(), nativeImage.getHeight());
        nativeImage.upload(0, 0, 0, false);
    }

    public void setImage(NativeImage nativeImage) {
        if (this.processor != null) {
            this.processor.onTextureDownloaded();
        }

        synchronized (this) {
            this.uploadImage(nativeImage);
            this.uploaded = true;
        }
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        if (!this.uploaded) {
            synchronized (this) {
                super.load(resourceManager);
                this.uploaded = true;
            }
        }

        if (this.downloader == null) {
            if (this.fle != null && this.fle.isFile()) {
                LOGGER.debug("Loading http texture from local cache ({})", this.fle);
                NativeImage nativeImage = null;

                try {
                    try {
                        nativeImage = NativeImage.read(new FileInputStream(this.fle));
                        if (this.processor != null) {
                            nativeImage = this.processor.process(nativeImage);
                        }

                        this.setImage(nativeImage);
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't load skin {}", this.fle, iOException);
                        this.download();
                    }
                } finally {
                    if (nativeImage != null) {
                        nativeImage.close();
                    }
                }
            } else {
                this.download();
            }
        }
    }

    protected void download() {
        this.downloader = new Thread("Texture Downloader #" + threadIdCounter.incrementAndGet()) {
            @Override
            public void run() {
                HttpURLConnection httpURLConnection = null;
                HttpTexture.LOGGER.debug("Downloading http texture from {} to {}", HttpTexture.this.url, HttpTexture.this.fle);

                try {
                    httpURLConnection = (HttpURLConnection)new URL(HttpTexture.this.url).openConnection(Minecraft.getInstance().getNetworkProxy());
                    httpURLConnection.setDoInput(true);
                    httpURLConnection.setDoOutput(false);
                    httpURLConnection.connect();
                    if (httpURLConnection.getResponseCode() / 100 == 2) {
                        InputStream inputStream;
                        if (HttpTexture.this.fle != null) {
                            FileUtils.copyInputStreamToFile(httpURLConnection.getInputStream(), HttpTexture.this.fle);
                            inputStream = new FileInputStream(HttpTexture.this.fle);
                        } else {
                            inputStream = httpURLConnection.getInputStream();
                        }

                        Minecraft.getInstance().submitAsync(() -> {
                            NativeImage nativeImage = null;

                            try {
                                nativeImage = NativeImage.read(inputStream);
                                if (HttpTexture.this.processor != null) {
                                    nativeImage = HttpTexture.this.processor.process(nativeImage);
                                }

                                NativeImage nativeImage2 = nativeImage;
                                Minecraft.getInstance().submitAsync(() -> HttpTexture.this.setImage(nativeImage2));
                            } catch (IOException iOException) {
                                HttpTexture.LOGGER.warn("Error while loading the skin texture", iOException);
                            } finally {
                                if (nativeImage != null) {
                                    nativeImage.close();
                                }

                                IOUtils.closeQuietly(inputStream);
                            }
                        });
                        return;
                    }
                } catch (Exception exception) {
                    HttpTexture.LOGGER.error("Couldn't download http texture", exception);
                    return;
                } finally {
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                }
            }
        };
        this.downloader.setDaemon(true);
        this.downloader.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        this.downloader.start();
    }
}

