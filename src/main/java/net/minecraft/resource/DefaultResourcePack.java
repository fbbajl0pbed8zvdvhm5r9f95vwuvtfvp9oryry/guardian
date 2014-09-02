package net.minecraft.resource;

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
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;

@Environment(EnvType.CLIENT)
public class DefaultResourcePack implements ResourcePack {
    public static final Set NAMESPACES = ImmutableSet.of("minecraft", "realms");
    private final Map assetsIndex;

    public DefaultResourcePack(Map var1) {
        this.assetsIndex = var1;
    }

    @Override
    public InputStream open(Identifier var1) {
        InputStream var2 = this.openClassLoader(var1);
        if (var2 != null) {
            return var2;
        } else {
            InputStream var3 = this.openFile(var1);
            if (var3 != null) {
                return var3;
            } else {
                throw new FileNotFoundException(var1.getPath());
            }
        }
    }

    public InputStream openFile(Identifier var1) {
        File var2 = (File)this.assetsIndex.get(var1.toString());
        return var2 != null && var2.isFile() ? new FileInputStream(var2) : null;
    }

    private InputStream openClassLoader(Identifier var1) {
        return DefaultResourcePack.class.getResourceAsStream("/assets/" + var1.getNamespace() + "/" + var1.getPath());
    }

    @Override
    public boolean contains(Identifier var1) {
        return this.openClassLoader(var1) != null || this.assetsIndex.containsKey(var1.toString());
    }

    @Override
    public Set getNamespaces() {
        return NAMESPACES;
    }

    @Override
    public ResourceMetadataProvider parseMetadata(MetadataSerializer var1, String var2) {
        try {
            FileInputStream var3 = new FileInputStream((File)this.assetsIndex.get("pack.mcmeta"));
            return AbstractFileResourcePack.parseMetadata(var1, var3, var2);
        } catch (RuntimeException var4) {
            return null;
        } catch (FileNotFoundException var5) {
            return null;
        }
    }

    @Override
    public BufferedImage getIcon() {
        return TextureUtil.create(DefaultResourcePack.class.getResourceAsStream("/" + new Identifier("pack.png").getPath()));
    }

    @Override
    public String getName() {
        return "Default";
    }
}

