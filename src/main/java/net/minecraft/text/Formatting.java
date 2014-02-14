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
    BLACK("BLACK", '0', 0),
    DARK_BLUE("DARK_BLUE", '1', 1),
    DARK_GREEN("DARK_GREEN", '2', 2),
    DARK_AQUA("DARK_AQUA", '3', 3),
    DARK_RED("DARK_RED", '4', 4),
    DARK_PURPLE("DARK_PURPLE", '5', 5),
    GOLD("GOLD", '6', 6),
    GRAY("GRAY", '7', 7),
    DARK_GRAY("DARK_GRAY", '8', 8),
    BLUE("BLUE", '9', 9),
    GREEN("GREEN", 'a', 10),
    AQUA("AQUA", 'b', 11),
    RED("RED", 'c', 12),
    LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13),
    YELLOW("YELLOW", 'e', 14),
    WHITE("WHITE", 'f', 15),
    OBFUSCATED("OBFUSCATED", 'k', true),
    BOLD("BOLD", 'l', true),
    STRIKETHROUGH("STRIKETHROUGH", 'm', true),
    UNDERLINE("UNDERLINE", 'n', true),
    ITALIC("ITALIC", 'o', true),
    RESET("RESET", 'r', -1);

    private static final Map BY_NAME = Maps.newHashMap();
    private static final Pattern CODE_PATTERN = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FK-OR]");
    private final String name;
    private final char code;
    private final boolean modifier;
    private final String key;
    private final int id;

    private static String condenseName(String var0) {
        return var0.toLowerCase().replaceAll("[^a-z]", "");
    }

    Formatting(String var3, char var4, int var5) {
        this(var3, var4, false, var5);
    }

    Formatting(String var3, char var4, boolean var5) {
        this(var3, var4, var5, -1);
    }

    Formatting(String var3, char var4, boolean var5, int var6) {
        this.name = var3;
        this.code = var4;
        this.modifier = var5;
        this.id = var6;
        this.key = "§" + var4;
    }

    public int getId() {
        return this.id;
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
        return var0 == null ? null : (Formatting)BY_NAME.get(condenseName(var0));
    }

    public static Formatting byId(int var0) {
        if (var0 < 0) {
            return RESET;
        }

        for (Formatting var4 : values()) {
            if (var4.getId() == var0) {
                return var4;
            }
        }

        return null;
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
            BY_NAME.put(condenseName(var3.name), var3);
        }
    }
}

