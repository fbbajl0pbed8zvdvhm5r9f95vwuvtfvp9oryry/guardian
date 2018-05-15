package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_57879492;
import net.minecraft.unmapped.C_78351241;

public class EntityIdFix extends C_78351241 {
    private static final Map<String, String> IDS = Maps.newHashMap();

    public EntityIdFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_57879492.C_86853855<String> c_86853855 = (C_57879492.C_86853855<String>)this.m_72622138().m_86566201(C_17592268.f_06849254);
        C_57879492.C_86853855<String> c_868538552 = (C_57879492.C_86853855<String>)this.m_25473915().m_86566201(C_17592268.f_06849254);
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_31537164);
        return C_43273078.m_66561194(
            this.m_88144890("item stack entity name hook converter", c_50967849, c_509678492),
            this.m_18511858("EntityIdFix", c_86853855, c_868538552, c_16692459 -> c_16692459.m_27341386(string -> IDS.getOrDefault(string, string)))
        );
    }

    static {
        IDS.put("AreaEffectCloud", "minecraft:area_effect_cloud");
        IDS.put("ArmorStand", "minecraft:armor_stand");
        IDS.put("Arrow", "minecraft:arrow");
        IDS.put("Bat", "minecraft:bat");
        IDS.put("Blaze", "minecraft:blaze");
        IDS.put("Boat", "minecraft:boat");
        IDS.put("CaveSpider", "minecraft:cave_spider");
        IDS.put("Chicken", "minecraft:chicken");
        IDS.put("Cow", "minecraft:cow");
        IDS.put("Creeper", "minecraft:creeper");
        IDS.put("Donkey", "minecraft:donkey");
        IDS.put("DragonFireball", "minecraft:dragon_fireball");
        IDS.put("ElderGuardian", "minecraft:elder_guardian");
        IDS.put("EnderCrystal", "minecraft:ender_crystal");
        IDS.put("EnderDragon", "minecraft:ender_dragon");
        IDS.put("Enderman", "minecraft:enderman");
        IDS.put("Endermite", "minecraft:endermite");
        IDS.put("EyeOfEnderSignal", "minecraft:eye_of_ender_signal");
        IDS.put("FallingSand", "minecraft:falling_block");
        IDS.put("Fireball", "minecraft:fireball");
        IDS.put("FireworksRocketEntity", "minecraft:fireworks_rocket");
        IDS.put("Ghast", "minecraft:ghast");
        IDS.put("Giant", "minecraft:giant");
        IDS.put("Guardian", "minecraft:guardian");
        IDS.put("Horse", "minecraft:horse");
        IDS.put("Husk", "minecraft:husk");
        IDS.put("Item", "minecraft:item");
        IDS.put("ItemFrame", "minecraft:item_frame");
        IDS.put("LavaSlime", "minecraft:magma_cube");
        IDS.put("LeashKnot", "minecraft:leash_knot");
        IDS.put("MinecartChest", "minecraft:chest_minecart");
        IDS.put("MinecartCommandBlock", "minecraft:commandblock_minecart");
        IDS.put("MinecartFurnace", "minecraft:furnace_minecart");
        IDS.put("MinecartHopper", "minecraft:hopper_minecart");
        IDS.put("MinecartRideable", "minecraft:minecart");
        IDS.put("MinecartSpawner", "minecraft:spawner_minecart");
        IDS.put("MinecartTNT", "minecraft:tnt_minecart");
        IDS.put("Mule", "minecraft:mule");
        IDS.put("MushroomCow", "minecraft:mooshroom");
        IDS.put("Ozelot", "minecraft:ocelot");
        IDS.put("Painting", "minecraft:painting");
        IDS.put("Pig", "minecraft:pig");
        IDS.put("PigZombie", "minecraft:zombie_pigman");
        IDS.put("PolarBear", "minecraft:polar_bear");
        IDS.put("PrimedTnt", "minecraft:tnt");
        IDS.put("Rabbit", "minecraft:rabbit");
        IDS.put("Sheep", "minecraft:sheep");
        IDS.put("Shulker", "minecraft:shulker");
        IDS.put("ShulkerBullet", "minecraft:shulker_bullet");
        IDS.put("Silverfish", "minecraft:silverfish");
        IDS.put("Skeleton", "minecraft:skeleton");
        IDS.put("SkeletonHorse", "minecraft:skeleton_horse");
        IDS.put("Slime", "minecraft:slime");
        IDS.put("SmallFireball", "minecraft:small_fireball");
        IDS.put("SnowMan", "minecraft:snowman");
        IDS.put("Snowball", "minecraft:snowball");
        IDS.put("SpectralArrow", "minecraft:spectral_arrow");
        IDS.put("Spider", "minecraft:spider");
        IDS.put("Squid", "minecraft:squid");
        IDS.put("Stray", "minecraft:stray");
        IDS.put("ThrownEgg", "minecraft:egg");
        IDS.put("ThrownEnderpearl", "minecraft:ender_pearl");
        IDS.put("ThrownExpBottle", "minecraft:xp_bottle");
        IDS.put("ThrownPotion", "minecraft:potion");
        IDS.put("Villager", "minecraft:villager");
        IDS.put("VillagerGolem", "minecraft:villager_golem");
        IDS.put("Witch", "minecraft:witch");
        IDS.put("WitherBoss", "minecraft:wither");
        IDS.put("WitherSkeleton", "minecraft:wither_skeleton");
        IDS.put("WitherSkull", "minecraft:wither_skull");
        IDS.put("Wolf", "minecraft:wolf");
        IDS.put("XPOrb", "minecraft:xp_orb");
        IDS.put("Zombie", "minecraft:zombie");
        IDS.put("ZombieHorse", "minecraft:zombie_horse");
        IDS.put("ZombieVillager", "minecraft:zombie_villager");
    }
}

