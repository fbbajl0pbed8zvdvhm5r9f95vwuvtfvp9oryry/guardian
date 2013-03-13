package net.minecraft.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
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
    private Properties translations;
    private TreeMap field_619;
    private TreeMap field_6038 = new TreeMap();
    private String code;
    private boolean field_621;

    public Language(String var1) {
        this.translations = new Properties();
        this.method_639();
        this.method_631(var1, false);
    }

    public static Language getInstance() {
        return INSTANCE;
    }

    private void method_639() {
        TreeMap var1 = new TreeMap();

        try {
            BufferedReader var2 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/lang/languages.txt"), "UTF-8"));

            for (String var3 = var2.readLine(); var3 != null; var3 = var2.readLine()) {
                String[] var4 = var3.trim().split("=");
                if (var4 != null && var4.length == 2) {
                    var1.put(var4[0], var4[1]);
                }
            }
        } catch (IOException var5) {
            var5.printStackTrace();
            return;
        }

        this.field_619 = var1;
        this.field_619.put("en_US", "English (US)");
    }

    public TreeMap method_634() {
        return this.field_619;
    }

    private void method_633(Properties var1, String var2) {
        BufferedReader var3 = null;
        if (this.field_6038.containsKey(var2)) {
            var3 = new BufferedReader(new FileReader((File)this.field_6038.get(var2)));
        } else {
            var3 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/lang/" + var2 + ".lang"), "UTF-8"));
        }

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

    public synchronized void method_631(String var1, boolean var2) {
        if (var2 || !var1.equals(this.code)) {
            Properties var3 = new Properties();

            try {
                this.method_633(var3, "en_US");
            } catch (IOException var9) {
            }

            this.field_621 = false;
            if (!"en_US".equals(var1)) {
                try {
                    this.method_633(var3, var1);
                    Enumeration var4 = var3.propertyNames();

                    while (var4.hasMoreElements() && !this.field_621) {
                        Object var5 = var4.nextElement();
                        Object var6 = var3.get(var5);
                        if (var6 != null) {
                            String var7 = var6.toString();

                            for (int var8 = 0; var8 < var7.length(); var8++) {
                                if (var7.charAt(var8) >= 256) {
                                    this.field_621 = true;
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

            this.code = var1;
            this.translations = var3;
        }
    }

    @Environment(EnvType.CLIENT)
    public String getCode() {
        return this.code;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_638() {
        return this.field_621;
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

    public synchronized String getTranslatedName(String var1) {
        return this.translations.getProperty(var1 + ".name", "");
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasSpecialCharacters(String var0) {
        return "ar_SA".equals(var0) || "he_IL".equals(var0);
    }

    @Environment(EnvType.CLIENT)
    public synchronized void method_5274(String var1, File var2) {
        int var3 = var1.indexOf(46);
        if (var3 > 0) {
            var1 = var1.substring(0, var3);
        }

        this.field_6038.put(var1, var2);
        if (var1.contains(this.code)) {
            this.method_631(this.code, true);
        }
    }
}

