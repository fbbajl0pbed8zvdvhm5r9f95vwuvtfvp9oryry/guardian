package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ResourcePackMetadata implements ResourceMetadataSection {
    private final Text description;
    private final int format;

    public ResourcePackMetadata(Text var1, int var2) {
        this.description = var1;
        this.format = var2;
    }

    public Text getDescription() {
        return this.description;
    }

    public int getFormat() {
        return this.format;
    }
}

