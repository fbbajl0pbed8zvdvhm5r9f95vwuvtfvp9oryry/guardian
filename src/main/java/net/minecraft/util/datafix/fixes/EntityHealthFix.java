package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;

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

    public EntityHealthFix(int i, boolean bl) {
        super(i, bl);
    }

    public NbtCompound m_8777378(NbtCompound nbtCompound) {
        float f;
        if (nbtCompound.contains("HealF", 99)) {
            f = nbtCompound.getFloat("HealF");
            nbtCompound.remove("HealF");
        } else {
            if (!nbtCompound.contains("Health", 99)) {
                return nbtCompound;
            }

            f = nbtCompound.getFloat("Health");
        }

        nbtCompound.putFloat("Health", f);
        return nbtCompound;
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837(
            "EntityHealthFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_5404462(c_4742812, C_3580359.m_3300846(), this::m_8777378, false)
        );
    }
}

