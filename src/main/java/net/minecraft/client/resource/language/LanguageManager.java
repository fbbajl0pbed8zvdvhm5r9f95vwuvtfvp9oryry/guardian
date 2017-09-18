package net.minecraft.client.resource.language;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.LanguageResourceMetadata;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Language;
import net.minecraft.util.MetadataSerializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanguageManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MetadataSerializer serializer;
    private String currentLanguageCode;
    protected static final TranslationStorage translationStorage = new TranslationStorage();
    private final Map<String, LanguageDefinition> languageDefs = Maps.newHashMap();

    public LanguageManager(MetadataSerializer metadataSerializer, String string) {
        this.serializer = metadataSerializer;
        this.currentLanguageCode = string;
        I18n.setTranslationStorage(translationStorage);
    }

    public void reloadResourceLanguages(List<ResourcePack> resourcePacks) {
        this.languageDefs.clear();

        for (ResourcePack resourcePack : resourcePacks) {
            try {
                LanguageResourceMetadata languageResourceMetadata = resourcePack.parseMetadata(this.serializer, "language");
                if (languageResourceMetadata != null) {
                    for (LanguageDefinition languageDefinition : languageResourceMetadata.getLanguageDefinitions()) {
                        if (!this.languageDefs.containsKey(languageDefinition.getCode())) {
                            this.languageDefs.put(languageDefinition.getCode(), languageDefinition);
                        }
                    }
                }
            } catch (RuntimeException runtimeException) {
                LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", resourcePack.getName(), runtimeException);
            } catch (IOException iOException) {
                LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", resourcePack.getName(), iOException);
            }
        }
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        List<String> list = Lists.newArrayList("en_us");
        if (!"en_us".equals(this.currentLanguageCode)) {
            list.add(this.currentLanguageCode);
        }

        translationStorage.load(resourceManager, list);
        Language.load(translationStorage.translations);
    }

    public boolean forcesUnicodeFont() {
        return translationStorage.isRightToLeft();
    }

    public boolean isRightToLeft() {
        return this.getLanguage() != null && this.getLanguage().isRightToLeft();
    }

    public void setLanguage(LanguageDefinition language) {
        this.currentLanguageCode = language.getCode();
    }

    public LanguageDefinition getLanguage() {
        String string = this.languageDefs.containsKey(this.currentLanguageCode) ? this.currentLanguageCode : "en_us";
        return this.languageDefs.get(string);
    }

    public SortedSet<LanguageDefinition> getAllLanguages() {
        return Sets.newTreeSet(this.languageDefs.values());
    }

    public LanguageDefinition method_14698(String string) {
        return this.languageDefs.get(string);
    }
}

