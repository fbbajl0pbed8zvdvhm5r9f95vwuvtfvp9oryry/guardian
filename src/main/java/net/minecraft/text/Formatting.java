package net.minecraft.text;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum Formatting {
    BLACK('0'),
    DARK_BLUE('1'),
    DARK_GREEN('2'),
    DARK_AQUA('3'),
    DARK_RED('4'),
    DARK_PURPLE('5'),
    GOLD('6'),
    GRAY('7'),
    DARK_GRAY('8'),
    BLUE('9'),
    GREEN('a'),
    AQUA('b'),
    RED('c'),
    LIGHT_PURPLE('d'),
    YELLOW('e'),
    WHITE('f'),
    OBFUSCATED('k', true),
    BOLD('l', true),
    STRIKETHROUGH('m', true),
    UNDERLINE('n', true),
    ITALIC('o', true),
    RESET('r');

    private static final Map BY_CODE = Maps.newHashMap();
    private static final Map BY_NAME = Maps.newHashMap();
    private static final Pattern CODE_PATTERN = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FK-OR]");
    private final char code;
    private final boolean modifier;
    private final String key;

    Formatting(char var3) {
        this(var3, false);
    }

    Formatting(char var3, boolean var4) {
        this.code = var3;
        this.modifier = var4;
        this.key = "§" + var3;
    }

    public char getCode() {
        return this.code;
    }

    public boolean isModifier() {
        return this.modifier;
    }

    public boolean isColor() {
        return !this.modifier && this != RESET;
    }

    public String getName() {
        return this.name().toLowerCase();
    }

    @Override
    public String toString() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public static String strip(String var0) {
        return var0 == null ? null : CODE_PATTERN.matcher(var0).replaceAll("");
    }

    public static Formatting byName(String var0) {
        return var0 == null ? null : (Formatting)BY_NAME.get(var0.toLowerCase());
    }

    public static Collection getNames(boolean var0, boolean var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Formatting var6 : values()) {
            if ((!var6.isColor() || var0) && (!var6.isModifier() || var1)) {
                var2.add(var6.getName());
            }
        }

        return var2;
    }

    static {
        for (Formatting var3 : values()) {
            BY_CODE.put(var3.getCode(), var3);
            BY_NAME.put(var3.getName(), var3);
        }
    }
}

