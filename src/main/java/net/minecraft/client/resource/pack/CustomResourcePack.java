package net.minecraft.client.resource.pack;

import com.google.common.base.Charsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class CustomResourcePack implements ResourcePack {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File file;

    public CustomResourcePack(File var1) {
        this.file = var1;
    }

    private static String getPathToResource(Identifier var0) {
        return String.format("%s/%s/%s", "assets", var0.getNamespace(), var0.getPath());
    }

    protected static String relativize(File var0, File var1) {
        return var0.toURI().relativize(var1.toURI()).getPath();
    }

    @Override
    public InputStream getResource(Identifier var1) {
        return this.openResource(getPathToResource(var1));
    }

    @Override
    public boolean hasResource(Identifier var1) {
        return this.hasResource(getPathToResource(var1));
    }

    protected abstract InputStream openResource(String string);

    protected abstract boolean hasResource(String string);

    protected void warnNonLowercaseNamespace(String var1) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: %s in %s", var1, this.file);
    }

    @Override
    public ResourceMetadataSection getMetadataSection(ResourceMetadataSerializerRegistry var1, String var2) {
        return getMetadataSection(var1, this.openResource("pack.mcmeta"), var2);
    }

    static ResourceMetadataSection getMetadataSection(ResourceMetadataSerializerRegistry var0, InputStream var1, String var2) {
        JsonObject var3 = null;
        BufferedReader var4 = null;

        try {
            var4 = new BufferedReader(new InputStreamReader(var1, Charsets.UTF_8));
            var3 = new JsonParser().parse(var4).getAsJsonObject();
        } catch (RuntimeException var9) {
            throw new JsonParseException(var9);
        } finally {
            IOUtils.closeQuietly(var4);
        }

        return var0.readMetadata(var2, var3);
    }

    @Override
    public BufferedImage getIcon() {
        return TextureUtil.readImage(this.openResource("pack.png"));
    }

    @Override
    public String getName() {
        return this.file.getName();
    }
}

