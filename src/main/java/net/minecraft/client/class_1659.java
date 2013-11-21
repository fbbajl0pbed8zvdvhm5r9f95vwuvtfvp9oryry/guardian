package net.minecraft.client;

import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.client.resource.ResourcePackMetadata;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.DirectoryResourcePack;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class class_1659 {
    private final File field_6624;
    private ResourcePack field_6625;
    private ResourcePackMetadata field_6626;
    private BufferedImage field_6627;
    private Identifier field_6628;

    private class_1659(ResourcePackLoader var1, File var2) {
        this.field_6623 = var1;
        this.field_6624 = var2;
    }

    public void method_5910() {
        this.field_6625 = this.field_6624.isDirectory() ? new DirectoryResourcePack(this.field_6624) : new ZipResourcePack(this.field_6624);
        this.field_6626 = (ResourcePackMetadata)this.field_6625.parseMetadata(this.field_6623.metadataSerializer, "pack");

        try {
            this.field_6627 = this.field_6625.getIcon();
        } catch (IOException var2) {
        }

        if (this.field_6627 == null) {
            this.field_6627 = this.field_6623.defaultResourcePack.getIcon();
        }

        this.method_5912();
    }

    public void method_5911(TextureManager var1) {
        if (this.field_6628 == null) {
            this.field_6628 = var1.registerDynamicTexture("texturepackicon", new NativeImageBackedTexture(this.field_6627));
        }

        var1.bindTexture(this.field_6628);
    }

    public void method_5912() {
        if (this.field_6625 instanceof Closeable) {
            IOUtils.closeQuietly((Closeable)this.field_6625);
        }
    }

    public ResourcePack method_5913() {
        return this.field_6625;
    }

    public String method_5914() {
        return this.field_6625.getName();
    }

    public String method_5915() {
        return this.field_6626 == null
            ? Formatting.RED + "Invalid pack.mcmeta (or missing 'pack' section)"
            : this.field_6626.getDescription().asFormattedString();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else {
            return var1 instanceof class_1659 ? this.toString().equals(var1.toString()) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.toString().hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s:%s:%d", this.field_6624.getName(), this.field_6624.isDirectory() ? "folder" : "zip", this.field_6624.lastModified());
    }
}

