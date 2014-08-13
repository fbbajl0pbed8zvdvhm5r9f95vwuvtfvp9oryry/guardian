package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Entities {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map KEY_TO_TYPE = Maps.newHashMap();
    private static final Map TYPE_TO_KEY = Maps.newHashMap();
    private static final Map ID_TO_TYPE = Maps.newHashMap();
    private static final Map TYPE_TO_ID = Maps.newHashMap();
    private static final Map KEY_TO_ID = Maps.newHashMap();
    public static final Map SPAWN_EGG_DATA = Maps.newLinkedHashMap();

    private static void register(Class var0, String var1, int var2) {
        if (KEY_TO_TYPE.containsKey(var1)) {
            throw new IllegalArgumentException("ID is already registered: " + var1);
        }

        if (ID_TO_TYPE.containsKey(var2)) {
            throw new IllegalArgumentException("ID is already registered: " + var2);
        }

        if (var2 == 0) {
            throw new IllegalArgumentException("Cannot register to reserved id: " + var2);
        }

        if (var0 == null) {
            throw new IllegalArgumentException("Cannot register null clazz for id: " + var2);
        }

        KEY_TO_TYPE.put(var1, var0);
        TYPE_TO_KEY.put(var0, var1);
        ID_TO_TYPE.put(var2, var0);
        TYPE_TO_ID.put(var0, var2);
        KEY_TO_ID.put(var1, var2);
    }

    private static void registerWithSpawnEgg(Class var0, String var1, int var2, int var3, int var4) {
        register(var0, var1, var2);
        SPAWN_EGG_DATA.put(var2, new Entities__SpawnEggData(var2, var3, var4));
    }

    public static Entity createSilently(String var0, World var1) {
        Entity var2 = null;

        try {
            Class var3 = (Class)KEY_TO_TYPE.get(var0);
            if (var3 != null) {
                var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return var2;
    }

    public static Entity create(NbtCompound var0, World var1) {
        Entity var2 = null;
        if ("Minecart".equals(var0.getString("id"))) {
            var0.putString("id", MinecartEntity__Type.byIndex(var0.getInt("Type")).getName());
            var0.remove("Type");
        }

        try {
            Class var3 = (Class)KEY_TO_TYPE.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.readNbt(var0);
        } else {
            LOGGER.warn("Skipping Entity with id " + var0.getString("id"));
        }

        return var2;
    }

    public static Entity create(int var0, World var1) {
        Entity var2 = null;

        try {
            Class var3 = getType(var0);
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

    public static int getId(Entity var0) {
        Integer var1 = (Integer)TYPE_TO_ID.get(var0.getClass());
        return var1 == null ? 0 : var1;
    }

    public static Class getType(int var0) {
        return (Class)ID_TO_TYPE.get(var0);
    }

    public static String getKey(Entity var0) {
        return (String)TYPE_TO_KEY.get(var0.getClass());
    }

    @Environment(EnvType.CLIENT)
    public static int getId(String var0) {
        Integer var1 = (Integer)KEY_TO_ID.get(var0);
        return var1 == null ? 90 : var1;
    }

    public static String getKey(int var0) {
        return (String)TYPE_TO_KEY.get(getType(var0));
    }

    public static void init() {
    }

    public static List getKeys() {
        Set var0 = KEY_TO_TYPE.keySet();
        ArrayList var1 = Lists.newArrayList();

        for (String var3 : var0) {
            Class var4 = (Class)KEY_TO_TYPE.get(var3);
            if ((var4.getModifiers() & 1024) != 1024) {
                var1.add(var3);
            }
        }

        var1.add("LightningBolt");
        return var1;
    }

    public static boolean is(Entity var0, String var1) {
        String var2 = getKey(var0);
        if (var2 == null && var0 instanceof PlayerEntity) {
            var2 = "Player";
        } else if (var2 == null && var0 instanceof LightningBoltEntity) {
            var2 = "LightningBolt";
        }

        return var1.equals(var2);
    }

    public static boolean isKey(String var0) {
        return "Player".equals(var0) || getKeys().contains(var0);
    }

    static {
        register(ItemEntity.class, "Item", 1);
        register(ExperienceOrbEntity.class, "XPOrb", 2);
        register(LeadKnotEntity.class, "LeashKnot", 8);
        register(PaintingEntity.class, "Painting", 9);
        register(ArrowEntity.class, "Arrow", 10);
        register(SnowballEntity.class, "Snowball", 11);
        register(FireballEntity.class, "Fireball", 12);
        register(SmallFireballEntity.class, "SmallFireball", 13);
        register(EnderPearlEntity.class, "ThrownEnderpearl", 14);
        register(EnderEyeEntity.class, "EyeOfEnderSignal", 15);
        register(PotionEntity.class, "ThrownPotion", 16);
        register(ExperienceBottleEntity.class, "ThrownExpBottle", 17);
        register(ItemFrameEntity.class, "ItemFrame", 18);
        register(WitherSkullEntity.class, "WitherSkull", 19);
        register(PrimedTntEntity.class, "PrimedTnt", 20);
        register(FallingBlockEntity.class, "FallingSand", 21);
        register(FireworksEntity.class, "FireworksRocketEntity", 22);
        register(ArmorStandEntity.class, "ArmorStand", 30);
        register(BoatEntity.class, "Boat", 41);
        register(RideableMinecartEntity.class, MinecartEntity__Type.RIDEABLE.getName(), 42);
        register(ChestMinecartEntity.class, MinecartEntity__Type.CHEST.getName(), 43);
        register(FurnaceMinecartEntity.class, MinecartEntity__Type.FURNACE.getName(), 44);
        register(TntMinecartEntity.class, MinecartEntity__Type.TNT.getName(), 45);
        register(HopperMinecartEntity.class, MinecartEntity__Type.HOPPER.getName(), 46);
        register(SpawnerMinecartEntity.class, MinecartEntity__Type.SPAWNER.getName(), 47);
        register(CommandBlockMinecartEntity.class, MinecartEntity__Type.COMMAND_BLOCK.getName(), 40);
        register(MobEntity.class, "Mob", 48);
        register(MonsterEntity.class, "Monster", 49);
        registerWithSpawnEgg(CreeperEntity.class, "Creeper", 50, 894731, 0);
        registerWithSpawnEgg(SkeletonEntity.class, "Skeleton", 51, 12698049, 4802889);
        registerWithSpawnEgg(SpiderEntity.class, "Spider", 52, 3419431, 11013646);
        register(GiantEntity.class, "Giant", 53);
        registerWithSpawnEgg(ZombieEntity.class, "Zombie", 54, 44975, 7969893);
        registerWithSpawnEgg(SlimeEntity.class, "Slime", 55, 5349438, 8306542);
        registerWithSpawnEgg(GhastEntity.class, "Ghast", 56, 16382457, 12369084);
        registerWithSpawnEgg(ZombiePigmanEntity.class, "PigZombie", 57, 15373203, 5009705);
        registerWithSpawnEgg(EndermanEntity.class, "Enderman", 58, 1447446, 0);
        registerWithSpawnEgg(CaveSpiderEntity.class, "CaveSpider", 59, 803406, 11013646);
        registerWithSpawnEgg(SilverfishEntity.class, "Silverfish", 60, 7237230, 3158064);
        registerWithSpawnEgg(BlazeEntity.class, "Blaze", 61, 16167425, 16775294);
        registerWithSpawnEgg(MagmaCubeEntity.class, "LavaSlime", 62, 3407872, 16579584);
        register(EnderDragonEntity.class, "EnderDragon", 63);
        register(WitherEntity.class, "WitherBoss", 64);
        registerWithSpawnEgg(BatEntity.class, "Bat", 65, 4996656, 986895);
        registerWithSpawnEgg(WitchEntity.class, "Witch", 66, 3407872, 5349438);
        registerWithSpawnEgg(EndermiteEntity.class, "Endermite", 67, 1447446, 7237230);
        registerWithSpawnEgg(GuardianEntity.class, "Guardian", 68, 5931634, 15826224);
        registerWithSpawnEgg(PigEntity.class, "Pig", 90, 15771042, 14377823);
        registerWithSpawnEgg(SheepEntity.class, "Sheep", 91, 15198183, 16758197);
        registerWithSpawnEgg(CowEntity.class, "Cow", 92, 4470310, 10592673);
        registerWithSpawnEgg(ChickenEntity.class, "Chicken", 93, 10592673, 16711680);
        registerWithSpawnEgg(SquidEntity.class, "Squid", 94, 2243405, 7375001);
        registerWithSpawnEgg(WolfEntity.class, "Wolf", 95, 14144467, 13545366);
        registerWithSpawnEgg(MooshroomEntity.class, "MushroomCow", 96, 10489616, 12040119);
        register(SnowGolemEntity.class, "SnowMan", 97);
        registerWithSpawnEgg(OcelotEntity.class, "Ozelot", 98, 15720061, 5653556);
        register(IronGolemEntity.class, "VillagerGolem", 99);
        registerWithSpawnEgg(HorseBaseEntity.class, "EntityHorse", 100, 12623485, 15656192);
        registerWithSpawnEgg(RabbitEntity.class, "Rabbit", 101, 10051392, 7555121);
        registerWithSpawnEgg(VillagerEntity.class, "Villager", 120, 5651507, 12422002);
        register(EnderCrystalEntity.class, "EnderCrystal", 200);
    }
}

