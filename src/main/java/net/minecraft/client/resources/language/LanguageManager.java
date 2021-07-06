package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanguageManager implements ResourceManagerReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String DEFAULT_LANGUAGE_CODE = "en_us";
    private static final LanguageInfo DEFAULT_LANGUAGE = new LanguageInfo("en_us", "US", "English", false);
    private Map<String, LanguageInfo> languages = ImmutableMap.of("en_us", DEFAULT_LANGUAGE);
    private String currentCode;
    private LanguageInfo currentLanguage = DEFAULT_LANGUAGE;

    public LanguageManager(String currentCode) {
        this.currentCode = currentCode;
    }

    private static Map<String, LanguageInfo> extractLanguages(Stream<PackResources> packResources) {
        Map<String, LanguageInfo> map = Maps.newHashMap();
        packResources.forEach(packResourcesx -> {
            try {
                LanguageMetadataSection languageMetadataSection = packResourcesx.getMetadataSection(LanguageMetadataSection.SERIALIZER);
                if (languageMetadataSection != null) {
                    for (LanguageInfo languageInfo : languageMetadataSection.getLanguages()) {
                        map.putIfAbsent(languageInfo.getCode(), languageInfo);
                    }
                }
            } catch (RuntimeException | IOException exception) {
                LOGGER.warn("Unable to parse language metadata section of resourcepack: {}", packResourcesx.getName(), exception);
            }
        });
        return ImmutableMap.copyOf(map);
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.languages = extractLanguages(resourceManager.listPacks());
        LanguageInfo languageInfo = this.languages.getOrDefault("en_us", DEFAULT_LANGUAGE);
        this.currentLanguage = this.languages.getOrDefault(this.currentCode, languageInfo);
        List<LanguageInfo> list = Lists.newArrayList(languageInfo);
        if (this.currentLanguage != languageInfo) {
            list.add(this.currentLanguage);
        }

        ClientLanguage clientLanguage = ClientLanguage.loadFrom(resourceManager, list);
        I18n.setLanguage(clientLanguage);
        Language.inject(clientLanguage);
    }

    public void setSelected(LanguageInfo currentLanguage) {
        this.currentCode = currentLanguage.getCode();
        this.currentLanguage = currentLanguage;
    }

    public LanguageInfo getSelected() {
        return this.currentLanguage;
    }

    public SortedSet<LanguageInfo> getLanguages() {
        return Sets.newTreeSet(this.languages.values());
    }

    public LanguageInfo getLanguage(String string) {
        return this.languages.get(string);
    }
}

