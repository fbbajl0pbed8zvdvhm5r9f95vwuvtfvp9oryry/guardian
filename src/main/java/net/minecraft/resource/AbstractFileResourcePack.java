package net.minecraft.resource;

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
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class AbstractFileResourcePack implements ResourcePack {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File base;

    public AbstractFileResourcePack(File var1) {
        this.base = var1;
    }

    private static String getFilename(Identifier var0) {
        return String.format("%s/%s/%s", "assets", var0.getNamespace(), var0.getPath());
    }

    protected static String relativize(File var0, File var1) {
        return var0.toURI().relativize(var1.toURI()).getPath();
    }

    @Override
    public InputStream open(Identifier var1) {
        return this.openFile(getFilename(var1));
    }

    @Override
    public boolean contains(Identifier var1) {
        return this.containsFile(getFilename(var1));
    }

    protected abstract InputStream openFile(String name);

    protected abstract boolean containsFile(String name);

    protected void warnNonLowercaseNamespace(String var1) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: %s in %s", var1, this.base);
    }

    @Override
    public ResourceMetadataProvider parseMetadata(MetadataSerializer var1, String var2) {
        return parseMetadata(var1, this.openFile("pack.mcmeta"), var2);
    }

    static ResourceMetadataProvider parseMetadata(MetadataSerializer var0, InputStream var1, String var2) {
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

        return var0.fromJson(var2, var3);
    }

    @Override
    public BufferedImage getIcon() {
        return TextureUtil.create(this.openFile("pack.png"));
    }

    @Override
    public String getName() {
        return this.base.getName();
    }
}

