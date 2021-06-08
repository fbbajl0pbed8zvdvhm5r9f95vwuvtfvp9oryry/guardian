package net.minecraft.client.resources;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collection;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;

@Environment(EnvType.CLIENT)
public class DefaultClientPackResources extends VanillaPackResources {
    private final AssetIndex assetIndex;

    public DefaultClientPackResources(PackMetadataSection packMetadataSection, AssetIndex assetIndex) {
        super(packMetadataSection, "minecraft", "realms");
        this.assetIndex = assetIndex;
    }

    @Nullable
    @Override
    protected InputStream getResourceAsStream(PackType type, ResourceLocation location) {
        if (type == PackType.CLIENT_RESOURCES) {
            File file = this.assetIndex.getFile(location);
            if (file != null && file.exists()) {
                try {
                    return new FileInputStream(file);
                } catch (FileNotFoundException var5) {
                }
            }
        }

        return super.getResourceAsStream(type, location);
    }

    @Override
    public boolean hasResource(PackType type, ResourceLocation location) {
        if (type == PackType.CLIENT_RESOURCES) {
            File file = this.assetIndex.getFile(location);
            if (file != null && file.exists()) {
                return true;
            }
        }

        return super.hasResource(type, location);
    }

    @Nullable
    @Override
    protected InputStream getResourceAsStream(String path) {
        File file = this.assetIndex.getRootFile(path);
        if (file != null && file.exists()) {
            try {
                return new FileInputStream(file);
            } catch (FileNotFoundException var4) {
            }
        }

        return super.getResourceAsStream(path);
    }

    @Override
    public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, int maxDepth, Predicate<String> filter) {
        Collection<ResourceLocation> collection = super.getResources(type, namespace, path, maxDepth, filter);
        collection.addAll(this.assetIndex.getFiles(path, namespace, maxDepth, filter));
        return collection;
    }
}

