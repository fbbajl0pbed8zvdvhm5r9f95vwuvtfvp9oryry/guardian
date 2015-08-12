package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemSpawnFix implements Schema {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String[] f_60127186 = new String[256];

    private static String m_67887464(int i) {
        return i >= 0 && i < f_60127186.length ? f_60127186[i] : null;
    }

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
        if (nbtCompound2.contains("EntityTag", 10)) {
            NbtCompound nbtCompound3 = nbtCompound2.getCompound("EntityTag");
            String string = nbtCompound.getString("id");
            String string2;
            if ("minecraft:armor_stand".equals(string)) {
                string2 = "ArmorStand";
            } else {
                if (!"minecraft:spawn_egg".equals(string)) {
                    return nbtCompound;
                }

                string2 = m_67887464(nbtCompound.getShort("Damage"));
            }

            boolean bl;
            if (string2 == null) {
                LOGGER.warn("Unable to resolve Entity for ItemInstance: {}", new Object[]{string});
                bl = false;
            } else {
                bl = !nbtCompound3.contains("id", 8);
                nbtCompound3.putString("id", string2);
            }

            dataFixer.run(References.ENTITY, nbtCompound3, i);
            if (bl) {
                nbtCompound3.remove("id");
            }
        }

        return nbtCompound;
    }

    static {
        String[] strings = f_60127186;
        strings[1] = "Item";
        strings[2] = "XPOrb";
        strings[7] = "ThrownEgg";
        strings[8] = "LeashKnot";
        strings[9] = "Painting";
        strings[10] = "Arrow";
        strings[11] = "Snowball";
        strings[12] = "Fireball";
        strings[13] = "SmallFireball";
        strings[14] = "ThrownEnderpearl";
        strings[15] = "EyeOfEnderSignal";
        strings[16] = "ThrownPotion";
        strings[17] = "ThrownExpBottle";
        strings[18] = "ItemFrame";
        strings[19] = "WitherSkull";
        strings[20] = "PrimedTnt";
        strings[21] = "FallingSand";
        strings[22] = "FireworksRocketEntity";
        strings[23] = "TippedArrow";
        strings[24] = "SpectralArrow";
        strings[25] = "ShulkerBullet";
        strings[26] = "DragonFireball";
        strings[30] = "ArmorStand";
        strings[41] = "Boat";
        strings[42] = "MinecartRideable";
        strings[43] = "MinecartChest";
        strings[44] = "MinecartFurnace";
        strings[45] = "MinecartTNT";
        strings[46] = "MinecartHopper";
        strings[47] = "MinecartSpawner";
        strings[40] = "MinecartCommandBlock";
        strings[48] = "Mob";
        strings[49] = "Monster";
        strings[50] = "Creeper";
        strings[51] = "Skeleton";
        strings[52] = "Spider";
        strings[53] = "Giant";
        strings[54] = "Zombie";
        strings[55] = "Slime";
        strings[56] = "Ghast";
        strings[57] = "PigZombie";
        strings[58] = "Enderman";
        strings[59] = "CaveSpider";
        strings[60] = "Silverfish";
        strings[61] = "Blaze";
        strings[62] = "LavaSlime";
        strings[63] = "EnderDragon";
        strings[64] = "WitherBoss";
        strings[65] = "Bat";
        strings[66] = "Witch";
        strings[67] = "Endermite";
        strings[68] = "Guardian";
        strings[69] = "Shulker";
        strings[90] = "Pig";
        strings[91] = "Sheep";
        strings[92] = "Cow";
        strings[93] = "Chicken";
        strings[94] = "Squid";
        strings[95] = "Wolf";
        strings[96] = "MushroomCow";
        strings[97] = "SnowMan";
        strings[98] = "Ozelot";
        strings[99] = "VillagerGolem";
        strings[100] = "EntityHorse";
        strings[101] = "Rabbit";
        strings[120] = "Villager";
        strings[200] = "EnderCrystal";
    }
}

