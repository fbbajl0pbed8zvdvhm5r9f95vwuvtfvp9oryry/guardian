package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.text.Formatting;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class ResourcePacks__Entry {
    private final File file;
    private ResourcePack pack;
    private ResourcePackMetadata metadata;
    private BufferedImage icon;
    private Identifier iconLocation;

    private ResourcePacks__Entry(ResourcePacks var1, File var2) {
        this.loader = var1;
        this.file = var2;
    }

    public void load() {
        this.pack = this.file.isDirectory() ? new DirectoryResourcePack(this.file) : new ZippedResourcePack(this.file);
        this.metadata = (ResourcePackMetadata)this.pack.getMetadataSection(this.loader.metadataSerializers, "pack");

        try {
            this.icon = this.pack.getIcon();
        } catch (IOException var2) {
        }

        if (this.icon == null) {
            this.icon = this.loader.defaultPack.getIcon();
        }

        this.close();
    }

    public void bindIconTexture(TextureManager var1) {
        if (this.iconLocation == null) {
            this.iconLocation = var1.register("texturepackicon", new DynamicTexture(this.icon));
        }

        var1.bind(this.iconLocation);
    }

    public void close() {
        if (this.pack instanceof Closeable) {
            IOUtils.closeQuietly((Closeable)this.pack);
        }
    }

    public ResourcePack get() {
        return this.pack;
    }

    public String getName() {
        return this.pack.getName();
    }

    public String getDescription() {
        return this.metadata == null ? Formatting.RED + "Invalid pack.mcmeta (or missing 'pack' section)" : this.metadata.getDescription().getFormattedString();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else {
            return var1 instanceof ResourcePacks__Entry ? this.toString().equals(var1.toString()) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.toString().hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s:%s:%d", this.file.getName(), this.file.isDirectory() ? "folder" : "zip", this.file.lastModified());
    }
}

