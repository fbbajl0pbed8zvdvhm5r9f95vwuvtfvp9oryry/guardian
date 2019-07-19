package net.minecraft;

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

public enum ChatFormatting {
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
    RESET("RESET", 'r', -1, (Integer)null);

    private static final Map<String, ChatFormatting> FORMATTING_BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap((chatFormatting) -> {
        return cleanName(chatFormatting.name);
    }, (chatFormatting) -> {
        return chatFormatting;
    }));
    private static final Pattern STRIP_FORMATTING_PATTERN = Pattern.compile("(?i)§[0-9A-FK-OR]");
    private final String name;
    private final char code;
    private final boolean isFormat;
    private final String toString;
    private final int id;
    @Nullable
    private final Integer color;

    private static String cleanName(String string) {
        return string.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    private ChatFormatting(String string, char c, int i, Integer integer) {
        this(string, c, false, i, integer);
    }

    private ChatFormatting(String string, char c, boolean bl) {
        this(string, c, bl, -1, (Integer)null);
    }

    private ChatFormatting(String string, char c, boolean bl, int i, Integer integer) {
        this.name = string;
        this.code = c;
        this.isFormat = bl;
        this.id = i;
        this.color = integer;
        this.toString = "§" + c;
    }

    @Environment(EnvType.CLIENT)
    public static String getLastColors(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        int i = -1;
        int j = string.length();

        while((i = string.indexOf(167, i + 1)) != -1) {
            if (i < j - 1) {
                ChatFormatting chatFormatting = getByCode(string.charAt(i + 1));
                if (chatFormatting != null) {
                    if (chatFormatting.shouldReset()) {
                        stringBuilder.setLength(0);
                    }

                    if (chatFormatting != RESET) {
                        stringBuilder.append(chatFormatting);
                    }
                }
            }
        }

        return stringBuilder.toString();
    }

    public int getId() {
        return this.id;
    }

    public boolean isFormat() {
        return this.isFormat;
    }

    public boolean isColor() {
        return !this.isFormat && this != RESET;
    }

    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Integer getColor() {
        return this.color;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldReset() {
        return !this.isFormat;
    }

    public String toString() {
        return this.toString;
    }

    @Nullable
    public static String stripFormatting(@Nullable String string) {
        return string == null ? null : STRIP_FORMATTING_PATTERN.matcher(string).replaceAll("");
    }

    @Nullable
    public static ChatFormatting getByName(@Nullable String string) {
        return string == null ? null : (ChatFormatting)FORMATTING_BY_NAME.get(cleanName(string));
    }

    @Nullable
    public static ChatFormatting getById(int i) {
        if (i < 0) {
            return RESET;
        } else {
            ChatFormatting[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                ChatFormatting chatFormatting = var1[var3];
                if (chatFormatting.getId() == i) {
                    return chatFormatting;
                }
            }

            return null;
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static ChatFormatting getByCode(char c) {
        char d = Character.toString(c).toLowerCase(Locale.ROOT).charAt(0);
        ChatFormatting[] var2 = values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            ChatFormatting chatFormatting = var2[var4];
            if (chatFormatting.code == d) {
                return chatFormatting;
            }
        }

        return null;
    }

    public static Collection<String> getNames(boolean bl, boolean bl2) {
        List<String> list = Lists.newArrayList();
        ChatFormatting[] var3 = values();
        int var4 = var3.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            ChatFormatting chatFormatting = var3[var5];
            if ((!chatFormatting.isColor() || bl) && (!chatFormatting.isFormat() || bl2)) {
                list.add(chatFormatting.getName());
            }
        }

        return list;
    }
}

