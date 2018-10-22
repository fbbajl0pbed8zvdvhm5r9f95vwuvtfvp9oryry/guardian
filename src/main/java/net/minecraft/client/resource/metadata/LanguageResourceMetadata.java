package net.minecraft.client.resource.metadata;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.LanguageMetadataSerializer;
import net.minecraft.client.resource.language.LanguageDefinition;

@Environment(EnvType.CLIENT)
public class LanguageResourceMetadata {
    public static final LanguageMetadataSerializer field_21049 = new LanguageMetadataSerializer();
    private final Collection<LanguageDefinition> definitions;

    public LanguageResourceMetadata(Collection<LanguageDefinition> collection) {
        this.definitions = collection;
    }

    public Collection<LanguageDefinition> getLanguageDefinitions() {
        return this.definitions;
    }
}

