package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public enum C_63389796 {
    MAJOR_NEGATIVE("major_negative", -5, 100, 1, 10),
    MINOR_NEGATIVE("minor_negative", -1, 200, 2, 20),
    MINOR_POSITIVE("minor_positive", 1, 200, 2, 20),
    MAJOR_POSITIVE("major_positive", 5, 100, 1, 10),
    TRADING("trading", 1, 25, 2, 20),
    GOLEM("golem", 1, 100, 1, 1);

    public final String f_55982137;
    public final int f_78447467;
    public final int f_47537913;
    public final int f_28098490;
    public final int f_93311734;
    private static final Map<String, C_63389796> f_59431970 = Stream.of(values())
        .collect(ImmutableMap.toImmutableMap(c_63389796 -> c_63389796.f_55982137, Function.identity()));

    C_63389796(String string, int i, int j, int k, int l) {
        this.f_55982137 = string;
        this.f_78447467 = i;
        this.f_47537913 = j;
        this.f_28098490 = k;
        this.f_93311734 = l;
    }

    @Nullable
    public static C_63389796 m_45549255(String string) {
        return f_59431970.get(string);
    }
}

