package net.minecraft.client.resource;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DirectAssetIndex extends AssetIndex {
    private final File dir;

    public DirectAssetIndex(File file) {
        this.dir = file;
    }

    @Override
    public File getFile(Identifier identifier) {
        return new File(this.dir, identifier.toString().replace(':', '/'));
    }

    @Override
    public File getFile(String string) {
        return new File(this.dir, string);
    }
}

