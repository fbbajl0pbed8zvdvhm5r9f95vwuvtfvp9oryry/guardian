package net.minecraft.client.resource;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2527;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceImpl;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FallbackResourceManager implements ResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final List resourcePacks = Lists.newArrayList();
    private final net.minecraft.util.MetadataSerializer serializer;

    public FallbackResourceManager(net.minecraft.util.MetadataSerializer var1) {
        this.serializer = var1;
    }

    public void addResourcePack(ResourcePack var1) {
        this.resourcePacks.add(var1);
    }

    @Override
    public Set getAllNamespaces() {
        return null;
    }

    @Override
    public Resource getResource(Identifier var1) {
        ResourcePack var2 = null;
        Identifier var3 = method_5883(var1);

        for (int var4 = this.resourcePacks.size() - 1; var4 >= 0; var4--) {
            ResourcePack var5 = (ResourcePack)this.resourcePacks.get(var4);
            if (var2 == null && var5.contains(var3)) {
                var2 = var5;
            }

            if (var5.contains(var1)) {
                InputStream var6 = null;
                if (var2 != null) {
                    var6 = this.method_10362(var3, var2);
                }

                return new ResourceImpl(var5.getName(), var1, this.method_10362(var1, var5), var6, this.serializer);
            }
        }

        throw new FileNotFoundException(var1.toString());
    }

    protected InputStream method_10362(Identifier var1, ResourcePack var2) {
        InputStream var3 = var2.open(var1);
        return LOGGER.isDebugEnabled() ? new class_2527(var3, var1, var2.getName()) : var3;
    }

    @Override
    public List getAllResources(Identifier var1) {
        ArrayList var2 = Lists.newArrayList();
        Identifier var3 = method_5883(var1);

        for (ResourcePack var5 : this.resourcePacks) {
            if (var5.contains(var1)) {
                InputStream var6 = var5.contains(var3) ? this.method_10362(var3, var5) : null;
                var2.add(new ResourceImpl(var5.getName(), var1, this.method_10362(var1, var5), var6, this.serializer));
            }
        }

        if (var2.isEmpty()) {
            throw new FileNotFoundException(var1.toString());
        } else {
            return var2;
        }
    }

    static Identifier method_5883(Identifier var0) {
        return new Identifier(var0.getNamespace(), var0.getPath() + ".mcmeta");
    }
}

