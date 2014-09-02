package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2638;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityType {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map NAME_CLASS_MAP = Maps.newHashMap();
    private static final Map CLASS_NAME_MAP = Maps.newHashMap();
    private static final Map ID_CLASS_MAP = Maps.newHashMap();
    private static final Map CLASS_ID_MAP = Maps.newHashMap();
    private static final Map NAME_ID_MAP = Maps.newHashMap();
    public static final Map SPAWN_EGGS = Maps.newLinkedHashMap();

    private static void registerEntity(Class var0, String var1, int var2) {
        if (NAME_CLASS_MAP.containsKey(var1)) {
            throw new IllegalArgumentException("ID is already registered: " + var1);
        }

        if (ID_CLASS_MAP.containsKey(var2)) {
            throw new IllegalArgumentException("ID is already registered: " + var2);
        }

        if (var2 == 0) {
            throw new IllegalArgumentException("Cannot register to reserved id: " + var2);
        }

        if (var0 == null) {
            throw new IllegalArgumentException("Cannot register null clazz for id: " + var2);
        }

        NAME_CLASS_MAP.put(var1, var0);
        CLASS_NAME_MAP.put(var0, var1);
        ID_CLASS_MAP.put(var2, var0);
        CLASS_ID_MAP.put(var0, var2);
        NAME_ID_MAP.put(var1, var2);
    }

    private static void registerEntity(Class var0, String var1, int var2, int var3, int var4) {
        registerEntity(var0, var1, var2);
        SPAWN_EGGS.put(var2, new class_868(var2, var3, var4));
    }

    public static Entity createInstanceFromName(String var0, World var1) {
        Entity var2 = null;

        try {
            Class var3 = (Class)NAME_CLASS_MAP.get(var0);
            if (var3 != null) {
                var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return var2;
    }

    public static Entity createInstanceFromNbt(NbtCompound var0, World var1) {
        Entity var2 = null;
        if ("Minecart".equals(var0.getString("id"))) {
            var0.putString("id", class_2638.method_11173(var0.getInt("Type")).method_11174());
            var0.remove("Type");
        }

        try {
            Class var3 = (Class)NAME_CLASS_MAP.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.fromNbt(var0);
        } else {
            LOGGER.warn("Skipping Entity with id " + var0.getString("id"));
        }

        return var2;
    }

    public static Entity createInstanceFromRawId(int var0, World var1) {
        Entity var2 = null;

        try {
            Class var3 = getEntityById(var0);
            if (var3 != null) {
                var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        if (var2 == null) {
            LOGGER.warn("Skipping Entity with id " + var0);
        }

        return var2;
    }

    public static int getIdByEntity(Entity var0) {
        Integer var1 = (Integer)CLASS_ID_MAP.get(var0.getClass());
        return var1 == null ? 0 : var1;
    }

    public static Class getEntityById(int var0) {
        return (Class)ID_CLASS_MAP.get(var0);
    }

    public static String getEntityName(Entity var0) {
        return (String)CLASS_NAME_MAP.get(var0.getClass());
    }

    @Environment(EnvType.CLIENT)
    public static int getIdByName(String var0) {
        Integer var1 = (Integer)NAME_ID_MAP.get(var0);
        return var1 == null ? 90 : var1;
    }

    public static String getEntityName(int var0) {
        return (String)CLASS_NAME_MAP.get(getEntityById(var0));
    }

    public static void load() {
    }

    public static List getEntityNames() {
        Set var0 = NAME_CLASS_MAP.keySet();
        ArrayList var1 = Lists.newArrayList();

        for (String var3 : var0) {
            Class var4 = (Class)NAME_CLASS_MAP.get(var3);
            if ((var4.getModifiers() & 1024) != 1024) {
                var1.add(var3);
            }
        }

        var1.add("LightningBolt");
        return var1;
    }

    public static boolean equals(Entity var0, String var1) {
        String var2 = getEntityName(var0);
        if (var2 == null && var0 instanceof PlayerEntity) {
            var2 = "Player";
        } else if (var2 == null && var0 instanceof LightningBoltEntity) {
            var2 = "LightningBolt";
        }

        return var1.equals(var2);
    }

    public static boolean isEntityRegistered(String var0) {
        return "Player".equals(var0) || getEntityNames().contains(var0);
    }

    static {
        registerEntity(ItemEntity.class, "Item", 1);
        registerEntity(ExperienceOrbEntity.class, "XPOrb", 2);
        registerEntity(LeashKnotEntity.class, "LeashKnot", 8);
        registerEntity(PaintingEntity.class, "Painting", 9);
        registerEntity(AbstractArrowEntity.class, "Arrow", 10);
        registerEntity(SnowballEntity.class, "Snowball", 11);
        registerEntity(FireballEntity.class, "Fireball", 12);
        registerEntity(SmallFireballEntity.class, "SmallFireball", 13);
        registerEntity(EnderPearlEntity.class, "ThrownEnderpearl", 14);
        registerEntity(EyeOfEnderEntity.class, "EyeOfEnderSignal", 15);
        registerEntity(PotionEntity.class, "ThrownPotion", 16);
        registerEntity(ExperienceBottleEntity.class, "ThrownExpBottle", 17);
        registerEntity(ItemFrameEntity.class, "ItemFrame", 18);
        registerEntity(WitherSkullEntity.class, "WitherSkull", 19);
        registerEntity(TntEntity.class, "PrimedTnt", 20);
        registerEntity(FallingBlockEntity.class, "FallingSand", 21);
        registerEntity(FireworkRocketEntity.class, "FireworksRocketEntity", 22);
        registerEntity(ArmorStandEntity.class, "ArmorStand", 30);
        registerEntity(BoatEntity.class, "Boat", 41);
        registerEntity(MinecartEntity.class, class_2638.RIDEABLE.method_11174(), 42);
        registerEntity(ChestMinecartEntity.class, class_2638.CHEST.method_11174(), 43);
        registerEntity(FurnaceMinecartEntity.class, class_2638.FURNACE.method_11174(), 44);
        registerEntity(TntMinecartEntity.class, class_2638.TNT.method_11174(), 45);
        registerEntity(HopperMinecartEntity.class, class_2638.HOPPER.method_11174(), 46);
        registerEntity(SpawnerMinecartEntity.class, class_2638.SPAWNER.method_11174(), 47);
        registerEntity(CommandBlockMinecartEntity.class, class_2638.COMMAND_BLOCK.method_11174(), 40);
        registerEntity(MobEntity.class, "Mob", 48);
        registerEntity(HostileEntity.class, "Monster", 49);
        registerEntity(CreeperEntity.class, "Creeper", 50, 894731, 0);
        registerEntity(SkeletonEntity.class, "Skeleton", 51, 12698049, 4802889);
        registerEntity(SpiderEntity.class, "Spider", 52, 3419431, 11013646);
        registerEntity(GiantEntity.class, "Giant", 53);
        registerEntity(ZombieEntity.class, "Zombie", 54, 44975, 7969893);
        registerEntity(SlimeEntity.class, "Slime", 55, 5349438, 8306542);
        registerEntity(GhastEntity.class, "Ghast", 56, 16382457, 12369084);
        registerEntity(ZombiePigmanEntity.class, "PigZombie", 57, 15373203, 5009705);
        registerEntity(EndermanEntity.class, "Enderman", 58, 1447446, 0);
        registerEntity(CaveSpiderEntity.class, "CaveSpider", 59, 803406, 11013646);
        registerEntity(SilverfishEntity.class, "Silverfish", 60, 7237230, 3158064);
        registerEntity(BlazeEntity.class, "Blaze", 61, 16167425, 16775294);
        registerEntity(MagmaCubeEntity.class, "LavaSlime", 62, 3407872, 16579584);
        registerEntity(EnderDragonEntity.class, "EnderDragon", 63);
        registerEntity(WitherEntity.class, "WitherBoss", 64);
        registerEntity(BatEntity.class, "Bat", 65, 4996656, 986895);
        registerEntity(WitchEntity.class, "Witch", 66, 3407872, 5349438);
        registerEntity(EndermiteEntity.class, "Endermite", 67, 1447446, 7237230);
        registerEntity(GuardianEntity.class, "Guardian", 68, 5931634, 15826224);
        registerEntity(PigEntity.class, "Pig", 90, 15771042, 14377823);
        registerEntity(SheepEntity.class, "Sheep", 91, 15198183, 16758197);
        registerEntity(CowEntity.class, "Cow", 92, 4470310, 10592673);
        registerEntity(ChickenEntity.class, "Chicken", 93, 10592673, 16711680);
        registerEntity(SquidEntity.class, "Squid", 94, 2243405, 7375001);
        registerEntity(WolfEntity.class, "Wolf", 95, 14144467, 13545366);
        registerEntity(MooshroomEntity.class, "MushroomCow", 96, 10489616, 12040119);
        registerEntity(SnowGolemEntity.class, "SnowMan", 97);
        registerEntity(OcelotEntity.class, "Ozelot", 98, 15720061, 5653556);
        registerEntity(IronGolemEntity.class, "VillagerGolem", 99);
        registerEntity(HorseBaseEntity.class, "EntityHorse", 100, 12623485, 15656192);
        registerEntity(RabbitEntity.class, "Rabbit", 101, 10051392, 7555121);
        registerEntity(VillagerEntity.class, "Villager", 120, 5651507, 12422002);
        registerEntity(EndCrystalEntity.class, "EnderCrystal", 200);
    }
}

