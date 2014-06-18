package net.minecraft.client.resource.manager;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.SimpleResource;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.pack.ResourcePack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FallbackResourceManager implements ResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final List fallbacks = Lists.newArrayList();
    private final ResourceMetadataSerializerRegistry metadataSerializers;

    public FallbackResourceManager(ResourceMetadataSerializerRegistry var1) {
        this.metadataSerializers = var1;
    }

    public void add(ResourcePack var1) {
        this.fallbacks.add(var1);
    }

    @Override
    public Set getNamespaces() {
        return null;
    }

    @Override
    public Resource getResource(Identifier var1) {
        ResourcePack var2 = null;
        Identifier var3 = getMetadataLocation(var1);

        for (int var4 = this.fallbacks.size() - 1; var4 >= 0; var4--) {
            ResourcePack var5 = (ResourcePack)this.fallbacks.get(var4);
            if (var2 == null && var5.hasResource(var3)) {
                var2 = var5;
            }

            if (var5.hasResource(var1)) {
                InputStream var6 = null;
                if (var2 != null) {
                    var6 = this.wrapResource(var3, var2);
                }

                return new SimpleResource(var5.getName(), var1, this.wrapResource(var1, var5), var6, this.metadataSerializers);
            }
        }

        throw new FileNotFoundException(var1.toString());
    }

    protected InputStream wrapResource(Identifier var1, ResourcePack var2) {
        InputStream var3 = var2.getResource(var1);
        return LOGGER.isDebugEnabled() ? new FallbackResourceManager__WrappedResource(var3, var1, var2.getName()) : var3;
    }

    @Override
    public List getResources(Identifier var1) {
        ArrayList var2 = Lists.newArrayList();
        Identifier var3 = getMetadataLocation(var1);

        for (ResourcePack var5 : this.fallbacks) {
            if (var5.hasResource(var1)) {
                InputStream var6 = var5.hasResource(var3) ? this.wrapResource(var3, var5) : null;
                var2.add(new SimpleResource(var5.getName(), var1, this.wrapResource(var1, var5), var6, this.metadataSerializers));
            }
        }

        if (var2.isEmpty()) {
            throw new FileNotFoundException(var1.toString());
        } else {
            return var2;
        }
    }

    static Identifier getMetadataLocation(Identifier var0) {
        return new Identifier(var0.getNamespace(), var0.getPath() + ".mcmeta");
    }
}

