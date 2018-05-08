package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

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

    public EntityHealthFix(int i, boolean bl) {
        super(i, bl);
    }

    public NbtCompound m_82094121(NbtCompound nbtCompound) {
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
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737(
            "EntityHealthFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_91467847(c_82644596, C_17592268.m_30097819(), this::m_82094121, false)
        );
    }
}

