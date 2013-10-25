package net.minecraft.resource;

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
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;

@Environment(EnvType.CLIENT)
public class DefaultResourcePack implements ResourcePack {
    public static final Set NAMESPACES = ImmutableSet.of("minecraft");
    private final Map assetsIndex = Maps.newHashMap();
    private final File field_22960;

    public DefaultResourcePack(File var1) {
        this.field_22960 = var1;
        this.method_22421(this.field_22960);
    }

    @Override
    public InputStream open(Identifier var1) {
        InputStream var2 = this.openClassLoader(var1);
        if (var2 != null) {
            return var2;
        } else {
            File var3 = (File)this.assetsIndex.get(var1.toString());
            if (var3 != null) {
                return new FileInputStream(var3);
            } else {
                throw new FileNotFoundException(var1.getPath());
            }
        }
    }

    private InputStream openClassLoader(Identifier var1) {
        return DefaultResourcePack.class.getResourceAsStream("/assets/minecraft/" + var1.getPath());
    }

    public void method_22422(String var1, File var2) {
        this.assetsIndex.put(new Identifier(var1).toString(), var2);
    }

    @Override
    public boolean contains(Identifier var1) {
        return this.openClassLoader(var1) != null || this.assetsIndex.containsKey(var1.toString());
    }

    @Override
    public Set getNamespaces() {
        return NAMESPACES;
    }

    public void method_22421(File var1) {
        if (var1.isDirectory()) {
            for (File var5 : var1.listFiles()) {
                this.method_22421(var5);
            }
        } else {
            this.method_22422(AbstractFileResourcePack.relativize(this.field_22960, var1), var1);
        }
    }

    @Override
    public ResourceMetadataProvider parseMetadata(MetadataSerializer var1, String var2) {
        try {
            return AbstractFileResourcePack.parseMetadata(var1, new FileInputStream(new File(this.field_22960, "pack.mcmeta")), var2);
        } catch (FileNotFoundException var4) {
            return null;
        }
    }

    @Override
    public BufferedImage getIcon() {
        return ImageIO.read(DefaultResourcePack.class.getResourceAsStream("/" + new Identifier("pack.png").getPath()));
    }

    @Override
    public String getName() {
        return "Default";
    }
}

