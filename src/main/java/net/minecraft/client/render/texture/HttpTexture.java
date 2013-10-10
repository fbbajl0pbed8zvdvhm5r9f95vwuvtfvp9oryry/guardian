package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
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
    private final String url;
    private final HttpImageProcessor processor;
    private BufferedImage image;
    private Thread downloader;
    private boolean uploaded;

    public HttpTexture(String var1, Identifier var2, HttpImageProcessor var3) {
        super(var2);
        this.url = var1;
        this.processor = var3;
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
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.image == null && this.location != null) {
            super.load(var1);
        }

        if (this.downloader == null) {
            this.downloader = new HttpTexture__34366662(this, "Texture Downloader #" + threadIdCounter.incrementAndGet());
            this.downloader.setDaemon(true);
            this.downloader.setName("Skin downloader: " + this.url);
            this.downloader.start();
        }
    }

    public boolean isUploaded() {
        this.upload();
        return this.uploaded;
    }
}

