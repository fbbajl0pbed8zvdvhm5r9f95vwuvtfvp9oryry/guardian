package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_526;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PlayerSkinTexture extends AbstractTexture {
    private final String field_6548;
    private final BufferedImageSkinProvider field_6549;
    private BufferedImage field_6550;
    private Thread field_6551;
    private ResourceTexture field_6552;
    private boolean field_6553;

    public PlayerSkinTexture(String var1, Identifier var2, BufferedImageSkinProvider var3) {
        this.field_6548 = var1;
        this.field_6549 = var3;
        this.field_6552 = var2 != null ? new ResourceTexture(var2) : null;
    }

    @Override
    public int getGlId() {
        int var1 = super.getGlId();
        if (!this.field_6553 && this.field_6550 != null) {
            TextureUtil.method_5858(var1, this.field_6550);
            this.field_6553 = true;
        }

        return var1;
    }

    public void method_5821(BufferedImage var1) {
        this.field_6550 = var1;
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.field_6550 == null) {
            if (this.field_6552 != null) {
                this.field_6552.load(var1);
                this.glId = this.field_6552.getGlId();
            }
        } else {
            TextureUtil.method_5858(this.getGlId(), this.field_6550);
        }

        if (this.field_6551 == null) {
            this.field_6551 = new class_526(this);
            this.field_6551.setDaemon(true);
            this.field_6551.setName("Skin downloader: " + this.field_6548);
            this.field_6551.start();
        }
    }

    public boolean method_5819() {
        this.getGlId();
        return this.field_6553;
    }
}

