package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.datafixer.TypeReferences;
import org.apache.commons.lang3.math.NumberUtils;

public class C_95290265 extends DataFix {
    private static final Splitter f_99742387 = Splitter.on(';').limit(5);
    private static final Splitter f_25217000 = Splitter.on(',');
    private static final Splitter f_21061757 = Splitter.on('x').limit(2);
    private static final Splitter f_26043560 = Splitter.on('*').limit(2);
    private static final Splitter f_00608851 = Splitter.on(':').limit(3);

    public C_95290265(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(
            "LevelFlatGeneratorInfoFix", this.getInputSchema().getType(TypeReferences.LEVEL), typed -> typed.update(DSL.remainderFinder(), this::m_02025380)
        );
    }

    private Dynamic<?> m_02025380(Dynamic<?> dynamic) {
        return dynamic.get("generatorName").asString("").equalsIgnoreCase("flat")
            ? dynamic.update(
                "generatorOptions", dynamicx -> DataFixUtils.orElse(dynamicx.asString().map(this::m_50426624).map(dynamicx::createString), dynamicx)
            )
            : dynamic;
    }

    @VisibleForTesting
    String m_50426624(String string) {
        if (string.isEmpty()) {
            return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
        }

        Iterator<String> iterator = f_99742387.split(string).iterator();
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
            Splitter splitter = i < 3 ? f_21061757 : f_26043560;
            stringBuilder.append(StreamSupport.stream(f_25217000.split(string3).spliterator(), false).map(stringx -> {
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

                List<String> list2 = f_00608851.splitToList(string2x);
                int l = list2.get(0).equals("minecraft") ? 1 : 0;
                String string4x = list2.get(l);
                int m = i == 3 ? C_29689164.m_91167426("minecraft:" + string4x) : NumberUtils.toInt(string4x, 0);
                int n = l + 1;
                int o = list2.size() > n ? NumberUtils.toInt(list2.get(n), 0) : 0;
                return (jx == 1 ? "" : jx + "*") + C_80754635.m_46884624(m << 4 | o).get("Name").asString("");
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

