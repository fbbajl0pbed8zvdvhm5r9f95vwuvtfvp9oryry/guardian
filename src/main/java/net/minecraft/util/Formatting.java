package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum Formatting {
    BLACK("BLACK", '0', 0, 0),
    DARK_BLUE("DARK_BLUE", '1', 1, 170),
    DARK_GREEN("DARK_GREEN", '2', 2, 43520),
    DARK_AQUA("DARK_AQUA", '3', 3, 43690),
    DARK_RED("DARK_RED", '4', 4, 11141120),
    DARK_PURPLE("DARK_PURPLE", '5', 5, 11141290),
    GOLD("GOLD", '6', 6, 16755200),
    GRAY("GRAY", '7', 7, 11184810),
    DARK_GRAY("DARK_GRAY", '8', 8, 5592405),
    BLUE("BLUE", '9', 9, 5592575),
    GREEN("GREEN", 'a', 10, 5635925),
    AQUA("AQUA", 'b', 11, 5636095),
    RED("RED", 'c', 12, 16733525),
    LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13, 16733695),
    YELLOW("YELLOW", 'e', 14, 16777045),
    WHITE("WHITE", 'f', 15, 16777215),
    OBFUSCATED("OBFUSCATED", 'k', true),
    BOLD("BOLD", 'l', true),
    STRIKETHROUGH("STRIKETHROUGH", 'm', true),
    UNDERLINE("UNDERLINE", 'n', true),
    ITALIC("ITALIC", 'o', true),
    RESET("RESET", 'r', -1, null);

    private static final Map<String, Formatting> BY_NAME = Arrays.stream(values())
        .collect(Collectors.toMap(formatting -> sanitize(formatting.name), formatting -> (Formatting)formatting));
    private static final Pattern FORMATTING_CODE_PATTERN = Pattern.compile("(?i)§[0-9A-FK-OR]");
    private final String name;
    private final char code;
    private final boolean modifier;
    private final String stringValue;
    private final int colorIndex;
    @Nullable
    private final Integer field_16551;

    private static String sanitize(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    Formatting(String string, char c, int i, Integer integer) {
        this(string, c, false, i, integer);
    }

    Formatting(String string, char c, boolean bl) {
        this(string, c, bl, -1, null);
    }

    Formatting(String string, char c, boolean bl, int i, Integer integer) {
        this.name = string;
        this.code = c;
        this.modifier = bl;
        this.colorIndex = i;
        this.field_16551 = integer;
        this.stringValue = "§" + c;
    }

    @Environment(EnvType.CLIENT)
    public static String method_15106(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        int i = -1;
        int j = string.length();

        while ((i = string.indexOf(167, i + 1)) != -1) {
            if (i < j - 1) {
                Formatting formatting = method_15104(string.charAt(i + 1));
                if (formatting != null) {
                    if (formatting.method_15109()) {
                        stringBuilder.setLength(0);
                    }

                    if (formatting != RESET) {
                        stringBuilder.append(formatting);
                    }
                }
            }
        }

        return stringBuilder.toString();
    }

    public int getColorIndex() {
        return this.colorIndex;
    }

    public boolean isModifier() {
        return this.modifier;
    }

    public boolean isColor() {
        return !this.modifier && this != RESET;
    }

    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Integer method_15108() {
        return this.field_16551;
    }

    @Environment(EnvType.CLIENT)
    public boolean method_15109() {
        return !this.modifier;
    }

    @Override
    public String toString() {
        return this.stringValue;
    }

    @Nullable
    public static String strip(@Nullable String string) {
        return string == null ? null : FORMATTING_CODE_PATTERN.matcher(string).replaceAll("");
    }

    @Nullable
    public static Formatting byName(@Nullable String name) {
        return name == null ? null : BY_NAME.get(sanitize(name));
    }

    @Nullable
    public static Formatting byColorIndex(int colorIndex) {
        if (colorIndex < 0) {
            return RESET;
        }

        for (Formatting formatting : values()) {
            if (formatting.getColorIndex() == colorIndex) {
                return formatting;
            }
        }

        return null;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Formatting method_15104(char c) {
        char d = Character.toString(c).toLowerCase(Locale.ROOT).charAt(0);

        for (Formatting formatting : values()) {
            if (formatting.code == d) {
                return formatting;
            }
        }

        return null;
    }

    public static Collection<String> getNames(boolean colors, boolean modifiers) {
        List<String> list = Lists.newArrayList();

        for (Formatting formatting : values()) {
            if ((!formatting.isColor() || colors) && (!formatting.isModifier() || modifiers)) {
                list.add(formatting.getName());
            }
        }

        return list;
    }
}

