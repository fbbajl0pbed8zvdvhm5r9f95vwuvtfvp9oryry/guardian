package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1878;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class PlayerSkinTexture extends ResourceTexture {
    private static final Logger field_8079 = LogManager.getLogger();
    private static final AtomicInteger field_8080 = new AtomicInteger(0);
    private final File field_8081;
    private final String field_6548;
    private final BufferedImageSkinProvider field_6549;
    private BufferedImage field_6550;
    private Thread field_6551;
    private boolean field_6553;

    public PlayerSkinTexture(File var1, String var2, Identifier var3, BufferedImageSkinProvider var4) {
        super(var3);
        this.field_8081 = var1;
        this.field_6548 = var2;
        this.field_6549 = var4;
    }

    private void method_6997() {
        if (!this.field_6553) {
            if (this.field_6550 != null) {
                if (this.field_6555 != null) {
                    this.clearGlId();
                }

                TextureUtil.method_5858(super.getGlId(), this.field_6550);
                this.field_6553 = true;
            }
        }
    }

    @Override
    public int getGlId() {
        this.method_6997();
        return super.getGlId();
    }

    public void method_6994(BufferedImage var1) {
        this.field_6550 = var1;
        if (this.field_6549 != null) {
            this.field_6549.setAvailable();
        }
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.field_6550 == null && this.field_6555 != null) {
            super.load(var1);
        }

        if (this.field_6551 == null) {
            if (this.field_8081 != null && this.field_8081.isFile()) {
                field_8079.debug("Loading http texture from local cache ({})", new Object[]{this.field_8081});

                try {
                    this.field_6550 = ImageIO.read(this.field_8081);
                    if (this.field_6549 != null) {
                        this.method_6994(this.field_6549.parseSkin(this.field_6550));
                    }
                } catch (IOException var3) {
                    field_8079.error("Couldn't load skin " + this.field_8081, var3);
                    this.method_6993();
                }
            } else {
                this.method_6993();
            }
        }
    }

    protected void method_6993() {
        this.field_6551 = new class_1878(this, "Texture Downloader #" + field_8080.incrementAndGet());
        this.field_6551.setDaemon(true);
        this.field_6551.start();
    }
}

