package net.minecraft.client.resource.language;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.ArrayList;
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
    private Map languageDefs = Maps.newHashMap();

    public LanguageManager(MetadataSerializer var1, String var2) {
        this.serializer = var1;
        this.currentLanguageCode = var2;
        I18n.setTranslationStorage(translationStorage);
    }

    public void reloadResourceLanguages(List var1) {
        this.languageDefs.clear();

        for (ResourcePack var3 : var1) {
            try {
                LanguageResourceMetadata var4 = (LanguageResourceMetadata)var3.parseMetadata(this.serializer, "language");
                if (var4 != null) {
                    for (LanguageDefinition var6 : var4.getLanguageDefinitions()) {
                        if (!this.languageDefs.containsKey(var6.getCode())) {
                            this.languageDefs.put(var6.getCode(), var6);
                        }
                    }
                }
            } catch (RuntimeException var7) {
                LOGGER.warn("Unable to parse metadata section of resourcepack: " + var3.getName(), var7);
            } catch (IOException var8) {
                LOGGER.warn("Unable to parse metadata section of resourcepack: " + var3.getName(), var8);
            }
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        ArrayList var2 = Lists.newArrayList("en_US");
        if (!"en_US".equals(this.currentLanguageCode)) {
            var2.add(this.currentLanguageCode);
        }

        translationStorage.load(var1, var2);
        Language.load(translationStorage.translations);
    }

    public boolean forcesUnicodeFont() {
        return translationStorage.isRightToLeft();
    }

    public boolean isRightToLeft() {
        return this.getLanguage() != null && this.getLanguage().isRightToLeft();
    }

    public void setLanguage(LanguageDefinition var1) {
        this.currentLanguageCode = var1.getCode();
    }

    public LanguageDefinition getLanguage() {
        return this.languageDefs.containsKey(this.currentLanguageCode)
            ? (LanguageDefinition)this.languageDefs.get(this.currentLanguageCode)
            : (LanguageDefinition)this.languageDefs.get("en_US");
    }

    public SortedSet getAllLanguages() {
        return Sets.newTreeSet(this.languageDefs.values());
    }
}

