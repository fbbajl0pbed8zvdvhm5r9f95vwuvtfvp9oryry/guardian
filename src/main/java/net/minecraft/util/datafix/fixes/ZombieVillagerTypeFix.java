package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Random;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.unmapped.C_44893374;

public class ZombieVillagerTypeFix extends C_44893374 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(Schema schema, boolean bl) {
        super(schema, bl, "EntityZombieVillagerTypeFix", TypeReferences.ENTITY, "Zombie");
    }

    public Dynamic<?> m_94317550(Dynamic<?> dynamic) {
        if (dynamic.get("IsVillager").asBoolean(false)) {
            if (!dynamic.get("ZombieType").get().isPresent()) {
                int i = this.convertProfessionToType(dynamic.get("VillagerProfession").asInt(-1));
                if (i == -1) {
                    i = this.convertProfessionToType(RANDOM.nextInt(6));
                }

                dynamic = dynamic.set("ZombieType", dynamic.createInt(i));
            }

            dynamic = dynamic.remove("IsVillager");
        }

        return dynamic;
    }

    private int convertProfessionToType(int i) {
        return i >= 0 && i < 6 ? i : -1;
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_94317550);
    }
}

