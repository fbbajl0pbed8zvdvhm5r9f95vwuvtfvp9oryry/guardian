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
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.resource.metadata.LanguageMetadata;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.pack.ResourcePack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanguageManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ResourceMetadataSerializerRegistry metadataSerializers;
    private String currentCode;
    protected static final Locale LOCALE = new Locale();
    private final Map<String, Language> languages = Maps.newHashMap();

    public LanguageManager(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string) {
        this.metadataSerializers = resourceMetadataSerializerRegistry;
        this.currentCode = string;
        I18n.setLocale(LOCALE);
    }

    public void reload(List<ResourcePack> list) {
        this.languages.clear();

        for (ResourcePack resourcePack : list) {
            try {
                LanguageMetadata languageMetadata = resourcePack.getMetadataSection(this.metadataSerializers, "language");
                if (languageMetadata != null) {
                    for (Language language : languageMetadata.getLanguages()) {
                        if (!this.languages.containsKey(language.getCode())) {
                            this.languages.put(language.getCode(), language);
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
        if (!"en_us".equals(this.currentCode)) {
            list.add(this.currentCode);
        }

        LOCALE.load(resourceManager, list);
        net.minecraft.locale.Language.setTranslations(LOCALE.translations);
    }

    public boolean isUnicode() {
        return LOCALE.isUnicode();
    }

    public boolean isBidirectional() {
        return this.getLanguage() != null && this.getLanguage().isBidirectional();
    }

    public void setLanguage(Language language) {
        this.currentCode = language.getCode();
    }

    public Language getLanguage() {
        String string = this.languages.containsKey(this.currentCode) ? this.currentCode : "en_us";
        return this.languages.get(string);
    }

    public SortedSet<Language> getLanguages() {
        return Sets.newTreeSet(this.languages.values());
    }

    public Language getLanguage(String string) {
        return this.languages.get(string);
    }
}

