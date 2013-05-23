package net.minecraft.locale;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.IllegalFormatException;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Language {
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    private static Language INSTANCE = new Language("en_US");
    private Properties translations;
    private TreeMap languageNames;
    private TreeMap languageFilePaths = new TreeMap();
    private String currentCode;
    private boolean unicode;

    public Language(String var1) {
        this.translations = new Properties();
        this.load();
        this.loadLanguage(var1, false);
    }

    public static Language getInstance() {
        return INSTANCE;
    }

    private void load() {
        TreeMap var1 = new TreeMap();

        try {
            InputStream var2 = Language.class.getResourceAsStream("/lang/languages.txt");
            if (var2 != null) {
                BufferedReader var3 = new BufferedReader(new InputStreamReader(var2, "UTF-8"));

                for (String var4 = var3.readLine(); var4 != null; var4 = var3.readLine()) {
                    String[] var5 = var4.trim().split("=");
                    if (var5 != null && var5.length == 2) {
                        var1.put(var5[0], var5[1]);
                    }
                }
            }
        } catch (IOException var6) {
            var6.printStackTrace();
            return;
        }

        this.languageNames = var1;
        this.languageNames.put("en_US", "English (US)");
    }

    public TreeMap getLanguageNames() {
        return this.languageNames;
    }

    private void loadTranslations(Properties var1, String var2) {
        BufferedReader var3 = null;
        if (this.languageFilePaths.containsKey(var2)) {
            var3 = new BufferedReader(new InputStreamReader(new FileInputStream((File)this.languageFilePaths.get(var2)), "UTF-8"));
        } else {
            var3 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/lang/" + var2 + ".lang"), "UTF-8"));
        }

        for (String var4 = var3.readLine(); var4 != null; var4 = var3.readLine()) {
            var4 = var4.trim();
            if (!var4.startsWith("#")) {
                String[] var5 = var4.split("=");
                if (var5 != null && var5.length == 2) {
                    String var6 = var5[0];
                    String var7 = var5[1];
                    Matcher var8 = ILLEGAL_CHARACTERS_PATTERN.matcher(var7);
                    var7 = var8.replaceAll("%$1s");
                    var1.setProperty(var6, var7);
                }
            }
        }
    }

    public synchronized void loadLanguage(String var1, boolean var2) {
        if (var2 || !var1.equals(this.currentCode)) {
            Properties var3 = new Properties();

            try {
                this.loadTranslations(var3, "en_US");
            } catch (IOException var9) {
            }

            this.unicode = false;
            if (!"en_US".equals(var1)) {
                try {
                    this.loadTranslations(var3, var1);
                    Enumeration var4 = var3.propertyNames();

                    while (var4.hasMoreElements() && !this.unicode) {
                        Object var5 = var4.nextElement();
                        Object var6 = var3.get(var5);
                        if (var6 != null) {
                            String var7 = var6.toString();

                            for (int var8 = 0; var8 < var7.length(); var8++) {
                                if (var7.charAt(var8) >= 256) {
                                    this.unicode = true;
                                    break;
                                }
                            }
                        }
                    }
                } catch (IOException var10) {
                    var10.printStackTrace();
                    return;
                }
            }

            this.currentCode = var1;
            this.translations = var3;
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

    public synchronized String translate(String var1) {
        return this.translations.getProperty(var1, var1);
    }

    public synchronized String translate(String var1, Object... var2) {
        String var3 = this.translations.getProperty(var1, var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }

    public synchronized boolean hasTranslation(String var1) {
        return this.translations.containsKey(var1);
    }

    public synchronized String translateName(String var1) {
        return this.translations.getProperty(var1 + ".name", "");
    }

    @Environment(EnvType.CLIENT)
    public static boolean isRightToLeft(String var0) {
        return "ar_SA".equals(var0) || "he_IL".equals(var0);
    }

    @Environment(EnvType.CLIENT)
    public synchronized void loadLanguageFromResource(String var1, File var2) {
        int var3 = var1.indexOf(46);
        if (var3 > 0) {
            var1 = var1.substring(0, var3);
        }

        if (!var1.equals("en_US")) {
            this.languageFilePaths.put(var1, var2);
            Properties var4 = new Properties();

            try {
                this.loadTranslations(var4, var1);
                this.languageNames.put(var1, String.format("%s (%s)", var4.getProperty("language.name"), var1));
            } catch (IOException var6) {
            }

            if (var1.contains(this.currentCode)) {
                this.loadLanguage(this.currentCode, true);
            }
        }
    }
}

