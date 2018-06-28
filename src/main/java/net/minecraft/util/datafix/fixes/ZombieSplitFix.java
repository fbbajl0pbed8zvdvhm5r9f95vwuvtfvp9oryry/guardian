package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.unmapped.C_57468525;

public class ZombieSplitFix extends C_57468525 {
    public ZombieSplitFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityZombieSplitFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic) {
        if (Objects.equals("Zombie", string)) {
            String string2 = "Zombie";
            int i = dynamic.getInt("ZombieType");
            switch (i) {
                case 0:
                default:
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    string2 = "ZombieVillager";
                    dynamic = dynamic.set("Profession", dynamic.createInt(i - 1));
                    break;
                case 6:
                    string2 = "Husk";
            }

            dynamic = dynamic.remove("ZombieType");
            return Pair.of(string2, dynamic);
        } else {
            return Pair.of(string, dynamic);
        }
    }
}

