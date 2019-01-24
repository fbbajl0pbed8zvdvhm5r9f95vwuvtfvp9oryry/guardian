package net.minecraft.entity;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.types.Type;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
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
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.CodEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.entity.living.mob.water.PufferfishEntity;
import net.minecraft.entity.living.mob.water.SalmonEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;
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
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_22685453;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_45492595;
import net.minecraft.unmapped.C_91679108;
import net.minecraft.unmapped.C_93955679;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityType<T extends Entity> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityType<AreaEffectCloudEntity> AREA_EFFECT_CLOUD = register(
        "area_effect_cloud", EntityType.Builder.<AreaEffectCloudEntity>of(AreaEffectCloudEntity.class, AreaEffectCloudEntity::new).m_68160660(6.0F, 0.5F)
    );
    public static final EntityType<ArmorStandEntity> ARMOR_STAND = register(
        "armor_stand", EntityType.Builder.<ArmorStandEntity>of(ArmorStandEntity.class, ArmorStandEntity::new).m_68160660(0.5F, 1.975F)
    );
    public static final EntityType<ArrowEntity> ARROW = register(
        "arrow", EntityType.Builder.<ArrowEntity>of(ArrowEntity.class, ArrowEntity::new).m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<BatEntity> BAT = register("bat", EntityType.Builder.of(BatEntity.class, BatEntity::new).m_68160660(0.5F, 0.9F));
    public static final EntityType<BlazeEntity> BLAZE = register("blaze", EntityType.Builder.of(BlazeEntity.class, BlazeEntity::new).m_68160660(0.6F, 1.8F));
    public static final EntityType<BoatEntity> BOAT = register(
        "boat", EntityType.Builder.<BoatEntity>of(BoatEntity.class, BoatEntity::new).m_68160660(1.375F, 0.5625F)
    );
    public static final EntityType<OcelotEntity> CAT = register("cat", EntityType.Builder.of(OcelotEntity.class, OcelotEntity::new).m_68160660(0.6F, 0.7F));
    public static final EntityType<CaveSpiderEntity> CAVE_SPIDER = register(
        "cave_spider", EntityType.Builder.of(CaveSpiderEntity.class, CaveSpiderEntity::new).m_68160660(0.7F, 0.5F)
    );
    public static final EntityType<ChickenEntity> CHICKEN = register(
        "chicken", EntityType.Builder.of(ChickenEntity.class, ChickenEntity::new).m_68160660(0.4F, 0.7F)
    );
    public static final EntityType<CodEntity> COD = register("cod", EntityType.Builder.of(CodEntity.class, CodEntity::new).m_68160660(0.5F, 0.3F));
    public static final EntityType<CowEntity> COW = register("cow", EntityType.Builder.<CowEntity>of(CowEntity.class, CowEntity::new).m_68160660(0.9F, 1.4F));
    public static final EntityType<CreeperEntity> CREEPER = register(
        "creeper", EntityType.Builder.of(CreeperEntity.class, CreeperEntity::new).m_68160660(0.6F, 1.7F)
    );
    public static final EntityType<DonkeyEntity> DONKEY = register(
        "donkey", EntityType.Builder.of(DonkeyEntity.class, DonkeyEntity::new).m_68160660(1.3964844F, 1.6F)
    );
    public static final EntityType<DolphinEntity> DOLPHIN = register(
        "dolphin", EntityType.Builder.of(DolphinEntity.class, DolphinEntity::new).m_68160660(0.9F, 0.6F)
    );
    public static final EntityType<DragonFireballEntity> DRAGON_FIREBALL = register(
        "dragon_fireball", EntityType.Builder.<DragonFireballEntity>of(DragonFireballEntity.class, DragonFireballEntity::new).m_68160660(1.0F, 1.0F)
    );
    public static final EntityType<DrownedEntity> DROWNED = register(
        "drowned", EntityType.Builder.of(DrownedEntity.class, DrownedEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<ElderGuardianEntity> ELDER_GUARDIAN = register(
        "elder_guardian", EntityType.Builder.of(ElderGuardianEntity.class, ElderGuardianEntity::new).m_68160660(1.9975F, 1.9975F)
    );
    public static final EntityType<EnderCrystalEntity> ENDER_CRYSTAL = register(
        "end_crystal", EntityType.Builder.<EnderCrystalEntity>of(EnderCrystalEntity.class, EnderCrystalEntity::new).m_68160660(2.0F, 2.0F)
    );
    public static final EntityType<EnderDragonEntity> ENDER_DRAGON = register(
        "ender_dragon", EntityType.Builder.of(EnderDragonEntity.class, EnderDragonEntity::new).m_68160660(16.0F, 8.0F)
    );
    public static final EntityType<EndermanEntity> ENDERMAN = register(
        "enderman", EntityType.Builder.of(EndermanEntity.class, EndermanEntity::new).m_68160660(0.6F, 2.9F)
    );
    public static final EntityType<EndermiteEntity> ENDERMITE = register(
        "endermite", EntityType.Builder.of(EndermiteEntity.class, EndermiteEntity::new).m_68160660(0.4F, 0.3F)
    );
    public static final EntityType<EvokerFangsEntity> EVOCATION_FANGS = register(
        "evoker_fangs", EntityType.Builder.<EvokerFangsEntity>of(EvokerFangsEntity.class, EvokerFangsEntity::new).m_68160660(0.5F, 0.8F)
    );
    public static final EntityType<EvokerEntity> EVOCATION_ILLAGER = register(
        "evoker", EntityType.Builder.of(EvokerEntity.class, EvokerEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<ExperienceOrbEntity> XP_ORB = register(
        "experience_orb", EntityType.Builder.<ExperienceOrbEntity>of(ExperienceOrbEntity.class, ExperienceOrbEntity::new).m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<EnderEyeEntity> EYE_OF_ENDER_SIGNAL = register(
        "eye_of_ender", EntityType.Builder.<EnderEyeEntity>of(EnderEyeEntity.class, EnderEyeEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<FallingBlockEntity> FALLING_BLOCK = register(
        "falling_block", EntityType.Builder.<FallingBlockEntity>of(FallingBlockEntity.class, FallingBlockEntity::new).m_68160660(0.98F, 0.98F)
    );
    public static final EntityType<FireworksEntity> FIREWORKS_ROCKET = register(
        "firework_rocket", EntityType.Builder.<FireworksEntity>of(FireworksEntity.class, FireworksEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<GhastEntity> GHAST = register("ghast", EntityType.Builder.of(GhastEntity.class, GhastEntity::new).m_68160660(4.0F, 4.0F));
    public static final EntityType<GiantEntity> GIANT = register("giant", EntityType.Builder.of(GiantEntity.class, GiantEntity::new).m_68160660(3.6F, 11.7F));
    public static final EntityType<GuardianEntity> GUARDIAN = register(
        "guardian", EntityType.Builder.<GuardianEntity>of(GuardianEntity.class, GuardianEntity::new).m_68160660(0.85F, 0.85F)
    );
    public static final EntityType<HorseEntity> HORSE = register(
        "horse", EntityType.Builder.of(HorseEntity.class, HorseEntity::new).m_68160660(1.3964844F, 1.6F)
    );
    public static final EntityType<HuskEntity> HUSK = register("husk", EntityType.Builder.of(HuskEntity.class, HuskEntity::new).m_68160660(0.6F, 1.95F));
    public static final EntityType<IllusionerEntity> ILLUSION_ILLAGER = register(
        "illusioner", EntityType.Builder.of(IllusionerEntity.class, IllusionerEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<ItemEntity> ITEM = register(
        "item", EntityType.Builder.<ItemEntity>of(ItemEntity.class, ItemEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<ItemFrameEntity> ITEM_FRAME = register(
        "item_frame", EntityType.Builder.<ItemFrameEntity>of(ItemFrameEntity.class, ItemFrameEntity::new).m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<FireballEntity> FIREBALL = register(
        "fireball", EntityType.Builder.<FireballEntity>of(FireballEntity.class, FireballEntity::new).m_68160660(1.0F, 1.0F)
    );
    public static final EntityType<LeadKnotEntity> LEASH_KNOT = register(
        "leash_knot", EntityType.Builder.<LeadKnotEntity>of(LeadKnotEntity.class, LeadKnotEntity::new).notSerializable().m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<LlamaEntity> LLAMA = register("llama", EntityType.Builder.of(LlamaEntity.class, LlamaEntity::new).m_68160660(0.9F, 1.87F));
    public static final EntityType<LlamaSpitEntity> LLAMA_SPIT = register(
        "llama_spit", EntityType.Builder.<LlamaSpitEntity>of(LlamaSpitEntity.class, LlamaSpitEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<MagmaCubeEntity> MAGMA_CUBE = register(
        "magma_cube", EntityType.Builder.of(MagmaCubeEntity.class, MagmaCubeEntity::new).m_68160660(2.04F, 2.04F)
    );
    public static final EntityType<RideableMinecartEntity> MINECART = register(
        "minecart", EntityType.Builder.<RideableMinecartEntity>of(RideableMinecartEntity.class, RideableMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<ChestMinecartEntity> CHEST_MINECART = register(
        "chest_minecart", EntityType.Builder.<ChestMinecartEntity>of(ChestMinecartEntity.class, ChestMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<CommandBlockMinecartEntity> COMMAND_BLOCK_MINECART = register(
        "command_block_minecart",
        EntityType.Builder.<CommandBlockMinecartEntity>of(CommandBlockMinecartEntity.class, CommandBlockMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<FurnaceMinecartEntity> FURNACE_MINECART = register(
        "furnace_minecart", EntityType.Builder.<FurnaceMinecartEntity>of(FurnaceMinecartEntity.class, FurnaceMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<HopperMinecartEntity> HOPPER_MINECART = register(
        "hopper_minecart", EntityType.Builder.<HopperMinecartEntity>of(HopperMinecartEntity.class, HopperMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<SpawnerMinecartEntity> SPAWNER_MINECART = register(
        "spawner_minecart", EntityType.Builder.<SpawnerMinecartEntity>of(SpawnerMinecartEntity.class, SpawnerMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<TntMinecartEntity> TNT_MINECART = register(
        "tnt_minecart", EntityType.Builder.<TntMinecartEntity>of(TntMinecartEntity.class, TntMinecartEntity::new).m_68160660(0.98F, 0.7F)
    );
    public static final EntityType<MuleEntity> MULE = register("mule", EntityType.Builder.of(MuleEntity.class, MuleEntity::new).m_68160660(1.3964844F, 1.6F));
    public static final EntityType<MooshroomEntity> MOOSHROOM = register(
        "mooshroom", EntityType.Builder.of(MooshroomEntity.class, MooshroomEntity::new).m_68160660(0.9F, 1.4F)
    );
    public static final EntityType<C_45492595> OCELOT = register("ocelot", EntityType.Builder.of(C_45492595.class, C_45492595::new).m_68160660(0.6F, 0.7F));
    public static final EntityType<PaintingEntity> PAINTING = register(
        "painting", EntityType.Builder.<PaintingEntity>of(PaintingEntity.class, PaintingEntity::new).m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<C_93955679> PANDA = register("panda", EntityType.Builder.of(C_93955679.class, C_93955679::new).m_68160660(1.3F, 1.25F));
    public static final EntityType<ParrotEntity> PARROT = register(
        "parrot", EntityType.Builder.of(ParrotEntity.class, ParrotEntity::new).m_68160660(0.5F, 0.9F)
    );
    public static final EntityType<PigEntity> PIG = register("pig", EntityType.Builder.of(PigEntity.class, PigEntity::new).m_68160660(0.9F, 0.9F));
    public static final EntityType<PufferfishEntity> PUFFERFISH = register(
        "pufferfish", EntityType.Builder.of(PufferfishEntity.class, PufferfishEntity::new).m_68160660(0.7F, 0.7F)
    );
    public static final EntityType<ZombiePigmanEntity> ZOMBIE_PIGMAN = register(
        "zombie_pigman", EntityType.Builder.of(ZombiePigmanEntity.class, ZombiePigmanEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<PolarBearEntity> POLAR_BEAR = register(
        "polar_bear", EntityType.Builder.of(PolarBearEntity.class, PolarBearEntity::new).m_68160660(1.3F, 1.4F)
    );
    public static final EntityType<PrimedTntEntity> TNT = register(
        "tnt", EntityType.Builder.<PrimedTntEntity>of(PrimedTntEntity.class, PrimedTntEntity::new).m_68160660(0.98F, 0.98F)
    );
    public static final EntityType<RabbitEntity> RABBIT = register(
        "rabbit", EntityType.Builder.of(RabbitEntity.class, RabbitEntity::new).m_68160660(0.4F, 0.5F)
    );
    public static final EntityType<SalmonEntity> SALMON = register(
        "salmon", EntityType.Builder.of(SalmonEntity.class, SalmonEntity::new).m_68160660(0.7F, 0.4F)
    );
    public static final EntityType<SheepEntity> SHEEP = register("sheep", EntityType.Builder.of(SheepEntity.class, SheepEntity::new).m_68160660(0.9F, 1.3F));
    public static final EntityType<ShulkerEntity> SHULKER = register(
        "shulker", EntityType.Builder.of(ShulkerEntity.class, ShulkerEntity::new).m_68160660(1.0F, 1.0F)
    );
    public static final EntityType<ShulkerBulletEntity> SHULKER_BULLET = register(
        "shulker_bullet", EntityType.Builder.<ShulkerBulletEntity>of(ShulkerBulletEntity.class, ShulkerBulletEntity::new).m_68160660(0.3125F, 0.3125F)
    );
    public static final EntityType<SilverfishEntity> SILVERFISH = register(
        "silverfish", EntityType.Builder.of(SilverfishEntity.class, SilverfishEntity::new).m_68160660(0.4F, 0.3F)
    );
    public static final EntityType<SkeletonEntity> SKELETON = register(
        "skeleton", EntityType.Builder.of(SkeletonEntity.class, SkeletonEntity::new).m_68160660(0.6F, 1.99F)
    );
    public static final EntityType<SkeletonHorseEntity> SKELETON_HORSE = register(
        "skeleton_horse", EntityType.Builder.of(SkeletonHorseEntity.class, SkeletonHorseEntity::new).m_68160660(1.3964844F, 1.6F)
    );
    public static final EntityType<SlimeEntity> SLIME = register(
        "slime", EntityType.Builder.<SlimeEntity>of(SlimeEntity.class, SlimeEntity::new).m_68160660(2.04F, 2.04F)
    );
    public static final EntityType<SmallFireballEntity> SMALL_FIREBALL = register(
        "small_fireball", EntityType.Builder.<SmallFireballEntity>of(SmallFireballEntity.class, SmallFireballEntity::new).m_68160660(0.3125F, 0.3125F)
    );
    public static final EntityType<SnowGolemEntity> SNOWMAN = register(
        "snow_golem", EntityType.Builder.of(SnowGolemEntity.class, SnowGolemEntity::new).m_68160660(0.7F, 1.9F)
    );
    public static final EntityType<SnowballEntity> SNOWBALL = register(
        "snowball", EntityType.Builder.<SnowballEntity>of(SnowballEntity.class, SnowballEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<SpectralArrowEntity> SPECTRAL_ARROW = register(
        "spectral_arrow", EntityType.Builder.<SpectralArrowEntity>of(SpectralArrowEntity.class, SpectralArrowEntity::new).m_68160660(0.5F, 0.5F)
    );
    public static final EntityType<SpiderEntity> SPIDER = register(
        "spider", EntityType.Builder.<SpiderEntity>of(SpiderEntity.class, SpiderEntity::new).m_68160660(1.4F, 0.9F)
    );
    public static final EntityType<SquidEntity> SQUID = register("squid", EntityType.Builder.of(SquidEntity.class, SquidEntity::new).m_68160660(0.8F, 0.8F));
    public static final EntityType<StrayEntity> STRAY = register("stray", EntityType.Builder.of(StrayEntity.class, StrayEntity::new).m_68160660(0.6F, 1.99F));
    public static final EntityType<TropicalFishEntity> TROPICAL_FISH = register(
        "tropical_fish", EntityType.Builder.of(TropicalFishEntity.class, TropicalFishEntity::new).m_68160660(0.5F, 0.4F)
    );
    public static final EntityType<TurtleEntity> TURTLE = register(
        "turtle", EntityType.Builder.of(TurtleEntity.class, TurtleEntity::new).m_68160660(1.2F, 0.4F)
    );
    public static final EntityType<EggEntity> EGG = register("egg", EntityType.Builder.<EggEntity>of(EggEntity.class, EggEntity::new).m_68160660(0.25F, 0.25F));
    public static final EntityType<EnderPearlEntity> ENDER_PEARL = register(
        "ender_pearl", EntityType.Builder.<EnderPearlEntity>of(EnderPearlEntity.class, EnderPearlEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<ExperienceBottleEntity> XP_BOTTLE = register(
        "experience_bottle", EntityType.Builder.<ExperienceBottleEntity>of(ExperienceBottleEntity.class, ExperienceBottleEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<PotionEntity> POTION = register(
        "potion", EntityType.Builder.<PotionEntity>of(PotionEntity.class, PotionEntity::new).m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<VexEntity> VEX = register("vex", EntityType.Builder.of(VexEntity.class, VexEntity::new).m_68160660(0.4F, 0.8F));
    public static final EntityType<VillagerEntity> VILLAGER = register(
        "villager", EntityType.Builder.<VillagerEntity>of(VillagerEntity.class, VillagerEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<IronGolemEntity> IRON_GOLEM = register(
        "iron_golem", EntityType.Builder.of(IronGolemEntity.class, IronGolemEntity::new).m_68160660(1.4F, 2.7F)
    );
    public static final EntityType<VindicatorEntity> VINDICATION_ILLAGER = register(
        "vindicator", EntityType.Builder.of(VindicatorEntity.class, VindicatorEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<C_91679108> PILLAGER = register("pillager", EntityType.Builder.of(C_91679108.class, C_91679108::new).m_68160660(0.6F, 1.95F));
    public static final EntityType<WitchEntity> WITCH = register("witch", EntityType.Builder.of(WitchEntity.class, WitchEntity::new).m_68160660(0.6F, 1.95F));
    public static final EntityType<WitherEntity> WITCHER = register(
        "wither", EntityType.Builder.of(WitherEntity.class, WitherEntity::new).m_68160660(0.9F, 3.5F)
    );
    public static final EntityType<WitherSkeletonEntity> WITHER_SKELETON = register(
        "wither_skeleton", EntityType.Builder.of(WitherSkeletonEntity.class, WitherSkeletonEntity::new).m_68160660(0.7F, 2.4F)
    );
    public static final EntityType<WitherSkullEntity> WITHER_SKULL = register(
        "wither_skull", EntityType.Builder.<WitherSkullEntity>of(WitherSkullEntity.class, WitherSkullEntity::new).m_68160660(0.3125F, 0.3125F)
    );
    public static final EntityType<WolfEntity> WOLF = register("wolf", EntityType.Builder.of(WolfEntity.class, WolfEntity::new).m_68160660(0.6F, 0.85F));
    public static final EntityType<ZombieEntity> ZOMBIE = register(
        "zombie", EntityType.Builder.<ZombieEntity>of(ZombieEntity.class, ZombieEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<ZombieHorseEntity> ZOMBIE_HORSE = register(
        "zombie_horse", EntityType.Builder.of(ZombieHorseEntity.class, ZombieHorseEntity::new).m_68160660(1.3964844F, 1.6F)
    );
    public static final EntityType<ZombieVillagerEntity> ZOMBIE_VILLAGER = register(
        "zombie_villager", EntityType.Builder.of(ZombieVillagerEntity.class, ZombieVillagerEntity::new).m_68160660(0.6F, 1.95F)
    );
    public static final EntityType<PhantomEntity> PHANTOM = register(
        "phantom", EntityType.Builder.of(PhantomEntity.class, PhantomEntity::new).m_68160660(0.9F, 0.5F)
    );
    public static final EntityType<C_22685453> ILLAGER_BEAST = register(
        "illager_beast", EntityType.Builder.of(C_22685453.class, C_22685453::new).m_68160660(1.95F, 2.2F)
    );
    public static final EntityType<LightningBoltEntity> LIGHTNING_BOLT = register(
        "lightning_bolt", EntityType.Builder.empty(LightningBoltEntity.class).notSerializable().m_68160660(0.0F, 0.0F)
    );
    public static final EntityType<PlayerEntity> PLAYER = register(
        "player", EntityType.Builder.empty(PlayerEntity.class).notSerializable().notSummonable().m_68160660(0.6F, 1.8F)
    );
    public static final EntityType<FishingBobberEntity> FISHING_BOBBER = register(
        "fishing_bobber", EntityType.Builder.empty(FishingBobberEntity.class).notSerializable().notSummonable().m_68160660(0.25F, 0.25F)
    );
    public static final EntityType<TridentEntity> TRIDENT = register(
        "trident", EntityType.Builder.<TridentEntity>of(TridentEntity.class, TridentEntity::new).m_68160660(0.5F, 0.5F)
    );
    private final Class<? extends T> type;
    private final Function<? super World, ? extends T> factory;
    private final boolean serializable;
    private final boolean summonable;
    @Nullable
    private String key;
    @Nullable
    private Text name;
    @Nullable
    private Identifier f_90934321;
    @Nullable
    private final Type<?> f_58223149;
    private final float f_89905549;
    private final float f_08399749;

    private static <T extends Entity> EntityType<T> register(String string, EntityType.Builder<T> builder) {
        return Registry.register(Registry.ENTITY_TYPE, string, builder.build(string));
    }

    @Nullable
    public static Identifier getKey(EntityType<?> entityType) {
        return Registry.ENTITY_TYPE.getKey(entityType);
    }

    public static Optional<EntityType<?>> getType(String string) {
        return Registry.ENTITY_TYPE.m_45772998(Identifier.parse(string));
    }

    public EntityType(
        Class<? extends T> class_, Function<? super World, ? extends T> function, boolean bl, boolean bl2, @Nullable Type<?> type, float f, float g
    ) {
        this.type = class_;
        this.factory = function;
        this.serializable = bl;
        this.summonable = bl2;
        this.f_58223149 = type;
        this.f_89905549 = f;
        this.f_08399749 = g;
    }

    @Nullable
    public Entity spawn(
        World world, @Nullable ItemStack itemStack, @Nullable PlayerEntity playerEntity, BlockPos blockPos, C_31453009 c_31453009, boolean bl, boolean bl2
    ) {
        return this.m_27747205(
            world,
            itemStack == null ? null : itemStack.getNbt(),
            itemStack != null && itemStack.hasCustomHoverName() ? itemStack.getHoverName() : null,
            playerEntity,
            blockPos,
            c_31453009,
            bl,
            bl2
        );
    }

    @Nullable
    public T m_27747205(
        World world,
        @Nullable NbtCompound nbtCompound,
        @Nullable Text text,
        @Nullable PlayerEntity playerEntity,
        BlockPos blockPos,
        C_31453009 c_31453009,
        boolean bl,
        boolean bl2
    ) {
        T entity = this.m_17763122(world, nbtCompound, text, playerEntity, blockPos, c_31453009, bl, bl2);
        world.addEntity(entity);
        return entity;
    }

    @Nullable
    public T m_17763122(
        World world,
        @Nullable NbtCompound nbtCompound,
        @Nullable Text text,
        @Nullable PlayerEntity playerEntity,
        BlockPos blockPos,
        C_31453009 c_31453009,
        boolean bl,
        boolean bl2
    ) {
        T entity = this.create(world);
        if (entity == null) {
            return null;
        }

        double d;
        if (bl) {
            entity.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5);
            d = m_02707172(world, blockPos, bl2, entity.getShape());
        } else {
            d = 0.0;
        }

        entity.setPositionAndAngles(
            blockPos.getX() + 0.5, blockPos.getY() + d, blockPos.getZ() + 0.5, MathHelper.wrapDegrees(world.random.nextFloat() * 360.0F), 0.0F
        );
        if (entity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)entity;
            mobEntity.headYaw = mobEntity.yaw;
            mobEntity.bodyYaw = mobEntity.yaw;
            mobEntity.initialize(world, world.getLocalDifficulty(new BlockPos(mobEntity)), c_31453009, null, nbtCompound);
            mobEntity.playAmbientSound();
        }

        if (text != null && entity instanceof LivingEntity) {
            entity.setCustomName(text);
        }

        m_40551340(world, playerEntity, entity, nbtCompound);
        return entity;
    }

    protected static double m_02707172(WorldView worldView, BlockPos blockPos, boolean bl, Box box) {
        Box box2 = new Box(blockPos);
        if (bl) {
            box2 = box2.expanded(0.0, -1.0, 0.0);
        }

        Stream<VoxelShape> stream = worldView.getCollisions(null, box2);
        return 1.0 + VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box, stream, bl ? -2.0 : -1.0);
    }

    public static void m_40551340(World world, @Nullable PlayerEntity playerEntity, @Nullable Entity entity, @Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
            MinecraftServer minecraftServer = world.getServer();
            if (minecraftServer != null && entity != null) {
                if (world.isClient
                    || !entity.requireOpForPlacingWithNbt()
                    || playerEntity != null && minecraftServer.getPlayerManager().isOp(playerEntity.getGameProfile())) {
                    NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                    UUID uUID = entity.getUuid();
                    nbtCompound2.merge(nbtCompound.getCompound("EntityTag"));
                    entity.setUuid(uUID);
                    entity.readNbt(nbtCompound2);
                }
            }
        }
    }

    public boolean isSerializable() {
        return this.serializable;
    }

    public boolean isSummonable() {
        return this.summonable;
    }

    public Class<? extends T> getType() {
        return this.type;
    }

    public String getTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("entity", Registry.ENTITY_TYPE.getKey(this));
        }

        return this.key;
    }

    public Text getName() {
        if (this.name == null) {
            this.name = new TranslatableText(this.getTranslationKey());
        }

        return this.name;
    }

    public Identifier m_97928943() {
        if (this.f_90934321 == null) {
            Identifier identifier = Registry.ENTITY_TYPE.getKey(this);
            this.f_90934321 = new Identifier(identifier.getNamespace(), "entities/" + identifier.getPath());
        }

        return this.f_90934321;
    }

    public float m_20079164() {
        return this.f_89905549;
    }

    public float m_39357292() {
        return this.f_08399749;
    }

    @Nullable
    public T create(World world) {
        return (T)this.factory.apply(world);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Entity create(int i, World world) {
        return create(world, Registry.ENTITY_TYPE.get(i));
    }

    public static Optional<Entity> create(NbtCompound nbtCompound, World world) {
        return Utils.m_03198809(
            m_87085783(nbtCompound).map(entityType -> entityType.create(world)),
            entity -> entity.readNbt(nbtCompound),
            () -> LOGGER.warn("Skipping Entity with id {}", nbtCompound.getString("id"))
        );
    }

    public Box m_03147621(double d, double e, double f) {
        float g = this.m_20079164() / 2.0F;
        return new Box(d - g, e, f - g, d + g, e + this.m_39357292(), f + g);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    private static Entity create(World world, @Nullable EntityType<?> entityType) {
        return entityType == null ? null : entityType.create(world);
    }

    public static Optional<EntityType<?>> m_87085783(NbtCompound nbtCompound) {
        return Registry.ENTITY_TYPE.m_45772998(new Identifier(nbtCompound.getString("id")));
    }

    @Nullable
    private static Entity m_55077533(NbtCompound nbtCompound, World world, Function<Entity, Entity> function) {
        return m_30610875(nbtCompound, world).map(function).map(entity -> {
            if (nbtCompound.contains("Passengers", 9)) {
                NbtList nbtList = nbtCompound.getList("Passengers", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    Entity entity2 = m_55077533(nbtList.getCompound(i), world, function);
                    if (entity2 != null) {
                        entity2.startRiding(entity, true);
                    }
                }
            }

            return (Entity)entity;
        }).orElse(null);
    }

    @Nullable
    public static Entity m_65871966(NbtCompound nbtCompound, World world, WorldChunk worldChunk) {
        return m_55077533(nbtCompound, world, entity -> {
            worldChunk.addEntity(entity);
            return entity;
        });
    }

    @Nullable
    public static Entity m_58299011(NbtCompound nbtCompound, World world, double d, double e, double f, boolean bl) {
        return m_55077533(nbtCompound, world, entity -> {
            entity.setPositionAndAngles(d, e, f, entity.yaw, entity.pitch);
            return bl && !world.addEntity(entity) ? null : entity;
        });
    }

    @Nullable
    public static Entity m_14712097(NbtCompound nbtCompound, World world, boolean bl) {
        return m_55077533(nbtCompound, world, entity -> bl && !world.addEntity(entity) ? null : entity);
    }

    private static Optional<Entity> m_30610875(NbtCompound nbtCompound, World world) {
        try {
            return create(nbtCompound, world);
        } catch (RuntimeException runtimeException) {
            LOGGER.warn("Exception loading entity: ", runtimeException);
            return Optional.empty();
        }
    }

    public static void m_57757184(Entity entity, WorldAccess worldAccess) {
        if (worldAccess.addEntity(entity) && entity.hasPassengers()) {
            for (Entity entity2 : entity.getPassengers()) {
                m_57757184(entity2, worldAccess);
            }
        }
    }

    public static class Builder<T extends Entity> {
        private final Class<? extends T> type;
        private final Function<? super World, ? extends T> factory;
        private boolean serializable = true;
        private boolean summonable = true;
        private float f_57784429 = -1.0F;
        private float f_00242974 = -1.0F;

        private Builder(Class<? extends T> class_, Function<? super World, ? extends T> function) {
            this.type = class_;
            this.factory = function;
        }

        public static <T extends Entity> EntityType.Builder<T> of(Class<? extends T> class_, Function<? super World, ? extends T> function) {
            return new EntityType.Builder<>(class_, function);
        }

        public static <T extends Entity> EntityType.Builder<T> empty(Class<? extends T> class_) {
            return new EntityType.Builder<>(class_, world -> null);
        }

        public EntityType.Builder<T> m_68160660(float f, float g) {
            this.f_57784429 = f;
            this.f_00242974 = g;
            return this;
        }

        public EntityType.Builder<T> notSummonable() {
            this.summonable = false;
            return this;
        }

        public EntityType.Builder<T> notSerializable() {
            this.serializable = false;
            return this;
        }

        public EntityType<T> build(String string) {
            Type<?> type = null;
            if (this.serializable) {
                try {
                    type = DataFixes.getDataFixer()
                        .getSchema(DataFixUtils.makeKey(SharedConstants.m_66841122().getWorldVersion()))
                        .getChoiceType(TypeReferences.ENTITY_TREE, string);
                } catch (IllegalStateException illegalStateException) {
                    if (SharedConstants.isDevelopment) {
                        throw illegalStateException;
                    }

                    EntityType.LOGGER.warn("No data fixer registered for entity {}", string);
                }
            }

            return new EntityType<>(this.type, this.factory, this.serializable, this.summonable, type, this.f_57784429, this.f_00242974);
        }
    }
}

