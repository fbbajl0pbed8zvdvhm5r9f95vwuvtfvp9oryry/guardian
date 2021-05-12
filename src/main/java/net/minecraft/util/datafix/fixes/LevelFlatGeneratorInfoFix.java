package net.minecraft.util.datafix.fixes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.apache.commons.lang3.math.NumberUtils;

public class LevelFlatGeneratorInfoFix extends DataFix {
    private static final String GENERATOR_OPTIONS = "generatorOptions";
    @VisibleForTesting
    static final String DEFAULT = "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
    private static final Splitter SPLITTER = Splitter.on(';').limit(5);
    private static final Splitter LAYER_SPLITTER = Splitter.on(',');
    private static final Splitter OLD_AMOUNT_SPLITTER = Splitter.on('x').limit(2);
    private static final Splitter AMOUNT_SPLITTER = Splitter.on('*').limit(2);
    private static final Splitter BLOCK_SPLITTER = Splitter.on(':').limit(3);

    public LevelFlatGeneratorInfoFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("LevelFlatGeneratorInfoFix", this.getInputSchema().getType(References.LEVEL), (typed) -> {
            return typed.update(DSL.remainderFinder(), this::fix);
        });
    }

    private Dynamic<?> fix(Dynamic<?> dynamic) {
        return dynamic.get("generatorName").asString("").equalsIgnoreCase("flat") ? dynamic.update("generatorOptions", (dynamicx) -> {
            DataResult var10000 = dynamicx.asString().map(this::fixString);
            Objects.requireNonNull(dynamicx);
            return (Dynamic)DataFixUtils.orElse(var10000.map(dynamicx::createString).result(), dynamicx);
        }) : dynamic;
    }

    @VisibleForTesting
    String fixString(String string) {
        if (string.isEmpty()) {
            return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
        } else {
            Iterator<String> iterator = SPLITTER.split(string).iterator();
            String string2 = (String)iterator.next();
            int j;
            String string4;
            if (iterator.hasNext()) {
                j = NumberUtils.toInt(string2, 0);
                string4 = (String)iterator.next();
            } else {
                j = 0;
                string4 = string2;
            }

            if (j >= 0 && j <= 3) {
                StringBuilder stringBuilder = new StringBuilder();
                Splitter splitter = j < 3 ? OLD_AMOUNT_SPLITTER : AMOUNT_SPLITTER;
                stringBuilder.append((String)StreamSupport.stream(LAYER_SPLITTER.split(string4).spliterator(), false).map((stringx) -> {
                    List<String> list = splitter.splitToList(stringx);
                    int k;
                    String string3;
                    if (list.size() == 2) {
                        k = NumberUtils.toInt((String)list.get(0));
                        string3 = (String)list.get(1);
                    } else {
                        k = 1;
                        string3 = (String)list.get(0);
                    }

                    List<String> list2 = BLOCK_SPLITTER.splitToList(string3);
                    int l = ((String)list2.get(0)).equals("minecraft") ? 1 : 0;
                    String string4 = (String)list2.get(l);
                    int m = j == 3 ? EntityBlockStateFix.getBlockId("minecraft:" + string4) : NumberUtils.toInt(string4, 0);
                    int n = l + 1;
                    int o = list2.size() > n ? NumberUtils.toInt((String)list2.get(n), 0) : 0;
                    String var10000 = k == 1 ? "" : "" + k + "*";
                    return var10000 + BlockStateData.getTag(m << 4 | o).get("Name").asString("");
                }).collect(Collectors.joining(",")));

                while(iterator.hasNext()) {
                    stringBuilder.append(';').append((String)iterator.next());
                }

                return stringBuilder.toString();
            } else {
                return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
            }
        }
    }
}

