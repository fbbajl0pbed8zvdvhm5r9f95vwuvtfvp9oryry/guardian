package net.minecraft.client.resource.pack;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;

@Environment(EnvType.CLIENT)
public class BuiltInResourcePack implements ResourcePack {
    public static final Set NAMESPACES = ImmutableSet.of("minecraft");
    private final Map assets = Maps.newHashMap();
    private final File assetsFile;

    public BuiltInResourcePack(File var1) {
        this.assetsFile = var1;
        this.loadAssets(this.assetsFile);
    }

    @Override
    public InputStream getResource(Identifier var1) {
        InputStream var2 = this.openResource(var1);
        if (var2 != null) {
            return var2;
        } else {
            File var3 = (File)this.assets.get(var1.toString());
            if (var3 != null) {
                return new FileInputStream(var3);
            } else {
                throw new FileNotFoundException(var1.getPath());
            }
        }
    }

    private InputStream openResource(Identifier var1) {
        return BuiltInResourcePack.class.getResourceAsStream("/assets/minecraft/" + var1.getPath());
    }

    public void addAsset(String var1, File var2) {
        this.assets.put(new Identifier(var1).toString(), var2);
    }

    @Override
    public boolean hasResource(Identifier var1) {
        return this.openResource(var1) != null || this.assets.containsKey(var1.toString());
    }

    @Override
    public Set getNamespaces() {
        return NAMESPACES;
    }

    public void loadAssets(File var1) {
        if (var1.isDirectory()) {
            for (File var5 : var1.listFiles()) {
                this.loadAssets(var5);
            }
        } else {
            this.addAsset(CustomResourcePack.relativize(this.assetsFile, var1), var1);
        }
    }

    @Override
    public ResourceMetadataSection getMetadataSection(ResourceMetadataSerializerRegistry var1, String var2) {
        try {
            return CustomResourcePack.getMetadataSection(var1, new FileInputStream(new File(this.assetsFile, "pack.mcmeta")), var2);
        } catch (FileNotFoundException var4) {
            return null;
        }
    }

    @Override
    public BufferedImage getIcon() {
        return ImageIO.read(BuiltInResourcePack.class.getResourceAsStream("/" + new Identifier("pack.png").getPath()));
    }

    @Override
    public String getName() {
        return "Default";
    }
}

