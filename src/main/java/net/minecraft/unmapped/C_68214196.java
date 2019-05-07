package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;

public class C_68214196 extends C_44893374 {
    public C_68214196(Schema schema, boolean bl) {
        super(schema, bl, "Zombie Villager XP rebuild", TypeReferences.ENTITY, "minecraft:zombie_villager");
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), dynamic -> {
            Optional<Number> optional = dynamic.get("Xp").asNumber();
            if (!optional.isPresent()) {
                int i = dynamic.get("VillagerData").get("level").asNumber().orElse(1).intValue();
                return dynamic.set("Xp", dynamic.createInt(C_41345028.m_69941537(i)));
            } else {
                return dynamic;
            }
        });
    }
}

