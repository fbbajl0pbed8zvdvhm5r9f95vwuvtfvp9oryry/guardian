package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.util.Utils;
import org.apache.commons.lang3.math.NumberUtils;

public class C_3668844 extends C_2182729 {
    private static final Splitter f_5335317 = Splitter.on(';').limit(5);
    private static final Splitter f_0311645 = Splitter.on(',');
    private static final Splitter f_6762388 = Splitter.on('x').limit(2);
    private static final Splitter f_8532344 = Splitter.on('*').limit(2);
    private static final Splitter f_9131497 = Splitter.on(':').limit(3);

    public C_3668844(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "LevelFlatGeneratorInfoFix",
            this.m_6724949().m_2073957(C_3580359.f_5912040),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), this::m_0057160)
        );
    }

    private C_8215692<?> m_0057160(C_8215692<?> c_8215692) {
        if (c_8215692.m_6577351("generatorName").equalsIgnoreCase("flat")) {
            c_8215692.m_3332863(
                "generatorOptions", c_8215692x -> Utils.m_3498235(c_8215692x.m_4405949().map(this::m_8528739).map(c_8215692x::m_7591689), c_8215692x)
            );
        }

        return c_8215692;
    }

    @VisibleForTesting
    String m_8528739(String string) {
        if (string.isEmpty()) {
            return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
        }

        Iterator<String> iterator = f_5335317.split(string).iterator();
        String string2 = iterator.next();
        int i;
        String string3;
        if (iterator.hasNext()) {
            i = NumberUtils.toInt(string2, 0);
            string3 = iterator.next();
        } else {
            i = 0;
            string3 = string2;
        }

        if (i >= 0 && i <= 3) {
            StringBuilder stringBuilder = new StringBuilder();
            Splitter splitter = i < 3 ? f_6762388 : f_8532344;
            stringBuilder.append(StreamSupport.stream(f_0311645.split(string3).spliterator(), false).map(stringx -> {
                List<String> list = splitter.splitToList(stringx);
                int jx;
                String string2x;
                if (list.size() == 2) {
                    jx = NumberUtils.toInt(list.get(0));
                    string2x = list.get(1);
                } else {
                    jx = 1;
                    string2x = list.get(0);
                }

                List<String> list2 = f_9131497.splitToList(string2x);
                int l = list2.get(0).equals("minecraft") ? 1 : 0;
                String string4x = list2.get(l);
                int m = i == 3 ? C_0029341.m_6113505("minecraft:" + string4x) : NumberUtils.toInt(string4x, 0);
                int n = l + 1;
                int o = list2.size() > n ? NumberUtils.toInt(list2.get(n), 0) : 0;
                return (jx == 1 ? "" : jx + "*") + C_2770879.m_4384087(m << 4 | o).m_6577351("Name");
            }).collect(Collectors.joining(",")));

            while (iterator.hasNext()) {
                stringBuilder.append(';').append(iterator.next());
            }

            return stringBuilder.toString();
        } else {
            return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
        }
    }
}

