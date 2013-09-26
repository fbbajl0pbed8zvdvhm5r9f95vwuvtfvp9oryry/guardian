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
    private Map languages = Maps.newHashMap();

    public LanguageManager(ResourceMetadataSerializerRegistry var1, String var2) {
        this.metadataSerializers = var1;
        this.currentCode = var2;
        I18n.setLocale(LOCALE);
    }

    public void reload(List var1) {
        this.languages.clear();

        for (ResourcePack var3 : var1) {
            try {
                LanguageMetadata var4 = (LanguageMetadata)var3.getMetadataSection(this.metadataSerializers, "language");
                if (var4 != null) {
                    for (Language var6 : var4.getLanguages()) {
                        if (!this.languages.containsKey(var6.getCode())) {
                            this.languages.put(var6.getCode(), var6);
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
        if (!"en_US".equals(this.currentCode)) {
            var2.add(this.currentCode);
        }

        LOCALE.load(var1, var2);
        net.minecraft.locale.Language.setTranslations(LOCALE.translations);
    }

    public boolean isUnicode() {
        return LOCALE.isUnicode();
    }

    public boolean isBidirectional() {
        return this.getLanguage() != null && this.getLanguage().isBidirectional();
    }

    public void setLanguage(Language var1) {
        this.currentCode = var1.getCode();
    }

    public Language getLanguage() {
        return this.languages.containsKey(this.currentCode) ? (Language)this.languages.get(this.currentCode) : (Language)this.languages.get("en_US");
    }

    public SortedSet getLanguages() {
        return Sets.newTreeSet(this.languages.values());
    }
}

