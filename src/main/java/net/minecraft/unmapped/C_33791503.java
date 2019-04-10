package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;

public class C_33791503 extends DataFix {
    public C_33791503(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<Pair<String, Dynamic<?>>> type = DSL.named(TypeReferences.f_41458580.typeName(), DSL.remainderType());
        if (!Objects.equals(type, this.getInputSchema().getType(TypeReferences.f_41458580))) {
            throw new IllegalStateException("Poi type is not what was expected.");
        } else {
            return this.fixTypeEverywhere("POI reorganization", type, dynamicOps -> pair -> pair.mapSecond(C_33791503::m_49456813));
        }
    }

    private static <T> Dynamic<T> m_49456813(Dynamic<T> dynamic) {
        Map<Dynamic<T>, Dynamic<T>> map = Maps.newHashMap();

        for (int i = 0; i < 16; i++) {
            String string = String.valueOf(i);
            Optional<Dynamic<T>> optional = dynamic.get(string).get();
            if (optional.isPresent()) {
                Dynamic<T> dynamic2 = optional.get();
                Dynamic<T> dynamic3 = dynamic.createMap(ImmutableMap.of(dynamic.createString("Records"), dynamic2));
                map.put(dynamic.createInt(i), dynamic3);
                dynamic = dynamic.remove(string);
            }
        }

        return dynamic.set("Sections", dynamic.createMap(map));
    }
}

