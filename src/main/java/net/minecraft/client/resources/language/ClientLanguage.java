package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientLanguage extends Language {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, String> storage;
    private final boolean defaultRightToLeft;

    private ClientLanguage(Map<String, String> map, boolean bl) {
        this.storage = map;
        this.defaultRightToLeft = bl;
    }

    public static ClientLanguage loadFrom(ResourceManager resourceManager, List<LanguageInfo> list) {
        Map<String, String> map = Maps.newHashMap();
        boolean bl = false;
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            LanguageInfo languageInfo = (LanguageInfo)var4.next();
            bl |= languageInfo.isBidirectional();
            String string = String.format("lang/%s.json", languageInfo.getCode());
            Iterator var7 = resourceManager.getNamespaces().iterator();

            while(var7.hasNext()) {
                String string2 = (String)var7.next();

                try {
                    ResourceLocation resourceLocation = new ResourceLocation(string2, string);
                    appendFrom(resourceManager.getResources(resourceLocation), map);
                } catch (FileNotFoundException var10) {
                } catch (Exception var11) {
                    LOGGER.warn((String)"Skipped language file: {}:{} ({})", (Object)string2, string, var11.toString());
                }
            }
        }

        return new ClientLanguage(ImmutableMap.copyOf((Map)map), bl);
    }

    private static void appendFrom(List<Resource> list, Map<String, String> map) {
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            Resource resource = (Resource)var2.next();

            try {
                InputStream inputStream = resource.getInputStream();
                Throwable var5 = null;

                try {
                    Language.loadFromJson(inputStream, map::put);
                } catch (Throwable var15) {
                    var5 = var15;
                    throw var15;
                } finally {
                    if (inputStream != null) {
                        if (var5 != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable var14) {
                                var5.addSuppressed(var14);
                            }
                        } else {
                            inputStream.close();
                        }
                    }

                }
            } catch (IOException var17) {
                LOGGER.warn((String)"Failed to load translations from {}", (Object)resource, (Object)var17);
            }
        }

    }

    public String getOrDefault(String string) {
        return (String)this.storage.getOrDefault(string, string);
    }

    public boolean has(String string) {
        return this.storage.containsKey(string);
    }

    public boolean isDefaultRightToLeft() {
        return this.defaultRightToLeft;
    }

    public FormattedCharSequence getVisualOrder(FormattedText formattedText) {
        return FormattedBidiReorder.reorder(formattedText, this.defaultRightToLeft);
    }
}

