package net.minecraft.client.resource.metadata;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;

@Environment(EnvType.CLIENT)
public class LanguageResourceMetadata implements ResourceMetadataProvider {
    private final Collection definitions;

    public LanguageResourceMetadata(Collection var1) {
        this.definitions = var1;
    }

    public Collection getLanguageDefinitions() {
        return this.definitions;
    }
}

