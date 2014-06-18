package net.minecraft.client.resource.pack;

import com.google.common.collect.ImmutableSet;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;

@Environment(EnvType.CLIENT)
public class BuiltInResourcePack implements ResourcePack {
    public static final Set NAMESPACES = ImmutableSet.of("minecraft", "realms");
    private final Map assets;

    public BuiltInResourcePack(Map var1) {
        this.assets = var1;
    }

    @Override
    public InputStream getResource(Identifier var1) {
        InputStream var2 = this.openResource(var1);
        if (var2 != null) {
            return var2;
        } else {
            InputStream var3 = this.getAsset(var1);
            if (var3 != null) {
                return var3;
            } else {
                throw new FileNotFoundException(var1.getPath());
            }
        }
    }

    public InputStream getAsset(Identifier var1) {
        File var2 = (File)this.assets.get(var1.toString());
        return var2 != null && var2.isFile() ? new FileInputStream(var2) : null;
    }

    private InputStream openResource(Identifier var1) {
        return BuiltInResourcePack.class.getResourceAsStream("/assets/" + var1.getNamespace() + "/" + var1.getPath());
    }

    @Override
    public boolean hasResource(Identifier var1) {
        return this.openResource(var1) != null || this.assets.containsKey(var1.toString());
    }

    @Override
    public Set getNamespaces() {
        return NAMESPACES;
    }

    @Override
    public ResourceMetadataSection getMetadataSection(ResourceMetadataSerializerRegistry var1, String var2) {
        try {
            FileInputStream var3 = new FileInputStream((File)this.assets.get("pack.mcmeta"));
            return CustomResourcePack.getMetadataSection(var1, var3, var2);
        } catch (RuntimeException var4) {
            return null;
        } catch (FileNotFoundException var5) {
            return null;
        }
    }

    @Override
    public BufferedImage getIcon() {
        return TextureUtil.readImage(BuiltInResourcePack.class.getResourceAsStream("/" + new Identifier("pack.png").getPath()));
    }

    @Override
    public String getName() {
        return "Default";
    }
}

