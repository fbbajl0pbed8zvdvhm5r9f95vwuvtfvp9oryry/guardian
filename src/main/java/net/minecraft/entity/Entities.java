package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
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
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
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
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Entities {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, EntityType> KEY_TO_TYPE = Maps.newHashMap();
    private static final Map<Class<? extends Entity>, String> TYPE_TO_KEY = Maps.newHashMap();
    private static final Map<Integer, EntityType> ID_TO_TYPE = Maps.newHashMap();
    private static final Map<Class<? extends Entity>, Integer> TYPE_TO_ID = Maps.newHashMap();
    private static final Map<String, Integer> KEY_TO_ID = Maps.newHashMap();
    private static final Map<String, String> f_49407507 = Maps.newHashMap();
    public static final Map<String, Entities.SpawnEggData> SPAWN_EGG_DATA = Maps.newLinkedHashMap();

    private static void register(Class<? extends Entity> class_, String string, int i) {
        if (KEY_TO_TYPE.containsKey(string)) {
            throw new IllegalArgumentException("ID is already registered: " + string);
        }

        if (ID_TO_TYPE.containsKey(i)) {
            throw new IllegalArgumentException("ID is already registered: " + i);
        }

        if (i == 0) {
            throw new IllegalArgumentException("Cannot register to reserved id: " + i);
        }

        if (class_ == null) {
            throw new IllegalArgumentException("Cannot register null clazz for id: " + i);
        }

        if ((class_.getModifiers() & 1024) != 1024) {
            EntityType entityType = new EntityType.Simple(class_);
            KEY_TO_TYPE.put(string, entityType);
            ID_TO_TYPE.put(i, entityType);
        }

        TYPE_TO_KEY.put(class_, string);
        TYPE_TO_ID.put(class_, i);
        KEY_TO_ID.put(string, i);
    }

    private static void registerWithSpawnEgg(Class<? extends Entity> class_, String string, int i, int j, int k) {
        register(class_, string, i);
        SPAWN_EGG_DATA.put(string, new Entities.SpawnEggData(string, j, k));
    }

    private static void m_16369399(String string, String string2, int i, int j, EntityType entityType) {
        KEY_TO_TYPE.put(string2, entityType);
        SPAWN_EGG_DATA.put(string2, new Entities.SpawnEggData(string2, i, j));
        f_49407507.put(string2, string);
    }

    @Nullable
    public static Entity createSilently(String string, World world) {
        EntityType entityType = KEY_TO_TYPE.get(string);
        return entityType != null ? entityType.create(world) : null;
    }

    @Nullable
    public static Entity create(NbtCompound nbtCompound, World world) {
        Entity entity = null;
        EntityType entityType = KEY_TO_TYPE.get(nbtCompound.getString("id"));
        if (entityType != null) {
            entity = entityType.create(world);
        }

        if (entity != null) {
            entity.readNbt(nbtCompound);
        } else {
            LOGGER.warn("Skipping Entity with id {}", new Object[]{nbtCompound.getString("id")});
        }

        return entity;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Entity create(int i, World world) {
        EntityType entityType = ID_TO_TYPE.get(i);
        Entity entity = null;
        if (entityType != null) {
            entity = entityType.create(world);
        }

        if (entity == null) {
            LOGGER.warn("Skipping Entity with id {}", new Object[]{i});
        }

        return entity;
    }

    public static int getId(Entity entity) {
        Integer integer = TYPE_TO_ID.get(entity.getClass());
        return integer == null ? 0 : integer;
    }

    public static String getKey(Entity entity) {
        return getId((Class<? extends Entity>)entity.getClass());
    }

    public static String getId(Class<? extends Entity> class_) {
        return TYPE_TO_KEY.get(class_);
    }

    public static void init() {
    }

    @Environment(EnvType.CLIENT)
    public static int getId(String string) {
        Integer integer = KEY_TO_ID.get(string);
        return integer == null ? 90 : integer;
    }

    public static List<String> getKeys(boolean bl) {
        Set<String> set = KEY_TO_TYPE.keySet();
        List<String> list = Lists.newArrayList();
        list.addAll(set);
        if (!bl) {
            list.removeAll(f_49407507.keySet());
        }

        list.add("LightningBolt");
        return list;
    }

    public static boolean is(Entity entity, String string) {
        String string2 = getKey(entity);
        if (string2 == null) {
            if (entity instanceof PlayerEntity) {
                string2 = "Player";
            } else {
                if (!(entity instanceof LightningBoltEntity)) {
                    return false;
                }

                string2 = "LightningBolt";
            }
        }

        return string.equals(string2) ? true : string2.equals(f_49407507.get(string));
    }

    public static boolean isKey(String string) {
        return "Player".equals(string) || getKeys(false).contains(string);
    }

    static {
        register(ItemEntity.class, "Item", 1);
        register(ExperienceOrbEntity.class, "XPOrb", 2);
        register(AreaEffectCloudEntity.class, "AreaEffectCloud", 3);
        register(EggEntity.class, "ThrownEgg", 7);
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
        register(SpectralArrowEntity.class, "SpectralArrow", 24);
        register(ShulkerBulletEntity.class, "ShulkerBullet", 25);
        register(DragonFireballEntity.class, "DragonFireball", 26);
        register(ArmorStandEntity.class, "ArmorStand", 30);
        register(BoatEntity.class, "Boat", 41);
        register(RideableMinecartEntity.class, MinecartEntity.Type.RIDEABLE.getName(), 42);
        register(ChestMinecartEntity.class, MinecartEntity.Type.CHEST.getName(), 43);
        register(FurnaceMinecartEntity.class, MinecartEntity.Type.FURNACE.getName(), 44);
        register(TntMinecartEntity.class, MinecartEntity.Type.TNT.getName(), 45);
        register(HopperMinecartEntity.class, MinecartEntity.Type.HOPPER.getName(), 46);
        register(SpawnerMinecartEntity.class, MinecartEntity.Type.SPAWNER.getName(), 47);
        register(CommandBlockMinecartEntity.class, MinecartEntity.Type.COMMAND_BLOCK.getName(), 40);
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
        registerWithSpawnEgg(ShulkerEntity.class, "Shulker", 69, 9725844, 5060690);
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
        registerWithSpawnEgg(PolarBearEntity.class, "PolarBear", 102, 15921906, 9803152);
        registerWithSpawnEgg(VillagerEntity.class, "Villager", 120, 5651507, 12422002);
        register(EnderCrystalEntity.class, "EnderCrystal", 200);
        m_16369399("Skeleton", "WitherSkeleton", 1315860, 4672845, new SkeletonEntity.WitherSkeletonType());
        m_16369399("Skeleton", "Stray", 6387319, 14543594, new SkeletonEntity.StrayType());
        m_16369399("Zombie", "Husk", 7958625, 15125652, new ZombieEntity.HuskType());
        m_16369399("Guardian", "ElderGuardian", 13552826, 7632531, new GuardianEntity.ElderGuardianType());
        m_16369399("Ozelot", "Cat", 15378745, 14383392, new OcelotEntity.OcelotType());
        m_16369399("EntityHorse", "Donkey", 5457209, 8811878, new HorseBaseEntity.DonkeyType());
        m_16369399("EntityHorse", "Mule", 1769984, 5321501, new HorseBaseEntity.MuleType());
        m_16369399("EntityHorse", "SkeletonHorse", 6842447, 15066584, new HorseBaseEntity.SkeletonHorseType());
        m_16369399("EntityHorse", "ZombieHorse", 3232308, 9945732, new HorseBaseEntity.ZombieHorseType());
    }

    public static class SpawnEggData {
        public final String id;
        public final int baseColor;
        public final int spotsColor;
        public final Stat killEntityStat;
        public final Stat entityKilledByStat;

        public SpawnEggData(String string, int i, int j) {
            this.id = string;
            this.baseColor = i;
            this.spotsColor = j;
            this.killEntityStat = Stats.createEntityKillStat(this);
            this.entityKilledByStat = Stats.createKilledByEntityStat(this);
        }
    }
}

