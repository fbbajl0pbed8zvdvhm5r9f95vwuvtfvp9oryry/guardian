package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_45492595;
import net.minecraft.unmapped.C_91679108;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;

public class SpawnPlacement {
    private static final Map<EntityType<?>, SpawnPlacement.SpawnConditions> CONDITIONS = Maps.newHashMap();

    private static <T extends MobEntity> void m_50993161(
        EntityType<T> entityType, SpawnPlacement.SpawnEnvironment spawnEnvironment, HeightMap.Type type, SpawnPlacement.C_74473130<T> c_74473130
    ) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.put(entityType, new SpawnPlacement.SpawnConditions(type, spawnEnvironment, c_74473130));
        if (spawnConditions != null) {
            throw new IllegalStateException("Duplicate registration for type " + Registry.ENTITY_TYPE.getKey(entityType));
        }
    }

    public static SpawnPlacement.SpawnEnvironment getEnvironment(EntityType<?> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS : spawnConditions.environment;
    }

    public static HeightMap.Type getHeightMap(@Nullable EntityType<?> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? HeightMap.Type.MOTION_BLOCKING_NO_LEAVES : spawnConditions.heightMap;
    }

    public static <T extends Entity> boolean m_09795678(
        EntityType<T> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random
    ) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null || spawnConditions.f_52005289.m_88644057(entityType, worldAccess, c_31453009, blockPos, random);
    }

    static {
        m_50993161(EntityType.COD, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_45778411);
        m_50993161(EntityType.DOLPHIN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, DolphinEntity::m_78560968);
        m_50993161(EntityType.DROWNED, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, DrownedEntity::m_99600859);
        m_50993161(EntityType.GUARDIAN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GuardianEntity::m_11405806);
        m_50993161(EntityType.PUFFERFISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_45778411);
        m_50993161(EntityType.SALMON, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_45778411);
        m_50993161(EntityType.SQUID, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SquidEntity::m_79724178);
        m_50993161(EntityType.TROPICAL_FISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_45778411);
        m_50993161(EntityType.BAT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, BatEntity::m_57900469);
        m_50993161(EntityType.BLAZE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_57917779);
        m_50993161(EntityType.CAVE_SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.CHICKEN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.COW, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.CREEPER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.DONKEY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.ENDERMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.ENDERMITE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndermiteEntity::m_42407000);
        m_50993161(EntityType.ENDER_DRAGON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.GHAST, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GhastEntity::m_67983396);
        m_50993161(EntityType.GIANT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.HUSK, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, HuskEntity::m_21787641);
        m_50993161(EntityType.IRON_GOLEM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.LLAMA, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.MAGMA_CUBE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MagmaCubeEntity::m_03355064);
        m_50993161(EntityType.MOOSHROOM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MooshroomEntity::m_91911630);
        m_50993161(EntityType.MULE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.OCELOT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, C_45492595::m_34112020);
        m_50993161(EntityType.PARROT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, ParrotEntity::m_69474640);
        m_50993161(EntityType.PIG, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.PILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, C_91679108::m_35009161);
        m_50993161(EntityType.POLAR_BEAR, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, PolarBearEntity::m_26746345);
        m_50993161(EntityType.RABBIT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, RabbitEntity::m_24431778);
        m_50993161(EntityType.SHEEP, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.SILVERFISH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SilverfishEntity::m_53691164);
        m_50993161(EntityType.SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.SKELETON_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.SLIME, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SlimeEntity::m_75613397);
        m_50993161(EntityType.SNOWMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.STRAY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, StrayEntity::m_34222753);
        m_50993161(EntityType.TURTLE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, TurtleEntity::m_57053806);
        m_50993161(EntityType.VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.WITCH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.WITCHER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.WITHER_SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.WOLF, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.ZOMBIE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.ZOMBIE_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(
            EntityType.ZOMBIE_PIGMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, ZombiePigmanEntity::m_45631636
        );
        m_50993161(EntityType.ZOMBIE_VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.CAT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.ELDER_GUARDIAN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GuardianEntity::m_11405806);
        m_50993161(
            EntityType.EVOCATION_ILLAGER, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421
        );
        m_50993161(EntityType.FOX, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(
            EntityType.ILLUSION_ILLAGER, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421
        );
        m_50993161(EntityType.PANDA, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.PHANTOM, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.RAVAGER, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(EntityType.SHULKER, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210);
        m_50993161(EntityType.TRADER_LLAMA, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_45727004);
        m_50993161(EntityType.VEX, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_49546421);
        m_50993161(
            EntityType.VINDICATION_ILLAGER,
            SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS,
            HeightMap.Type.MOTION_BLOCKING_NO_LEAVES,
            MonsterEntity::m_49546421
        );
        m_50993161(
            EntityType.WANDERING_TRADER, SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_06938210
        );
    }

    @FunctionalInterface
    public interface C_74473130<T extends Entity> {
        boolean m_88644057(EntityType<T> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random);
    }

    static class SpawnConditions {
        private final HeightMap.Type heightMap;
        private final SpawnPlacement.SpawnEnvironment environment;
        private final SpawnPlacement.C_74473130<?> f_52005289;

        public SpawnConditions(HeightMap.Type type, SpawnPlacement.SpawnEnvironment spawnEnvironment, SpawnPlacement.C_74473130<?> c_74473130) {
            this.heightMap = type;
            this.environment = spawnEnvironment;
            this.f_52005289 = c_74473130;
        }
    }

    public enum SpawnEnvironment {
        ON_GROUND,
        IN_WATER,
        NO_RESTRICTIONS;
    }
}

