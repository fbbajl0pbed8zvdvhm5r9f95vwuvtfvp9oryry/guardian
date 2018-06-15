package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.Utils;

public class SpawnEggFix extends C_2182729 {
    private static final String[] ENTITIES = Utils.make(new String[256], strings -> {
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
    });

    public SpawnEggFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_2367458 c_2367458 = this.m_6724949();
        C_9475358<?> c_9475358 = c_2367458.m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<String> c_47428122 = C_3580359.m_8534045("id", C_3580359.m_5109893());
        C_4742812<?> c_47428123 = c_9475358.m_7558365("tag");
        C_4742812<?> c_47428124 = c_47428123.m_3528141().m_7558365("EntityTag");
        C_4742812<?> c_47428125 = C_3580359.m_5371591(c_2367458.m_5643107(C_3580359.f_1648932));
        return this.m_2540837(
            "ItemSpawnEggFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:spawn_egg")) {
                    NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
                    short s = nbtCompound.getShort("Damage");
                    Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428123);
                    Optional<? extends C_2062529<?>> optional3 = optional2.flatMap(c_2062529x -> c_2062529x.m_9067389(c_47428124));
                    Optional<? extends C_2062529<?>> optional4 = optional3.flatMap(c_2062529x -> c_2062529x.m_9067389(c_47428125));
                    Optional<String> optional5 = optional4.flatMap(c_2062529x -> c_2062529x.m_3064709(c_47428122));
                    C_2062529<?> c_20625292 = c_2062529;
                    String string = ENTITIES[s & 0xFF];
                    if (string != null && (!optional5.isPresent() || !Objects.equals(optional5.get(), string))) {
                        C_2062529<?> c_20625293 = c_2062529.m_2355268(c_47428123);
                        C_2062529<?> c_20625294 = c_20625293.m_2355268(c_47428124);
                        C_2062529<?> c_20625295 = c_20625294.m_2355268(c_47428125);
                        NbtCompound nbtCompound2 = (NbtCompound)c_20625295.m_0909115(new NbtEnd());
                        nbtCompound2.putString("id", string);
                        C_2062529<?> c_20625296 = this.m_5723448()
                            .m_5643107(C_3580359.f_1648932)
                            .m_9921340(nbtCompound2)
                            .m_2074969()
                            .orElseThrow(() -> new IllegalStateException("Could not parse new entity"));
                        c_20625292 = c_20625292.m_2792316(c_47428123, c_20625293.m_2792316(c_47428124, c_20625294.m_2792316(c_47428125, c_20625296)));
                    }

                    if (s != 0) {
                        nbtCompound.putShort("Damage", (short)0);
                        c_20625292 = c_20625292.m_1112527(C_3580359.m_4619061(), nbtCompound);
                    }

                    return c_20625292;
                } else {
                    return c_2062529;
                }
            }
        );
    }
}

