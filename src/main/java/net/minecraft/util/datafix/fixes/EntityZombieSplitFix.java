package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class EntityZombieSplitFix extends SimpleEntityRenameFix {
    public EntityZombieSplitFix(Schema outputSchema, boolean changesType) {
        super("EntityZombieSplitFix", outputSchema, changesType);
    }

    @Override
    protected Pair<String, Dynamic<?>> getNewNameAndTag(String name, Dynamic<?> tag) {
        if (Objects.equals("Zombie", name)) {
            String string = "Zombie";
            int i = tag.get("ZombieType").asInt(0);
            switch (i) {
                case 0:
                default:
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    string = "ZombieVillager";
                    tag = tag.set("Profession", tag.createInt(i - 1));
                    break;
                case 6:
                    string = "Husk";
            }

            tag = tag.remove("ZombieType");
            return Pair.of(string, tag);
        } else {
            return Pair.of(name, tag);
        }
    }
}

