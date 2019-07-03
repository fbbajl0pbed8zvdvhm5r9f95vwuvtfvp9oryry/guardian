package net.minecraft.entity;

import com.mojang.datafixers.DataFixUtils;
import java.util.Collections;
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
import net.minecraft.entity.living.mob.MobCategory;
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
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0124228;
import net.minecraft.unmapped.C_0605708;
import net.minecraft.unmapped.C_3981729;
import net.minecraft.unmapped.C_5466985;
import net.minecraft.unmapped.C_5999260;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.unmapped.C_6710431;
import net.minecraft.unmapped.C_9609197;
import net.minecraft.unmapped.C_9864909;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityType<T extends Entity> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final EntityType<AreaEffectCloudEntity> AREA_EFFECT_CLOUD = register(
        "area_effect_cloud", EntityType.Builder.<AreaEffectCloudEntity>of(AreaEffectCloudEntity::new, MobCategory.f_4501862).m_6448345().m_9770209(6.0F, 0.5F)
    );
    public static final EntityType<ArmorStandEntity> ARMOR_STAND = register(
        "armor_stand", EntityType.Builder.<ArmorStandEntity>of(ArmorStandEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 1.975F)
    );
    public static final EntityType<ArrowEntity> ARROW = register(
        "arrow", EntityType.Builder.<ArrowEntity>of(ArrowEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<BatEntity> BAT = register("bat", EntityType.Builder.of(BatEntity::new, MobCategory.AMBIENT).m_9770209(0.5F, 0.9F));
    public static final EntityType<BlazeEntity> BLAZE = register(
        "blaze", EntityType.Builder.of(BlazeEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(0.6F, 1.8F)
    );
    public static final EntityType<BoatEntity> BOAT = register(
        "boat", EntityType.Builder.<BoatEntity>of(BoatEntity::new, MobCategory.f_4501862).m_9770209(1.375F, 0.5625F)
    );
    public static final EntityType<OcelotEntity> f_1035284 = register(
        "cat", EntityType.Builder.of(OcelotEntity::new, MobCategory.CREATURE).m_9770209(0.6F, 0.7F)
    );
    public static final EntityType<CaveSpiderEntity> CAVE_SPIDER = register(
        "cave_spider", EntityType.Builder.of(CaveSpiderEntity::new, MobCategory.MONSTER).m_9770209(0.7F, 0.5F)
    );
    public static final EntityType<ChickenEntity> CHICKEN = register(
        "chicken", EntityType.Builder.of(ChickenEntity::new, MobCategory.CREATURE).m_9770209(0.4F, 0.7F)
    );
    public static final EntityType<CodEntity> COD = register("cod", EntityType.Builder.of(CodEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.5F, 0.3F));
    public static final EntityType<CowEntity> COW = register("cow", EntityType.Builder.of(CowEntity::new, MobCategory.CREATURE).m_9770209(0.9F, 1.4F));
    public static final EntityType<CreeperEntity> CREEPER = register(
        "creeper", EntityType.Builder.of(CreeperEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.7F)
    );
    public static final EntityType<DonkeyEntity> DONKEY = register(
        "donkey", EntityType.Builder.of(DonkeyEntity::new, MobCategory.CREATURE).m_9770209(1.3964844F, 1.5F)
    );
    public static final EntityType<DolphinEntity> DOLPHIN = register(
        "dolphin", EntityType.Builder.of(DolphinEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.9F, 0.6F)
    );
    public static final EntityType<DragonFireballEntity> DRAGON_FIREBALL = register(
        "dragon_fireball", EntityType.Builder.<DragonFireballEntity>of(DragonFireballEntity::new, MobCategory.f_4501862).m_9770209(1.0F, 1.0F)
    );
    public static final EntityType<DrownedEntity> DROWNED = register(
        "drowned", EntityType.Builder.of(DrownedEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<ElderGuardianEntity> ELDER_GUARDIAN = register(
        "elder_guardian", EntityType.Builder.of(ElderGuardianEntity::new, MobCategory.MONSTER).m_9770209(1.9975F, 1.9975F)
    );
    public static final EntityType<EnderCrystalEntity> ENDER_CRYSTAL = register(
        "end_crystal", EntityType.Builder.<EnderCrystalEntity>of(EnderCrystalEntity::new, MobCategory.f_4501862).m_9770209(2.0F, 2.0F)
    );
    public static final EntityType<EnderDragonEntity> ENDER_DRAGON = register(
        "ender_dragon", EntityType.Builder.of(EnderDragonEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(16.0F, 8.0F)
    );
    public static final EntityType<EndermanEntity> ENDERMAN = register(
        "enderman", EntityType.Builder.of(EndermanEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 2.9F)
    );
    public static final EntityType<EndermiteEntity> ENDERMITE = register(
        "endermite", EntityType.Builder.of(EndermiteEntity::new, MobCategory.MONSTER).m_9770209(0.4F, 0.3F)
    );
    public static final EntityType<EvokerFangsEntity> EVOCATION_FANGS = register(
        "evoker_fangs", EntityType.Builder.<EvokerFangsEntity>of(EvokerFangsEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.8F)
    );
    public static final EntityType<EvokerEntity> EVOCATION_ILLAGER = register(
        "evoker", EntityType.Builder.of(EvokerEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<ExperienceOrbEntity> XP_ORB = register(
        "experience_orb", EntityType.Builder.<ExperienceOrbEntity>of(ExperienceOrbEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<EnderEyeEntity> EYE_OF_ENDER_SIGNAL = register(
        "eye_of_ender", EntityType.Builder.<EnderEyeEntity>of(EnderEyeEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<FallingBlockEntity> FALLING_BLOCK = register(
        "falling_block", EntityType.Builder.<FallingBlockEntity>of(FallingBlockEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.98F)
    );
    public static final EntityType<FireworksEntity> FIREWORKS_ROCKET = register(
        "firework_rocket", EntityType.Builder.<FireworksEntity>of(FireworksEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<C_6710431> f_5152503 = register("fox", EntityType.Builder.of(C_6710431::new, MobCategory.CREATURE).m_9770209(0.6F, 0.7F));
    public static final EntityType<GhastEntity> GHAST = register(
        "ghast", EntityType.Builder.of(GhastEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(4.0F, 4.0F)
    );
    public static final EntityType<GiantEntity> GIANT = register("giant", EntityType.Builder.of(GiantEntity::new, MobCategory.MONSTER).m_9770209(3.6F, 12.0F));
    public static final EntityType<GuardianEntity> GUARDIAN = register(
        "guardian", EntityType.Builder.of(GuardianEntity::new, MobCategory.MONSTER).m_9770209(0.85F, 0.85F)
    );
    public static final EntityType<HorseEntity> HORSE = register(
        "horse", EntityType.Builder.of(HorseEntity::new, MobCategory.CREATURE).m_9770209(1.3964844F, 1.6F)
    );
    public static final EntityType<HuskEntity> HUSK = register("husk", EntityType.Builder.of(HuskEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F));
    public static final EntityType<IllusionerEntity> ILLUSION_ILLAGER = register(
        "illusioner", EntityType.Builder.of(IllusionerEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<ItemEntity> ITEM = register(
        "item", EntityType.Builder.<ItemEntity>of(ItemEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<ItemFrameEntity> ITEM_FRAME = register(
        "item_frame", EntityType.Builder.<ItemFrameEntity>of(ItemFrameEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<FireballEntity> FIREBALL = register(
        "fireball", EntityType.Builder.<FireballEntity>of(FireballEntity::new, MobCategory.f_4501862).m_9770209(1.0F, 1.0F)
    );
    public static final EntityType<LeadKnotEntity> LEASH_KNOT = register(
        "leash_knot", EntityType.Builder.<LeadKnotEntity>of(LeadKnotEntity::new, MobCategory.f_4501862).notSerializable().m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<LlamaEntity> LLAMA = register("llama", EntityType.Builder.of(LlamaEntity::new, MobCategory.CREATURE).m_9770209(0.9F, 1.87F));
    public static final EntityType<LlamaSpitEntity> LLAMA_SPIT = register(
        "llama_spit", EntityType.Builder.<LlamaSpitEntity>of(LlamaSpitEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<MagmaCubeEntity> MAGMA_CUBE = register(
        "magma_cube", EntityType.Builder.of(MagmaCubeEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(2.04F, 2.04F)
    );
    public static final EntityType<RideableMinecartEntity> MINECART = register(
        "minecart", EntityType.Builder.<RideableMinecartEntity>of(RideableMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<ChestMinecartEntity> CHEST_MINECART = register(
        "chest_minecart", EntityType.Builder.<ChestMinecartEntity>of(ChestMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<CommandBlockMinecartEntity> COMMAND_BLOCK_MINECART = register(
        "command_block_minecart",
        EntityType.Builder.<CommandBlockMinecartEntity>of(CommandBlockMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<FurnaceMinecartEntity> FURNACE_MINECART = register(
        "furnace_minecart", EntityType.Builder.<FurnaceMinecartEntity>of(FurnaceMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<HopperMinecartEntity> HOPPER_MINECART = register(
        "hopper_minecart", EntityType.Builder.<HopperMinecartEntity>of(HopperMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<SpawnerMinecartEntity> SPAWNER_MINECART = register(
        "spawner_minecart", EntityType.Builder.<SpawnerMinecartEntity>of(SpawnerMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<TntMinecartEntity> TNT_MINECART = register(
        "tnt_minecart", EntityType.Builder.<TntMinecartEntity>of(TntMinecartEntity::new, MobCategory.f_4501862).m_9770209(0.98F, 0.7F)
    );
    public static final EntityType<MuleEntity> MULE = register("mule", EntityType.Builder.of(MuleEntity::new, MobCategory.CREATURE).m_9770209(1.3964844F, 1.6F));
    public static final EntityType<MooshroomEntity> MOOSHROOM = register(
        "mooshroom", EntityType.Builder.of(MooshroomEntity::new, MobCategory.CREATURE).m_9770209(0.9F, 1.4F)
    );
    public static final EntityType<C_3981729> OCELOT = register("ocelot", EntityType.Builder.of(C_3981729::new, MobCategory.CREATURE).m_9770209(0.6F, 0.7F));
    public static final EntityType<PaintingEntity> PAINTING = register(
        "painting", EntityType.Builder.<PaintingEntity>of(PaintingEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<C_5999260> f_2876185 = register("panda", EntityType.Builder.of(C_5999260::new, MobCategory.CREATURE).m_9770209(1.3F, 1.25F));
    public static final EntityType<ParrotEntity> PARROT = register(
        "parrot", EntityType.Builder.of(ParrotEntity::new, MobCategory.CREATURE).m_9770209(0.5F, 0.9F)
    );
    public static final EntityType<PigEntity> PIG = register("pig", EntityType.Builder.of(PigEntity::new, MobCategory.CREATURE).m_9770209(0.9F, 0.9F));
    public static final EntityType<PufferfishEntity> PUFFERFISH = register(
        "pufferfish", EntityType.Builder.of(PufferfishEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.7F, 0.7F)
    );
    public static final EntityType<ZombiePigmanEntity> ZOMBIE_PIGMAN = register(
        "zombie_pigman", EntityType.Builder.of(ZombiePigmanEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<PolarBearEntity> POLAR_BEAR = register(
        "polar_bear", EntityType.Builder.of(PolarBearEntity::new, MobCategory.CREATURE).m_9770209(1.4F, 1.4F)
    );
    public static final EntityType<PrimedTntEntity> TNT = register(
        "tnt", EntityType.Builder.<PrimedTntEntity>of(PrimedTntEntity::new, MobCategory.f_4501862).m_6448345().m_9770209(0.98F, 0.98F)
    );
    public static final EntityType<RabbitEntity> RABBIT = register(
        "rabbit", EntityType.Builder.of(RabbitEntity::new, MobCategory.CREATURE).m_9770209(0.4F, 0.5F)
    );
    public static final EntityType<SalmonEntity> SALMON = register(
        "salmon", EntityType.Builder.of(SalmonEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.7F, 0.4F)
    );
    public static final EntityType<SheepEntity> SHEEP = register("sheep", EntityType.Builder.of(SheepEntity::new, MobCategory.CREATURE).m_9770209(0.9F, 1.3F));
    public static final EntityType<ShulkerEntity> SHULKER = register(
        "shulker", EntityType.Builder.of(ShulkerEntity::new, MobCategory.MONSTER).m_6448345().m_0707409().m_9770209(1.0F, 1.0F)
    );
    public static final EntityType<ShulkerBulletEntity> SHULKER_BULLET = register(
        "shulker_bullet", EntityType.Builder.<ShulkerBulletEntity>of(ShulkerBulletEntity::new, MobCategory.f_4501862).m_9770209(0.3125F, 0.3125F)
    );
    public static final EntityType<SilverfishEntity> SILVERFISH = register(
        "silverfish", EntityType.Builder.of(SilverfishEntity::new, MobCategory.MONSTER).m_9770209(0.4F, 0.3F)
    );
    public static final EntityType<SkeletonEntity> SKELETON = register(
        "skeleton", EntityType.Builder.of(SkeletonEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.99F)
    );
    public static final EntityType<SkeletonHorseEntity> SKELETON_HORSE = register(
        "skeleton_horse", EntityType.Builder.of(SkeletonHorseEntity::new, MobCategory.CREATURE).m_9770209(1.3964844F, 1.6F)
    );
    public static final EntityType<SlimeEntity> SLIME = register("slime", EntityType.Builder.of(SlimeEntity::new, MobCategory.MONSTER).m_9770209(2.04F, 2.04F));
    public static final EntityType<SmallFireballEntity> SMALL_FIREBALL = register(
        "small_fireball", EntityType.Builder.<SmallFireballEntity>of(SmallFireballEntity::new, MobCategory.f_4501862).m_9770209(0.3125F, 0.3125F)
    );
    public static final EntityType<SnowGolemEntity> SNOWMAN = register(
        "snow_golem", EntityType.Builder.of(SnowGolemEntity::new, MobCategory.f_4501862).m_9770209(0.7F, 1.9F)
    );
    public static final EntityType<SnowballEntity> SNOWBALL = register(
        "snowball", EntityType.Builder.<SnowballEntity>of(SnowballEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<SpectralArrowEntity> SPECTRAL_ARROW = register(
        "spectral_arrow", EntityType.Builder.<SpectralArrowEntity>of(SpectralArrowEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<SpiderEntity> SPIDER = register(
        "spider", EntityType.Builder.of(SpiderEntity::new, MobCategory.MONSTER).m_9770209(1.4F, 0.9F)
    );
    public static final EntityType<SquidEntity> SQUID = register(
        "squid", EntityType.Builder.of(SquidEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.8F, 0.8F)
    );
    public static final EntityType<StrayEntity> STRAY = register("stray", EntityType.Builder.of(StrayEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.99F));
    public static final EntityType<C_0605708> f_2060672 = register(
        "trader_llama", EntityType.Builder.of(C_0605708::new, MobCategory.CREATURE).m_9770209(0.9F, 1.87F)
    );
    public static final EntityType<TropicalFishEntity> TROPICAL_FISH = register(
        "tropical_fish", EntityType.Builder.of(TropicalFishEntity::new, MobCategory.WATER_CREATURE).m_9770209(0.5F, 0.4F)
    );
    public static final EntityType<TurtleEntity> TURTLE = register(
        "turtle", EntityType.Builder.of(TurtleEntity::new, MobCategory.CREATURE).m_9770209(1.2F, 0.4F)
    );
    public static final EntityType<EggEntity> EGG = register(
        "egg", EntityType.Builder.<EggEntity>of(EggEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<EnderPearlEntity> ENDER_PEARL = register(
        "ender_pearl", EntityType.Builder.<EnderPearlEntity>of(EnderPearlEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<ExperienceBottleEntity> XP_BOTTLE = register(
        "experience_bottle", EntityType.Builder.<ExperienceBottleEntity>of(ExperienceBottleEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<PotionEntity> POTION = register(
        "potion", EntityType.Builder.<PotionEntity>of(PotionEntity::new, MobCategory.f_4501862).m_9770209(0.25F, 0.25F)
    );
    public static final EntityType<TridentEntity> TRIDENT = register(
        "trident", EntityType.Builder.<TridentEntity>of(TridentEntity::new, MobCategory.f_4501862).m_9770209(0.5F, 0.5F)
    );
    public static final EntityType<VexEntity> VEX = register(
        "vex", EntityType.Builder.of(VexEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(0.4F, 0.8F)
    );
    public static final EntityType<VillagerEntity> VILLAGER = register(
        "villager", EntityType.Builder.<VillagerEntity>of(VillagerEntity::new, MobCategory.f_4501862).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<IronGolemEntity> IRON_GOLEM = register(
        "iron_golem", EntityType.Builder.of(IronGolemEntity::new, MobCategory.f_4501862).m_9770209(1.4F, 2.7F)
    );
    public static final EntityType<VindicatorEntity> VINDICATION_ILLAGER = register(
        "vindicator", EntityType.Builder.of(VindicatorEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<C_5466985> f_8352723 = register(
        "pillager", EntityType.Builder.of(C_5466985::new, MobCategory.MONSTER).m_0707409().m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<C_0124228> f_8836400 = register(
        "wandering_trader", EntityType.Builder.of(C_0124228::new, MobCategory.CREATURE).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<WitchEntity> WITCH = register("witch", EntityType.Builder.of(WitchEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F));
    public static final EntityType<WitherEntity> WITCHER = register(
        "wither", EntityType.Builder.of(WitherEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(0.9F, 3.5F)
    );
    public static final EntityType<WitherSkeletonEntity> WITHER_SKELETON = register(
        "wither_skeleton", EntityType.Builder.of(WitherSkeletonEntity::new, MobCategory.MONSTER).m_6448345().m_9770209(0.7F, 2.4F)
    );
    public static final EntityType<WitherSkullEntity> WITHER_SKULL = register(
        "wither_skull", EntityType.Builder.<WitherSkullEntity>of(WitherSkullEntity::new, MobCategory.f_4501862).m_9770209(0.3125F, 0.3125F)
    );
    public static final EntityType<WolfEntity> WOLF = register("wolf", EntityType.Builder.of(WolfEntity::new, MobCategory.CREATURE).m_9770209(0.6F, 0.85F));
    public static final EntityType<ZombieEntity> ZOMBIE = register(
        "zombie", EntityType.Builder.<ZombieEntity>of(ZombieEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<ZombieHorseEntity> ZOMBIE_HORSE = register(
        "zombie_horse", EntityType.Builder.of(ZombieHorseEntity::new, MobCategory.CREATURE).m_9770209(1.3964844F, 1.6F)
    );
    public static final EntityType<ZombieVillagerEntity> ZOMBIE_VILLAGER = register(
        "zombie_villager", EntityType.Builder.of(ZombieVillagerEntity::new, MobCategory.MONSTER).m_9770209(0.6F, 1.95F)
    );
    public static final EntityType<PhantomEntity> PHANTOM = register(
        "phantom", EntityType.Builder.of(PhantomEntity::new, MobCategory.MONSTER).m_9770209(0.9F, 0.5F)
    );
    public static final EntityType<C_9609197> f_1709052 = register("ravager", EntityType.Builder.of(C_9609197::new, MobCategory.MONSTER).m_9770209(1.95F, 2.2F));
    public static final EntityType<LightningBoltEntity> LIGHTNING_BOLT = register(
        "lightning_bolt", EntityType.Builder.<LightningBoltEntity>empty(MobCategory.f_4501862).notSerializable().m_9770209(0.0F, 0.0F)
    );
    public static final EntityType<PlayerEntity> PLAYER = register(
        "player", EntityType.Builder.<PlayerEntity>empty(MobCategory.f_4501862).notSerializable().notSummonable().m_9770209(0.6F, 1.8F)
    );
    public static final EntityType<FishingBobberEntity> FISHING_BOBBER = register(
        "fishing_bobber", EntityType.Builder.<FishingBobberEntity>empty(MobCategory.f_4501862).notSerializable().notSummonable().m_9770209(0.25F, 0.25F)
    );
    private final EntityType.C_3135507<T> factory;
    private final MobCategory type;
    private final boolean serializable;
    private final boolean summonable;
    private final boolean f_9677662;
    private final boolean f_2827166;
    @Nullable
    private String key;
    @Nullable
    private Text name;
    @Nullable
    private Identifier f_3485908;
    private final C_9864909 f_3299993;

    private static <T extends Entity> EntityType<T> register(String string, EntityType.Builder<T> builder) {
        return Registry.register(Registry.ENTITY_TYPE, string, builder.build(string));
    }

    public static Identifier getKey(EntityType<?> entityType) {
        return Registry.ENTITY_TYPE.getKey(entityType);
    }

    public static Optional<EntityType<?>> getType(String string) {
        return Registry.ENTITY_TYPE.m_6375686(Identifier.parse(string));
    }

    public EntityType(EntityType.C_3135507<T> c_3135507, MobCategory mobCategory, boolean bl, boolean bl2, boolean bl3, boolean bl4, C_9864909 c_9864909) {
        this.factory = c_3135507;
        this.type = mobCategory;
        this.f_2827166 = bl4;
        this.serializable = bl;
        this.summonable = bl2;
        this.f_9677662 = bl3;
        this.f_3299993 = c_9864909;
    }

    @Nullable
    public Entity spawn(
        World world, @Nullable ItemStack itemStack, @Nullable PlayerEntity playerEntity, BlockPos blockPos, C_6558498 c_6558498, boolean bl, boolean bl2
    ) {
        return this.m_6566248(
            world,
            itemStack == null ? null : itemStack.getNbt(),
            itemStack != null && itemStack.hasCustomHoverName() ? itemStack.getHoverName() : null,
            playerEntity,
            blockPos,
            c_6558498,
            bl,
            bl2
        );
    }

    @Nullable
    public T m_6566248(
        World world,
        @Nullable NbtCompound nbtCompound,
        @Nullable Text text,
        @Nullable PlayerEntity playerEntity,
        BlockPos blockPos,
        C_6558498 c_6558498,
        boolean bl,
        boolean bl2
    ) {
        T entity = this.m_9068353(world, nbtCompound, text, playerEntity, blockPos, c_6558498, bl, bl2);
        world.addEntity(entity);
        return entity;
    }

    @Nullable
    public T m_9068353(
        World world,
        @Nullable NbtCompound nbtCompound,
        @Nullable Text text,
        @Nullable PlayerEntity playerEntity,
        BlockPos blockPos,
        C_6558498 c_6558498,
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
            d = m_4340499(world, blockPos, bl2, entity.getShape());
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
            mobEntity.initialize(world, world.getLocalDifficulty(new BlockPos(mobEntity)), c_6558498, null, nbtCompound);
            mobEntity.playAmbientSound();
        }

        if (text != null && entity instanceof LivingEntity) {
            entity.setCustomName(text);
        }

        m_5553313(world, playerEntity, entity, nbtCompound);
        return entity;
    }

    protected static double m_4340499(WorldView worldView, BlockPos blockPos, boolean bl, Box box) {
        Box box2 = new Box(blockPos);
        if (bl) {
            box2 = box2.expanded(0.0, -1.0, 0.0);
        }

        Stream<VoxelShape> stream = worldView.getCollisions(null, box2, Collections.emptySet());
        return 1.0 + VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box, stream, bl ? -2.0 : -1.0);
    }

    public static void m_5553313(World world, @Nullable PlayerEntity playerEntity, @Nullable Entity entity, @Nullable NbtCompound nbtCompound) {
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

    public boolean m_4697208() {
        return this.f_9677662;
    }

    public boolean m_3641110() {
        return this.f_2827166;
    }

    public MobCategory getType() {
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

    public Identifier m_5784345() {
        if (this.f_3485908 == null) {
            Identifier identifier = Registry.ENTITY_TYPE.getKey(this);
            this.f_3485908 = new Identifier(identifier.getNamespace(), "entities/" + identifier.getPath());
        }

        return this.f_3485908;
    }

    public float m_2657486() {
        return this.f_3299993.f_1239645;
    }

    public float m_7219569() {
        return this.f_3299993.f_2243091;
    }

    @Nullable
    public T create(World world) {
        return this.factory.create(this, world);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Entity create(int i, World world) {
        return create(world, Registry.ENTITY_TYPE.get(i));
    }

    public static Optional<Entity> create(NbtCompound nbtCompound, World world) {
        return Utils.m_1582637(
            m_2181933(nbtCompound).map(entityType -> entityType.create(world)),
            entity -> entity.readNbt(nbtCompound),
            () -> LOGGER.warn("Skipping Entity with id {}", nbtCompound.getString("id"))
        );
    }

    public Box m_5261786(double d, double e, double f) {
        float g = this.m_2657486() / 2.0F;
        return new Box(d - g, e, f - g, d + g, e + this.m_7219569(), f + g);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    private static Entity create(World world, @Nullable EntityType<?> entityType) {
        return entityType == null ? null : entityType.create(world);
    }

    public C_9864909 m_5910661() {
        return this.f_3299993;
    }

    public static Optional<EntityType<?>> m_2181933(NbtCompound nbtCompound) {
        return Registry.ENTITY_TYPE.m_6375686(new Identifier(nbtCompound.getString("id")));
    }

    @Nullable
    public static Entity m_9051744(NbtCompound nbtCompound, World world, Function<Entity, Entity> function) {
        return m_3877873(nbtCompound, world).map(function).map(entity -> {
            if (nbtCompound.contains("Passengers", 9)) {
                NbtList nbtList = nbtCompound.getList("Passengers", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    Entity entity2 = m_9051744(nbtList.getCompound(i), world, function);
                    if (entity2 != null) {
                        entity2.startRiding(entity, true);
                    }
                }
            }

            return (Entity)entity;
        }).orElse(null);
    }

    private static Optional<Entity> m_3877873(NbtCompound nbtCompound, World world) {
        try {
            return create(nbtCompound, world);
        } catch (RuntimeException runtimeException) {
            LOGGER.warn("Exception loading entity: ", runtimeException);
            return Optional.empty();
        }
    }

    public int m_6972920() {
        if (this == PLAYER) {
            return 32;
        } else if (this == ENDER_CRYSTAL) {
            return 16;
        } else if (this == ENDER_DRAGON
            || this == TNT
            || this == FALLING_BLOCK
            || this == ITEM_FRAME
            || this == LEASH_KNOT
            || this == PAINTING
            || this == ARMOR_STAND
            || this == XP_ORB
            || this == AREA_EFFECT_CLOUD
            || this == EVOCATION_FANGS) {
            return 10;
        } else {
            return this != FISHING_BOBBER
                    && this != ARROW
                    && this != SPECTRAL_ARROW
                    && this != TRIDENT
                    && this != SMALL_FIREBALL
                    && this != DRAGON_FIREBALL
                    && this != FIREBALL
                    && this != WITHER_SKULL
                    && this != SNOWBALL
                    && this != LLAMA_SPIT
                    && this != ENDER_PEARL
                    && this != EYE_OF_ENDER_SIGNAL
                    && this != EGG
                    && this != POTION
                    && this != XP_BOTTLE
                    && this != FIREWORKS_ROCKET
                    && this != ITEM
                ? 5
                : 4;
        }
    }

    public int m_2647952() {
        if (this == PLAYER || this == EVOCATION_FANGS) {
            return 2;
        } else if (this == EYE_OF_ENDER_SIGNAL) {
            return 4;
        } else if (this == FISHING_BOBBER) {
            return 5;
        } else if (this == SMALL_FIREBALL
            || this == DRAGON_FIREBALL
            || this == FIREBALL
            || this == WITHER_SKULL
            || this == SNOWBALL
            || this == LLAMA_SPIT
            || this == ENDER_PEARL
            || this == EGG
            || this == POTION
            || this == XP_BOTTLE
            || this == FIREWORKS_ROCKET
            || this == TNT) {
            return 10;
        } else if (this == ARROW || this == SPECTRAL_ARROW || this == TRIDENT || this == ITEM || this == FALLING_BLOCK || this == XP_ORB) {
            return 20;
        } else {
            return this != ITEM_FRAME && this != LEASH_KNOT && this != PAINTING && this != AREA_EFFECT_CLOUD && this != ENDER_CRYSTAL ? 3 : Integer.MAX_VALUE;
        }
    }

    public boolean m_2773926() {
        return this != PLAYER
            && this != LLAMA_SPIT
            && this != WITCHER
            && this != BAT
            && this != ITEM_FRAME
            && this != LEASH_KNOT
            && this != PAINTING
            && this != ENDER_CRYSTAL
            && this != EVOCATION_FANGS;
    }

    public boolean m_3474047(Tag<EntityType<?>> tag) {
        return tag.contains(this);
    }

    public static class Builder<T extends Entity> {
        private final EntityType.C_3135507<T> factory;
        private final MobCategory type;
        private boolean serializable = true;
        private boolean summonable = true;
        private boolean f_1996173;
        private boolean f_7067062;
        private C_9864909 f_4184271 = C_9864909.m_5297796(0.6F, 1.8F);

        private Builder(EntityType.C_3135507<T> c_3135507, MobCategory mobCategory) {
            this.factory = c_3135507;
            this.type = mobCategory;
            this.f_7067062 = mobCategory == MobCategory.CREATURE || mobCategory == MobCategory.f_4501862;
        }

        public static <T extends Entity> EntityType.Builder<T> of(EntityType.C_3135507<T> c_3135507, MobCategory mobCategory) {
            return new EntityType.Builder<>(c_3135507, mobCategory);
        }

        public static <T extends Entity> EntityType.Builder<T> empty(MobCategory mobCategory) {
            return new EntityType.Builder<>((entityType, world) -> null, mobCategory);
        }

        public EntityType.Builder<T> m_9770209(float f, float g) {
            this.f_4184271 = C_9864909.m_5297796(f, g);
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

        public EntityType.Builder<T> m_6448345() {
            this.f_1996173 = true;
            return this;
        }

        public EntityType.Builder<T> m_0707409() {
            this.f_7067062 = true;
            return this;
        }

        public EntityType<T> build(String string) {
            if (this.serializable) {
                try {
                    DataFixes.getDataFixer()
                        .getSchema(DataFixUtils.makeKey(SharedConstants.m_0171173().getWorldVersion()))
                        .getChoiceType(TypeReferences.ENTITY_TREE, string);
                } catch (IllegalStateException illegalStateException) {
                    if (SharedConstants.isDevelopment) {
                        throw illegalStateException;
                    }

                    EntityType.LOGGER.warn("No data fixer registered for entity {}", string);
                }
            }

            return new EntityType<>(this.factory, this.type, this.serializable, this.summonable, this.f_1996173, this.f_7067062, this.f_4184271);
        }
    }

    public interface C_3135507<T extends Entity> {
        T create(EntityType<T> entityType, World world);
    }
}

