package net.minecraft.client.resource.pack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.PackType;

@Environment(EnvType.CLIENT)
public class BuiltInResourcePack extends BuiltInPack {
    private final AssetIndex assets;

    public BuiltInResourcePack(AssetIndex assetIndex) {
        super("minecraft", "realms");
        this.assets = assetIndex;
    }

    @Nullable
    @Override
    protected InputStream openResource(PackType packType, Identifier identifier) {
        if (packType == PackType.CLIENT_RESOURCES) {
            File file = this.assets.getFile(identifier);
            if (file != null && file.exists()) {
                try {
                    return new FileInputStream(file);
                } catch (FileNotFoundException var5) {
                }
            }
        }

        return super.openResource(packType, identifier);
    }

    @Override
    public boolean hasResource(PackType packType, Identifier identifier) {
        if (packType == PackType.CLIENT_RESOURCES) {
            File file = this.assets.getFile(identifier);
            if (file != null && file.exists()) {
                return true;
            }
        }

        return super.hasResource(packType, identifier);
    }

    @Nullable
    @Override
    protected InputStream openResource(String string) {
        File file = this.assets.getFile(string);
        if (file != null && file.exists()) {
            try {
                return new FileInputStream(file);
            } catch (FileNotFoundException var4) {
            }
        }

        return super.openResource(string);
    }

    @Override
    public Collection<Identifier> findResources(PackType packType, String string, int i, Predicate<String> predicate) {
        Collection<Identifier> collection = super.findResources(packType, string, i, predicate);
        collection.addAll(this.assets.getFiles(string, i, predicate).stream().map(Identifier::new).collect(Collectors.toList()));
        return collection;
    }
}

