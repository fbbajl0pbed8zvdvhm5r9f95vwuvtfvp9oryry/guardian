package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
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
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.WitherSkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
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
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Entities {
    public static final Identifier LIGHTNING_BOLT_ID = new Identifier("lightning_bolt");
    private static final Identifier PLAYER_ID = new Identifier("player");
    private static final Logger LOGGER = LogManager.getLogger();
    public static final IdRegistry<Identifier, Class<? extends Entity>> REGISTRY = new IdRegistry<>();
    public static final Map<Identifier, Entities.SpawnEggData> SPAWN_EGG_DATA = Maps.newLinkedHashMap();
    public static final Set<Identifier> IDS = Sets.newHashSet();
    private static final List<String> NAMES = Lists.newArrayList();

    @Nullable
    public static Identifier getKey(Entity entity) {
        return getId((Class<? extends Entity>)entity.getClass());
    }

    @Nullable
    public static Identifier getId(Class<? extends Entity> class_) {
        return REGISTRY.getKey(class_);
    }

    @Nullable
    public static String getName(Entity entity) {
        int i = REGISTRY.getId((Class<? extends Entity>)entity.getClass());
        return i == -1 ? null : NAMES.get(i);
    }

    @Nullable
    public static String getName(@Nullable Identifier identifier) {
        int i = REGISTRY.getId(REGISTRY.get(identifier));
        return i == -1 ? null : NAMES.get(i);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Class<? extends Entity> getType(int i) {
        return REGISTRY.get(i);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Class<? extends Entity> getType(String string) {
        return REGISTRY.get(new Identifier(string));
    }

    @Nullable
    public static Entity createSilently(@Nullable Class<? extends Entity> class_, World world) {
        if (class_ == null) {
            return null;
        }

        try {
            return class_.getConstructor(World.class).newInstance(world);
        } catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    @Nullable
    public static Entity create(Identifier identifier, World world) {
        return createSilently(REGISTRY.get(identifier), world);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Entity create(int i, World world) {
        return createSilently(getType(i), world);
    }

    @Nullable
    public static Entity create(NbtCompound nbtCompound, World world) {
        Identifier identifier = new Identifier(nbtCompound.getString("id"));
        Entity entity = create(identifier, world);
        if (entity == null) {
            LOGGER.warn("Skipping Entity with id {}", identifier);
        } else {
            entity.readNbt(nbtCompound);
        }

        return entity;
    }

    public static Set<Identifier> getKeys() {
        return IDS;
    }

    public static boolean is(Entity entity, Identifier identifier) {
        Identifier identifier2 = getId((Class<? extends Entity>)entity.getClass());
        if (identifier2 != null) {
            return identifier2.equals(identifier);
        } else if (entity instanceof PlayerEntity) {
            return PLAYER_ID.equals(identifier);
        } else {
            return entity instanceof LightningBoltEntity ? LIGHTNING_BOLT_ID.equals(identifier) : false;
        }
    }

    public static boolean exists(Identifier identifier) {
        return PLAYER_ID.equals(identifier) || getKeys().contains(identifier);
    }

    public static String getIdsAsString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (Identifier identifier : getKeys()) {
            stringBuilder.append(identifier).append(", ");
        }

        stringBuilder.append(PLAYER_ID);
        return stringBuilder.toString();
    }

    public static void init() {
        register(1, "item", ItemEntity.class, "Item");
        register(2, "xp_orb", ExperienceOrbEntity.class, "XPOrb");
        register(3, "area_effect_cloud", AreaEffectCloudEntity.class, "AreaEffectCloud");
        register(4, "elder_guardian", ElderGuardianEntity.class, "ElderGuardian");
        register(5, "wither_skeleton", WitherSkeletonEntity.class, "WitherSkeleton");
        register(6, "stray", StrayEntity.class, "Stray");
        register(7, "egg", EggEntity.class, "ThrownEgg");
        register(8, "leash_knot", LeadKnotEntity.class, "LeashKnot");
        register(9, "painting", PaintingEntity.class, "Painting");
        register(10, "arrow", ArrowEntity.class, "Arrow");
        register(11, "snowball", SnowballEntity.class, "Snowball");
        register(12, "fireball", FireballEntity.class, "Fireball");
        register(13, "small_fireball", SmallFireballEntity.class, "SmallFireball");
        register(14, "ender_pearl", EnderPearlEntity.class, "ThrownEnderpearl");
        register(15, "eye_of_ender_signal", EnderEyeEntity.class, "EyeOfEnderSignal");
        register(16, "potion", PotionEntity.class, "ThrownPotion");
        register(17, "xp_bottle", ExperienceBottleEntity.class, "ThrownExpBottle");
        register(18, "item_frame", ItemFrameEntity.class, "ItemFrame");
        register(19, "wither_skull", WitherSkullEntity.class, "WitherSkull");
        register(20, "tnt", PrimedTntEntity.class, "PrimedTnt");
        register(21, "falling_block", FallingBlockEntity.class, "FallingSand");
        register(22, "fireworks_rocket", FireworksEntity.class, "FireworksRocketEntity");
        register(23, "husk", HuskEntity.class, "Husk");
        register(24, "spectral_arrow", SpectralArrowEntity.class, "SpectralArrow");
        register(25, "shulker_bullet", ShulkerBulletEntity.class, "ShulkerBullet");
        register(26, "dragon_fireball", DragonFireballEntity.class, "DragonFireball");
        register(27, "zombie_villager", ZombieVillagerEntity.class, "ZombieVillager");
        register(28, "skeleton_horse", SkeletonHorseEntity.class, "SkeletonHorse");
        register(29, "zombie_horse", ZombieHorseEntity.class, "ZombieHorse");
        register(30, "armor_stand", ArmorStandEntity.class, "ArmorStand");
        register(31, "donkey", DonkeyEntity.class, "Donkey");
        register(32, "mule", MuleEntity.class, "Mule");
        register(33, "evocation_fangs", EvokerFangsEntity.class, "EvocationFangs");
        register(34, "evocation_illager", EvokerEntity.class, "EvocationIllager");
        register(35, "vex", VexEntity.class, "Vex");
        register(36, "vindication_illager", VindicatorEntity.class, "VindicationIllager");
        register(37, "illusion_illager", IllusionerEntity.class, "IllusionIllager");
        register(40, "commandblock_minecart", CommandBlockMinecartEntity.class, MinecartEntity.Type.COMMAND_BLOCK.getName());
        register(41, "boat", BoatEntity.class, "Boat");
        register(42, "minecart", RideableMinecartEntity.class, MinecartEntity.Type.RIDEABLE.getName());
        register(43, "chest_minecart", ChestMinecartEntity.class, MinecartEntity.Type.CHEST.getName());
        register(44, "furnace_minecart", FurnaceMinecartEntity.class, MinecartEntity.Type.FURNACE.getName());
        register(45, "tnt_minecart", TntMinecartEntity.class, MinecartEntity.Type.TNT.getName());
        register(46, "hopper_minecart", HopperMinecartEntity.class, MinecartEntity.Type.HOPPER.getName());
        register(47, "spawner_minecart", SpawnerMinecartEntity.class, MinecartEntity.Type.SPAWNER.getName());
        register(50, "creeper", CreeperEntity.class, "Creeper");
        register(51, "skeleton", SkeletonEntity.class, "Skeleton");
        register(52, "spider", SpiderEntity.class, "Spider");
        register(53, "giant", GiantEntity.class, "Giant");
        register(54, "zombie", ZombieEntity.class, "Zombie");
        register(55, "slime", SlimeEntity.class, "Slime");
        register(56, "ghast", GhastEntity.class, "Ghast");
        register(57, "zombie_pigman", ZombiePigmanEntity.class, "PigZombie");
        register(58, "enderman", EndermanEntity.class, "Enderman");
        register(59, "cave_spider", CaveSpiderEntity.class, "CaveSpider");
        register(60, "silverfish", SilverfishEntity.class, "Silverfish");
        register(61, "blaze", BlazeEntity.class, "Blaze");
        register(62, "magma_cube", MagmaCubeEntity.class, "LavaSlime");
        register(63, "ender_dragon", EnderDragonEntity.class, "EnderDragon");
        register(64, "wither", WitherEntity.class, "WitherBoss");
        register(65, "bat", BatEntity.class, "Bat");
        register(66, "witch", WitchEntity.class, "Witch");
        register(67, "endermite", EndermiteEntity.class, "Endermite");
        register(68, "guardian", GuardianEntity.class, "Guardian");
        register(69, "shulker", ShulkerEntity.class, "Shulker");
        register(90, "pig", PigEntity.class, "Pig");
        register(91, "sheep", SheepEntity.class, "Sheep");
        register(92, "cow", CowEntity.class, "Cow");
        register(93, "chicken", ChickenEntity.class, "Chicken");
        register(94, "squid", SquidEntity.class, "Squid");
        register(95, "wolf", WolfEntity.class, "Wolf");
        register(96, "mooshroom", MooshroomEntity.class, "MushroomCow");
        register(97, "snowman", SnowGolemEntity.class, "SnowMan");
        register(98, "ocelot", OcelotEntity.class, "Ozelot");
        register(99, "villager_golem", IronGolemEntity.class, "VillagerGolem");
        register(100, "horse", HorseEntity.class, "Horse");
        register(101, "rabbit", RabbitEntity.class, "Rabbit");
        register(102, "polar_bear", PolarBearEntity.class, "PolarBear");
        register(103, "llama", LlamaEntity.class, "Llama");
        register(104, "llama_spit", LlamaSpitEntity.class, "LlamaSpit");
        register(105, "parrot", ParrotEntity.class, "Parrot");
        register(120, "villager", VillagerEntity.class, "Villager");
        register(200, "ender_crystal", EnderCrystalEntity.class, "EnderCrystal");
        registerWithSpawnEgg("bat", 4996656, 986895);
        registerWithSpawnEgg("blaze", 16167425, 16775294);
        registerWithSpawnEgg("cave_spider", 803406, 11013646);
        registerWithSpawnEgg("chicken", 10592673, 16711680);
        registerWithSpawnEgg("cow", 4470310, 10592673);
        registerWithSpawnEgg("creeper", 894731, 0);
        registerWithSpawnEgg("donkey", 5457209, 8811878);
        registerWithSpawnEgg("elder_guardian", 13552826, 7632531);
        registerWithSpawnEgg("enderman", 1447446, 0);
        registerWithSpawnEgg("endermite", 1447446, 7237230);
        registerWithSpawnEgg("evocation_illager", 9804699, 1973274);
        registerWithSpawnEgg("ghast", 16382457, 12369084);
        registerWithSpawnEgg("guardian", 5931634, 15826224);
        registerWithSpawnEgg("horse", 12623485, 15656192);
        registerWithSpawnEgg("husk", 7958625, 15125652);
        registerWithSpawnEgg("llama", 12623485, 10051392);
        registerWithSpawnEgg("magma_cube", 3407872, 16579584);
        registerWithSpawnEgg("mooshroom", 10489616, 12040119);
        registerWithSpawnEgg("mule", 1769984, 5321501);
        registerWithSpawnEgg("ocelot", 15720061, 5653556);
        registerWithSpawnEgg("parrot", 894731, 16711680);
        registerWithSpawnEgg("pig", 15771042, 14377823);
        registerWithSpawnEgg("polar_bear", 15921906, 9803152);
        registerWithSpawnEgg("rabbit", 10051392, 7555121);
        registerWithSpawnEgg("sheep", 15198183, 16758197);
        registerWithSpawnEgg("shulker", 9725844, 5060690);
        registerWithSpawnEgg("silverfish", 7237230, 3158064);
        registerWithSpawnEgg("skeleton", 12698049, 4802889);
        registerWithSpawnEgg("skeleton_horse", 6842447, 15066584);
        registerWithSpawnEgg("slime", 5349438, 8306542);
        registerWithSpawnEgg("spider", 3419431, 11013646);
        registerWithSpawnEgg("squid", 2243405, 7375001);
        registerWithSpawnEgg("stray", 6387319, 14543594);
        registerWithSpawnEgg("vex", 8032420, 15265265);
        registerWithSpawnEgg("villager", 5651507, 12422002);
        registerWithSpawnEgg("vindication_illager", 9804699, 2580065);
        registerWithSpawnEgg("witch", 3407872, 5349438);
        registerWithSpawnEgg("wither_skeleton", 1315860, 4672845);
        registerWithSpawnEgg("wolf", 14144467, 13545366);
        registerWithSpawnEgg("zombie", 44975, 7969893);
        registerWithSpawnEgg("zombie_horse", 3232308, 9945732);
        registerWithSpawnEgg("zombie_pigman", 15373203, 5009705);
        registerWithSpawnEgg("zombie_villager", 5651507, 7969893);
        IDS.add(LIGHTNING_BOLT_ID);
    }

    private static void register(int i, String string, Class<? extends Entity> class_, String string2) {
        try {
            class_.getConstructor(World.class);
        } catch (NoSuchMethodException noSuchMethodException) {
            throw new RuntimeException("Invalid class " + class_ + " no constructor taking " + World.class.getName());
        }

        if ((class_.getModifiers() & 1024) == 1024) {
            throw new RuntimeException("Invalid abstract class " + class_);
        }

        Identifier identifier = new Identifier(string);
        REGISTRY.register(i, identifier, class_);
        IDS.add(identifier);

        while (NAMES.size() <= i) {
            NAMES.add(null);
        }

        NAMES.set(i, string2);
    }

    protected static Entities.SpawnEggData registerWithSpawnEgg(String string, int i, int j) {
        Identifier identifier = new Identifier(string);
        return SPAWN_EGG_DATA.put(identifier, new Entities.SpawnEggData(identifier, i, j));
    }

    public static class SpawnEggData {
        public final Identifier id;
        public final int baseColor;
        public final int spotsColor;
        public final Stat killEntityStat;
        public final Stat entityKilledByStat;

        public SpawnEggData(Identifier identifier, int i, int j) {
            this.id = identifier;
            this.baseColor = i;
            this.spotsColor = j;
            this.killEntityStat = Stats.createEntityKillStat(this);
            this.entityKilledByStat = Stats.createKilledByEntityStat(this);
        }
    }
}

