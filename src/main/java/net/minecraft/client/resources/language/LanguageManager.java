package net.minecraft.client.resources.language;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.server.packs.Pack;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LanguageManager implements ResourceManagerReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final Locale LOCALE = new Locale();
    private String currentCode;
    private final Map<String, Language> languages = Maps.newHashMap();

    public LanguageManager(String string) {
        this.currentCode = string;
        I18n.setLocale(LOCALE);
    }

    public void reload(List<Pack> list) {
        this.languages.clear();
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            Pack pack = (Pack)var2.next();

            try {
                LanguageMetadataSection languageMetadataSection = (LanguageMetadataSection)pack.getMetadataSection(LanguageMetadataSection.SERIALIZER);
                if (languageMetadataSection != null) {
                    Iterator var5 = languageMetadataSection.getLanguages().iterator();

                    while(var5.hasNext()) {
                        Language language = (Language)var5.next();
                        if (!this.languages.containsKey(language.getCode())) {
                            this.languages.put(language.getCode(), language);
                        }
                    }
                }
            } catch (IOException | RuntimeException var7) {
                LOGGER.warn((String)"Unable to parse language metadata section of resourcepack: {}", (Object)pack.getName(), (Object)var7);
            }
        }

    }

    public void onResourceManagerReload(ResourceManager resourceManager) {
        List<String> list = Lists.newArrayList((Object[])("en_us"));
        if (!"en_us".equals(this.currentCode)) {
            list.add(this.currentCode);
        }

        LOCALE.loadFrom(resourceManager, list);
        net.minecraft.locale.Language.forceData(LOCALE.storage);
    }

    public boolean isBidirectional() {
        return this.getSelected() != null && this.getSelected().isBidirectional();
    }

    public void setSelected(Language language) {
        this.currentCode = language.getCode();
    }

    public Language getSelected() {
        String string = this.languages.containsKey(this.currentCode) ? this.currentCode : "en_us";
        return (Language)this.languages.get(string);
    }

    public SortedSet<Language> getLanguages() {
        return Sets.newTreeSet((Iterable)this.languages.values());
    }

    public Language getLanguage(String string) {
        return (Language)this.languages.get(string);
    }
}

