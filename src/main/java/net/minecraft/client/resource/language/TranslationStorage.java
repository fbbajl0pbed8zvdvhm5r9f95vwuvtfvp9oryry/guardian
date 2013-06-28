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
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class TranslationStorage {
    private static final Splitter TOKEN_SPLITTER = Splitter.on('=').limit(2);
    private static final Pattern TOKEN_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    Map translations = Maps.newHashMap();
    private boolean rightToLeft;

    public synchronized void load(ResourceManager var1, List var2) {
        this.translations.clear();

        for (String var4 : var2) {
            String var5 = String.format("lang/%s.lang", var4);

            for (String var7 : var1.getAllNamespaces()) {
                try {
                    this.load(var1.getAllResources(new Identifier(var7, var5)));
                } catch (IOException var9) {
                }
            }
        }

        this.setRightToLeft();
    }

    public boolean isRightToLeft() {
        return this.rightToLeft;
    }

    private void setRightToLeft() {
        this.rightToLeft = false;

        for (String var2 : this.translations.values()) {
            for (int var3 = 0; var3 < var2.length(); var3++) {
                if (var2.charAt(var3) >= 256) {
                    this.rightToLeft = true;
                    break;
                }
            }
        }
    }

    private void load(List var1) {
        for (Resource var3 : var1) {
            this.load(var3.getInputStream());
        }
    }

    private void load(InputStream var1) {
        for (String var3 : IOUtils.readLines(var1, Charsets.UTF_8)) {
            if (!var3.isEmpty() && var3.charAt(0) != '#') {
                String[] var4 = Iterables.toArray(TOKEN_SPLITTER.split(var3), String.class);
                if (var4 != null && var4.length == 2) {
                    String var5 = var4[0];
                    String var6 = TOKEN_PATTERN.matcher(var4[1]).replaceAll("%$1s");
                    this.translations.put(var5, var6);
                }
            }
        }
    }

    private String translate(String var1) {
        String var2 = (String)this.translations.get(var1);
        return var2 == null ? var1 : var2;
    }

    public String method_5947(String var1) {
        return this.translate(var1);
    }

    public String translateAndFormat(String var1, Object[] var2) {
        String var3 = this.translate(var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }
}

