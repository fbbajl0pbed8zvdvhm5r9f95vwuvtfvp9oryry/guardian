package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.FileUtils;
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
    private BufferedImage image;
    @Nullable
    private Thread downloader;
    private boolean uploaded;

    public HttpTexture(@Nullable File file, String string, Identifier identifier, @Nullable HttpImageProcessor httpImageProcessor) {
        super(identifier);
        this.fle = file;
        this.url = string;
        this.processor = httpImageProcessor;
    }

    private void upload() {
        if (!this.uploaded) {
            if (this.image != null) {
                if (this.location != null) {
                    this.clearGlId();
                }

                TextureUtil.uploadTexture(super.getGlId(), this.image);
                this.uploaded = true;
            }
        }
    }

    @Override
    public int getGlId() {
        this.upload();
        return super.getGlId();
    }

    public void setImage(BufferedImage bufferedImage) {
        this.image = bufferedImage;
        if (this.processor != null) {
            this.processor.onTextureDownloaded();
        }
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        if (this.image == null && this.location != null) {
            super.load(resourceManager);
        }

        if (this.downloader == null) {
            if (this.fle != null && this.fle.isFile()) {
                LOGGER.debug("Loading http texture from local cache ({})", new Object[]{this.fle});

                try {
                    this.image = ImageIO.read(this.fle);
                    if (this.processor != null) {
                        this.setImage(this.processor.process(this.image));
                    }
                } catch (IOException iOException) {
                    LOGGER.error("Couldn't load skin {}", this.fle, iOException);
                    this.download();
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
                        BufferedImage bufferedImage;
                        if (HttpTexture.this.fle != null) {
                            FileUtils.copyInputStreamToFile(httpURLConnection.getInputStream(), HttpTexture.this.fle);
                            bufferedImage = ImageIO.read(HttpTexture.this.fle);
                        } else {
                            bufferedImage = TextureUtil.readImage(httpURLConnection.getInputStream());
                        }

                        if (HttpTexture.this.processor != null) {
                            bufferedImage = HttpTexture.this.processor.process(bufferedImage);
                        }

                        HttpTexture.this.setImage(bufferedImage);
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
        this.downloader.start();
    }
}

