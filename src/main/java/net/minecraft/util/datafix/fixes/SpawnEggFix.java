package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.Utils;

public class SpawnEggFix extends C_78351241 {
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

    public SpawnEggFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_16776919 c_16776919 = this.m_72622138();
        C_50967849<?> c_50967849 = c_16776919.m_12844247(C_17592268.f_31537164);
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_82644596<String> c_826445962 = C_17592268.m_30143339("id", C_17592268.m_63249335());
        C_82644596<?> c_826445963 = c_50967849.m_75424284("tag");
        C_82644596<?> c_826445964 = c_826445963.m_45374451().m_75424284("EntityTag");
        C_82644596<?> c_826445965 = C_17592268.m_80820022(c_16776919.m_87356508(C_17592268.f_06849254));
        return this.m_72574737(
            "ItemSpawnEggFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:spawn_egg")) {
                    NbtCompound nbtCompound = c_32811432.m_13619890(C_17592268.m_72489512());
                    short s = nbtCompound.getShort("Damage");
                    Optional<? extends C_32811432<?>> optional2 = c_32811432.m_17268687(c_826445963);
                    Optional<? extends C_32811432<?>> optional3 = optional2.flatMap(c_32811432x -> c_32811432x.m_17268687(c_826445964));
                    Optional<? extends C_32811432<?>> optional4 = optional3.flatMap(c_32811432x -> c_32811432x.m_17268687(c_826445965));
                    Optional<String> optional5 = optional4.flatMap(c_32811432x -> c_32811432x.m_76937684(c_826445962));
                    C_32811432<?> c_328114322 = c_32811432;
                    String string = ENTITIES[s & 0xFF];
                    if (string != null && (!optional5.isPresent() || !Objects.equals(optional5.get(), string))) {
                        C_32811432<?> c_328114323 = c_32811432.m_30808008(c_826445963);
                        C_32811432<?> c_328114324 = c_328114323.m_30808008(c_826445964);
                        C_32811432<?> c_328114325 = c_328114324.m_30808008(c_826445965);
                        NbtCompound nbtCompound2 = (NbtCompound)c_328114325.m_48961936(new NbtEnd());
                        nbtCompound2.putString("id", string);
                        C_32811432<?> c_328114326 = this.m_25473915()
                            .m_87356508(C_17592268.f_06849254)
                            .m_85950793(nbtCompound2)
                            .m_43755248()
                            .orElseThrow(() -> new IllegalStateException("Could not parse new entity"));
                        c_328114322 = c_328114322.m_95699255(c_826445963, c_328114323.m_95699255(c_826445964, c_328114324.m_95699255(c_826445965, c_328114326)));
                    }

                    if (s != 0) {
                        nbtCompound.putShort("Damage", (short)0);
                        c_328114322 = c_328114322.m_57521111(C_17592268.m_72489512(), nbtCompound);
                    }

                    return c_328114322;
                } else {
                    return c_32811432;
                }
            }
        );
    }
}

