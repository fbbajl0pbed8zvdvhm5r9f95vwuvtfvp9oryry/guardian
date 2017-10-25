package net.minecraft.client.resource.metadata;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.metadata.serializer.LanguageMetadataSerializer;

@Environment(EnvType.CLIENT)
public class LanguageMetadata {
    public static final LanguageMetadataSerializer SERIALIZER = new LanguageMetadataSerializer();
    private final Collection<Language> languages;

    public LanguageMetadata(Collection<Language> collection) {
        this.languages = collection;
    }

    public Collection<Language> getLanguages() {
        return this.languages;
    }
}

