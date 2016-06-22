package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class EntityHealthFix implements DataFix {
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

    @Override
    public int getVersion() {
        return 109;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (ENTITIES.contains(nbtCompound.getString("id"))) {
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
        }

        return nbtCompound;
    }
}

