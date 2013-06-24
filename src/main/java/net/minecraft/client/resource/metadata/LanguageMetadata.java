package net.minecraft.client.resource.metadata;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanguageMetadata implements ResourceMetadataSection {
    private final Collection languages;

    public LanguageMetadata(Collection var1) {
        this.languages = var1;
    }

    public Collection getLanguages() {
        return this.languages;
    }
}

