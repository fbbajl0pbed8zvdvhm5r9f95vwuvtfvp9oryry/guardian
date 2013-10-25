package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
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
    private final String field_6548;
    private final BufferedImageSkinProvider field_6549;
    private BufferedImage field_6550;
    private Thread field_6551;
    private boolean field_6553;

    public PlayerSkinTexture(String var1, Identifier var2, BufferedImageSkinProvider var3) {
        super(var2);
        this.field_6548 = var1;
        this.field_6549 = var3;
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
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.field_6550 == null && this.field_6555 != null) {
            super.load(var1);
        }

        if (this.field_6551 == null) {
            this.field_6551 = new class_1878(this, "Texture Downloader #" + field_8080.incrementAndGet());
            this.field_6551.setDaemon(true);
            this.field_6551.setName("Skin downloader: " + this.field_6548);
            this.field_6551.start();
        }
    }

    public boolean method_22374() {
        this.method_6997();
        return this.field_6553;
    }
}

