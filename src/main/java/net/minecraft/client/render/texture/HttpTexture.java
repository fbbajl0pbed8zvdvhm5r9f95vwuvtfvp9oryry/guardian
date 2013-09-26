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
public class HttpTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger threadIdCounter = new AtomicInteger(0);
    private final String url;
    private final HttpImageProcessor processor;
    private BufferedImage image;
    private Thread downloader;
    private SimpleTexture texture;
    private boolean uploaded;

    public HttpTexture(String var1, Identifier var2, HttpImageProcessor var3) {
        this.url = var1;
        this.processor = var3;
        this.texture = var2 != null ? new SimpleTexture(var2) : null;
    }

    @Override
    public int getGlId() {
        int var1 = super.getGlId();
        if (!this.uploaded && this.image != null) {
            TextureUtil.uploadTexture(var1, this.image);
            this.uploaded = true;
        }

        return var1;
    }

    public void setImage(BufferedImage var1) {
        this.image = var1;
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.image == null) {
            if (this.texture != null) {
                this.texture.load(var1);
                this.glId = this.texture.getGlId();
            }
        } else {
            TextureUtil.uploadTexture(this.getGlId(), this.image);
        }

        if (this.downloader == null) {
            this.downloader = new HttpTexture__34366662(this, "Texture Downloader #" + threadIdCounter.incrementAndGet());
            this.downloader.setDaemon(true);
            this.downloader.setName("Skin downloader: " + this.url);
            this.downloader.start();
        }
    }

    public boolean isUploaded() {
        this.getGlId();
        return this.uploaded;
    }
}

