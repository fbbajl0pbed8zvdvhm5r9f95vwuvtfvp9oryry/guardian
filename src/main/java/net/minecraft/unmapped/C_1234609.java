package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.resource.Identifier;

public class C_1234609 extends C_6128795 {
    private static final Map<String, String> f_2580903 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("donkeykong", "donkey_kong");
        hashMap.put("burningskull", "burning_skull");
        hashMap.put("skullandroses", "skull_and_roses");
    });

    public C_1234609(Schema schema, boolean bl) {
        super(schema, bl, "EntityPaintingMotiveFix", TypeReferences.ENTITY, "minecraft:painting");
    }

    public Dynamic<?> m_9764192(Dynamic<?> dynamic) {
        Optional<String> optional = dynamic.get("Motive").flatMap(Dynamic::getStringValue);
        if (optional.isPresent()) {
            String string = optional.get().toLowerCase(Locale.ROOT);
            return dynamic.set("Motive", dynamic.createString(new Identifier(f_2580903.getOrDefault(string, string)).toString()));
        } else {
            return dynamic;
        }
    }

    @Override
    protected Typed<?> m_1233574(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_9764192);
    }
}

