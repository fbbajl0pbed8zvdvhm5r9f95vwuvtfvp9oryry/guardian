package net.minecraft.util;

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
    private TreeMap field_619;
    private String code;
    private boolean field_621;

    public Language(String var1) {
        this.method_639();
        this.setCode(var1);
    }

    public static Language getInstance() {
        return INSTANCE;
    }

    private void method_639() {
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

        this.field_619 = var1;
        this.field_619.put("en_US", "English (US)");
    }

    public TreeMap method_634() {
        return this.field_619;
    }

    private void method_633(Properties var1, String var2) {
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

    public void setCode(String var1) {
        if (!var1.equals(this.code)) {
            Properties var2 = new Properties();

            try {
                this.method_633(var2, "en_US");
            } catch (IOException var8) {
            }

            this.field_621 = false;
            if (!"en_US".equals(var1)) {
                try {
                    this.method_633(var2, var1);
                    Enumeration var3 = var2.propertyNames();

                    while (var3.hasMoreElements() && !this.field_621) {
                        Object var4 = var3.nextElement();
                        Object var5 = var2.get(var4);
                        if (var5 != null) {
                            String var6 = var5.toString();

                            for (int var7 = 0; var7 < var6.length(); var7++) {
                                if (var6.charAt(var7) >= 256) {
                                    this.field_621 = true;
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

            this.code = var1;
            this.translations = var2;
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
    public String getTranslatedName(String var1) {
        return this.translations.getProperty(var1 + ".name", "");
    }

    @Environment(EnvType.CLIENT)
    public static boolean hasSpecialCharacters(String var0) {
        return "ar_SA".equals(var0) || "he_IL".equals(var0);
    }
}

