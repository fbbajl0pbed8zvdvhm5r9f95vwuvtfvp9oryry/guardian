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
    private final Map field_6607 = Maps.newHashMap();
    private final File field_6608;

    public DefaultResourcePack(File var1) {
        this.field_6608 = var1;
        this.method_5879(this.field_6608);
    }

    @Override
    public InputStream open(Identifier var1) {
        InputStream var2 = this.openClassLoader(var1);
        if (var2 != null) {
            return var2;
        } else {
            File var3 = (File)this.field_6607.get(var1.toString());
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

    public void method_5880(String var1, File var2) {
        this.field_6607.put(new Identifier(var1).toString(), var2);
    }

    @Override
    public boolean contains(Identifier var1) {
        return this.openClassLoader(var1) != null || this.field_6607.containsKey(var1.toString());
    }

    @Override
    public Set getNamespaces() {
        return NAMESPACES;
    }

    public void method_5879(File var1) {
        if (var1.isDirectory()) {
            for (File var5 : var1.listFiles()) {
                this.method_5879(var5);
            }
        } else {
            this.method_5880(AbstractFileResourcePack.relativize(this.field_6608, var1), var1);
        }
    }

    @Override
    public ResourceMetadataProvider parseMetadata(MetadataSerializer var1, String var2) {
        return AbstractFileResourcePack.parseMetadata(var1, DefaultResourcePack.class.getResourceAsStream("/" + new Identifier("pack.mcmeta").getPath()), var2);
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

