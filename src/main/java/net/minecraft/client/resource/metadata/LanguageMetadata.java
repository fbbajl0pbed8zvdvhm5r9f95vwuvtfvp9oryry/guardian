package net.minecraft.client.resource.metadata;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.Language;

@Environment(EnvType.CLIENT)
public class LanguageMetadata implements ResourceMetadataSection {
    private final Collection<Language> languages;

    public LanguageMetadata(Collection<Language> collection) {
        this.languages = collection;
    }

    public Collection<Language> getLanguages() {
        return this.languages;
    }
}

