package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class HttpTexture extends SimpleTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger threadIdCounter = new AtomicInteger(0);
    private final File fle;
    private final String url;
    private final HttpImageProcessor processor;
    private BufferedImage image;
    private Thread downloader;
    private boolean uploaded;

    public HttpTexture(File var1, String var2, Identifier var3, HttpImageProcessor var4) {
        super(var3);
        this.fle = var1;
        this.url = var2;
        this.processor = var4;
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

    public void setImage(BufferedImage var1) {
        this.image = var1;
        if (this.processor != null) {
            this.processor.onTextureDownloaded();
        }
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.image == null && this.location != null) {
            super.load(var1);
        }

        if (this.downloader == null) {
            if (this.fle != null && this.fle.isFile()) {
                LOGGER.debug("Loading http texture from local cache ({})", new Object[]{this.fle});

                try {
                    this.image = ImageIO.read(this.fle);
                    if (this.processor != null) {
                        this.setImage(this.processor.process(this.image));
                    }
                } catch (IOException var3) {
                    LOGGER.error("Couldn't load skin " + this.fle, var3);
                    this.download();
                }
            } else {
                this.download();
            }
        }
    }

    protected void download() {
        this.downloader = new HttpTexture__34366662(this, "Texture Downloader #" + threadIdCounter.incrementAndGet());
        this.downloader.setDaemon(true);
        this.downloader.start();
    }
}

