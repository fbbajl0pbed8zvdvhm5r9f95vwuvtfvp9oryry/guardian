package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;

public class EntityHealthFix extends C_78351241 {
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

    public EntityHealthFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    public C_22499196<?> m_82094121(C_22499196<?> c_22499196) {
        Optional<Number> optional = c_22499196.m_58132698("HealF").flatMap(C_22499196::m_12658505);
        Optional<Number> optional2 = c_22499196.m_58132698("Health").flatMap(C_22499196::m_12658505);
        float f;
        if (optional.isPresent()) {
            f = optional.get().floatValue();
            c_22499196 = c_22499196.m_02104771("HealF");
        } else {
            if (!optional2.isPresent()) {
                return c_22499196;
            }

            f = optional2.get().floatValue();
        }

        return c_22499196.m_19569765("Health", c_22499196.m_10304392(f));
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "EntityHealthFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), this::m_82094121)
        );
    }
}

