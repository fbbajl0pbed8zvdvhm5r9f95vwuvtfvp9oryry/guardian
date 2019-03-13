package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public enum C_1098427 {
    f_5045218("major_negative", -5, 100, 1, 10),
    f_5678645("minor_negative", -1, 200, 2, 20),
    f_2950877("minor_positive", 1, 200, 2, 20),
    f_4619249("major_positive", 5, 100, 1, 10),
    f_3871531("trading", 1, 25, 2, 20),
    f_0744050("golem", 1, 100, 1, 1);

    public final String f_4783344;
    public final int f_8910424;
    public final int f_9222896;
    public final int f_9052221;
    public final int f_1330545;
    private static final Map<String, C_1098427> f_5379118 = Stream.of(values())
        .collect(ImmutableMap.toImmutableMap(c_1098427 -> c_1098427.f_4783344, Function.identity()));

    C_1098427(String string, int i, int j, int k, int l) {
        this.f_4783344 = string;
        this.f_8910424 = i;
        this.f_9222896 = j;
        this.f_9052221 = k;
        this.f_1330545 = l;
    }

    @Nullable
    public static C_1098427 m_0882400(String string) {
        return f_5379118.get(string);
    }
}

