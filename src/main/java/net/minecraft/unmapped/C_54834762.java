package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum C_54834762 {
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

    private static final Map<Character, C_54834762> f_73895414 = Arrays.stream(values())
        .collect(Collectors.toMap(C_54834762::m_88020210, c_54834762 -> (C_54834762)c_54834762));
    private static final Map<String, C_54834762> f_18082119 = Arrays.stream(values())
        .collect(Collectors.toMap(C_54834762::m_99663495, c_54834762 -> (C_54834762)c_54834762));
    private static final Pattern f_99698114 = Pattern.compile("(?i)§[0-9A-FK-OR]");
    private final char f_85995924;
    private final boolean f_86937199;
    private final String f_97421989;

    C_54834762(char c) {
        this(c, false);
    }

    C_54834762(char c, boolean bl) {
        this.f_85995924 = c;
        this.f_86937199 = bl;
        this.f_97421989 = "§" + c;
    }

    public char m_88020210() {
        return this.f_85995924;
    }

    public String m_99663495() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return this.f_97421989;
    }
}

