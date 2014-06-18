package net.minecraft.client.resource.language;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class Locale {
    private static final Splitter SPLITTER = Splitter.on('=').limit(2);
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    Map translations = Maps.newHashMap();
    private boolean unicode;

    public synchronized void load(ResourceManager var1, List var2) {
        this.translations.clear();

        for (String var4 : var2) {
            String var5 = String.format("lang/%s.lang", var4);

            for (String var7 : var1.getNamespaces()) {
                try {
                    this.load(var1.getResources(new Identifier(var7, var5)));
                } catch (IOException var9) {
                }
            }
        }

        this.checkUnicodeUsage();
    }

    public boolean isUnicode() {
        return this.unicode;
    }

    private void checkUnicodeUsage() {
        this.unicode = false;
        int var1 = 0;
        int var2 = 0;

        for (String var4 : this.translations.values()) {
            int var5 = var4.length();
            var2 += var5;

            for (int var6 = 0; var6 < var5; var6++) {
                if (var4.charAt(var6) >= 256) {
                    var1++;
                }
            }
        }

        float var7 = (float)var1 / var2;
        this.unicode = var7 > 0.1;
    }

    private void load(List var1) {
        for (Resource var3 : var1) {
            InputStream var4 = var3.asStream();

            try {
                this.load(var4);
            } finally {
                IOUtils.closeQuietly(var4);
            }
        }
    }

    private void load(InputStream var1) {
        for (String var3 : IOUtils.readLines(var1, Charsets.UTF_8)) {
            if (!var3.isEmpty() && var3.charAt(0) != '#') {
                String[] var4 = Iterables.toArray(SPLITTER.split(var3), String.class);
                if (var4 != null && var4.length == 2) {
                    String var5 = var4[0];
                    String var6 = ILLEGAL_CHARACTERS_PATTERN.matcher(var4[1]).replaceAll("%$1s");
                    this.translations.put(var5, var6);
                }
            }
        }
    }

    private String getTranslationOrKey(String var1) {
        String var2 = (String)this.translations.get(var1);
        return var2 == null ? var1 : var2;
    }

    public String translate(String var1, Object[] var2) {
        String var3 = this.getTranslationOrKey(var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }
}

