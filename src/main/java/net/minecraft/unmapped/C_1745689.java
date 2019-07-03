package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum C_1745689 {
    f_1865352('0'),
    f_2971218('1'),
    f_4962954('2'),
    f_5342600('3'),
    f_3718945('4'),
    f_6439045('5'),
    f_7854096('6'),
    f_5919215('7'),
    f_1599950('8'),
    f_1230355('9'),
    f_4704638('a'),
    f_4633503('b'),
    f_0449229('c'),
    f_0922364('d'),
    f_7775963('e'),
    f_7452683('f'),
    f_8989448('k', true),
    f_9465049('l', true),
    f_0883738('m', true),
    f_3316795('n', true),
    f_0989074('o', true),
    f_8436044('r');

    private static final Map<Character, C_1745689> f_4880341 = Arrays.stream(values())
        .collect(Collectors.toMap(C_1745689::m_6055454, c_1745689 -> (C_1745689)c_1745689));
    private static final Map<String, C_1745689> f_8415025 = Arrays.stream(values())
        .collect(Collectors.toMap(C_1745689::m_4127033, c_1745689 -> (C_1745689)c_1745689));
    private static final Pattern f_4231779 = Pattern.compile("(?i)§[0-9A-FK-OR]");
    private final char f_7639640;
    private final boolean f_6164691;
    private final String f_1561235;

    C_1745689(char c) {
        this(c, false);
    }

    C_1745689(char c, boolean bl) {
        this.f_7639640 = c;
        this.f_6164691 = bl;
        this.f_1561235 = "§" + c;
    }

    public char m_6055454() {
        return this.f_7639640;
    }

    public String m_4127033() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return this.f_1561235;
    }
}

