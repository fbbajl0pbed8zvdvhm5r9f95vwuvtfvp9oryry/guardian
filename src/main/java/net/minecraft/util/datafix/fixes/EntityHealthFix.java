package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;

public class EntityHealthFix extends C_2182729 {
    private static final Set<String> ENTITIES = Sets.newHashSet(
        "ArmorStand",
        "Bat",
        "Blaze",
        "CaveSpider",
        "Chicken",
        "Cow",
        "Creeper",
        "EnderDragon",
        "Enderman",
        "Endermite",
        "EntityHorse",
        "Ghast",
        "Giant",
        "Guardian",
        "LavaSlime",
        "MushroomCow",
        "Ozelot",
        "Pig",
        "PigZombie",
        "Rabbit",
        "Sheep",
        "Shulker",
        "Silverfish",
        "Skeleton",
        "Slime",
        "SnowMan",
        "Spider",
        "Squid",
        "Villager",
        "VillagerGolem",
        "Witch",
        "WitherBoss",
        "Wolf",
        "Zombie"
    );

    public EntityHealthFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    public C_8215692<?> m_8777378(C_8215692<?> c_8215692) {
        Optional<Number> optional = c_8215692.m_4434135("HealF").flatMap(C_8215692::m_3169012);
        Optional<Number> optional2 = c_8215692.m_4434135("Health").flatMap(C_8215692::m_3169012);
        float f;
        if (optional.isPresent()) {
            f = optional.get().floatValue();
            c_8215692 = c_8215692.m_4282120("HealF");
        } else {
            if (!optional2.isPresent()) {
                return c_8215692;
            }

            f = optional2.get().floatValue();
        }

        return c_8215692.m_8354728("Health", c_8215692.m_5076417(f));
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "EntityHealthFix", this.m_6724949().m_2073957(C_3580359.f_1648932), c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), this::m_8777378)
        );
    }
}

