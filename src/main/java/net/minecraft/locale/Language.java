package net.minecraft.locale;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.IllegalFormatException;
import java.util.Properties;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Language {
    private static Language INSTANCE = new Language("en_US");
    private Properties translations = new Properties();
    private TreeMap languageNames;
    private String currentCode;
    private boolean unicode;

    public Language(String var1) {
        this.load();
        this.loadLanguage(var1);
    }

    public static Language getInstance() {
        return INSTANCE;
    }

    private void load() {
        TreeMap var1 = new TreeMap();

        try {
            BufferedReader var2 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/lang/languages.txt"), "UTF-8"));

            for (String var3 = var2.readLine(); var3 != null; var3 = var2.readLine()) {
                String[] var4 = var3.split("=");
                if (var4 != null && var4.length == 2) {
                    var1.put(var4[0], var4[1]);
                }
            }
        } catch (IOException var5) {
            var5.printStackTrace();
            return;
        }

        this.languageNames = var1;
        this.languageNames.put("en_US", "English (US)");
    }

    public TreeMap getLanguageNames() {
        return this.languageNames;
    }

    private void loadTranslations(Properties var1, String var2) {
        BufferedReader var3 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/lang/" + var2 + ".lang"), "UTF-8"));

        for (String var4 = var3.readLine(); var4 != null; var4 = var3.readLine()) {
            var4 = var4.trim();
            if (!var4.startsWith("#")) {
                String[] var5 = var4.split("=");
                if (var5 != null && var5.length == 2) {
                    var1.setProperty(var5[0], var5[1]);
                }
            }
        }
    }

    public void loadLanguage(String var1) {
        if (!var1.equals(this.currentCode)) {
            Properties var2 = new Properties();

            try {
                this.loadTranslations(var2, "en_US");
            } catch (IOException var8) {
            }

            this.unicode = false;
            if (!"en_US".equals(var1)) {
                try {
                    this.loadTranslations(var2, var1);
                    Enumeration var3 = var2.propertyNames();

                    while (var3.hasMoreElements() && !this.unicode) {
                        Object var4 = var3.nextElement();
                        Object var5 = var2.get(var4);
                        if (var5 != null) {
                            String var6 = var5.toString();

                            for (int var7 = 0; var7 < var6.length(); var7++) {
                                if (var6.charAt(var7) >= 256) {
                                    this.unicode = true;
                                    break;
                                }
                            }
                        }
                    }
                } catch (IOException var9) {
                    var9.printStackTrace();
                    return;
                }
            }

            this.currentCode = var1;
            this.translations = var2;
        }
    }

    @Environment(EnvType.CLIENT)
    public String getCurrentCode() {
        return this.currentCode;
    }

    @Environment(EnvType.CLIENT)
    public boolean isUnicode() {
        return this.unicode;
    }

    public String translate(String var1) {
        return this.translations.getProperty(var1, var1);
    }

    public String translate(String var1, Object... var2) {
        String var3 = this.translations.getProperty(var1, var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }

    @Environment(EnvType.CLIENT)
    public String translateName(String var1) {
        return this.translations.getProperty(var1 + ".name", "");
    }

    @Environment(EnvType.CLIENT)
    public static boolean isRightToLeft(String var0) {
        return "ar_SA".equals(var0) || "he_IL".equals(var0);
    }
}

