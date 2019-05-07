package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;

public class C_0613410 extends C_6128795 {
    public C_0613410(Schema schema, boolean bl) {
        super(schema, bl, "Zombie Villager XP rebuild", TypeReferences.ENTITY, "minecraft:zombie_villager");
    }

    @Override
    protected Typed<?> m_1233574(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), dynamic -> {
            Optional<Number> optional = dynamic.get("Xp").asNumber();
            if (!optional.isPresent()) {
                int i = dynamic.get("VillagerData").get("level").asNumber().orElse(1).intValue();
                return dynamic.set("Xp", dynamic.createInt(C_3030817.m_1803485(i)));
            } else {
                return dynamic;
            }
        });
    }
}

