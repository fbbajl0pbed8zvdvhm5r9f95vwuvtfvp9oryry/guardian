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
import net.minecraft.unmapped.C_3981729;
import net.minecraft.unmapped.C_4118253;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;

public class SpawnPlacement {
    private static final Map<EntityType<?>, SpawnPlacement.SpawnConditions> CONDITIONS = Maps.newHashMap();

    private static <T extends MobEntity> void m_0633723(
        EntityType<T> entityType, SpawnPlacement.SpawnEnvironment spawnEnvironment, HeightMap.Type type, SpawnPlacement.C_2332750<T> c_2332750
    ) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.put(entityType, new SpawnPlacement.SpawnConditions(type, spawnEnvironment, c_2332750));
        if (spawnConditions != null) {
            throw new IllegalStateException("Duplicate registration for type " + Registry.ENTITY_TYPE.getKey(entityType));
        }
    }

    public static SpawnPlacement.SpawnEnvironment getEnvironment(EntityType<?> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? SpawnPlacement.SpawnEnvironment.f_7952837 : spawnConditions.environment;
    }

    public static HeightMap.Type getHeightMap(@Nullable EntityType<?> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? HeightMap.Type.MOTION_BLOCKING_NO_LEAVES : spawnConditions.heightMap;
    }

    public static <T extends Entity> boolean m_8832163(EntityType<T> entityType, WorldAccess worldAccess, C_6558498 c_6558498, BlockPos blockPos, Random random) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null || spawnConditions.f_2294897.test(entityType, worldAccess, c_6558498, blockPos, random);
    }

    static {
        m_0633723(EntityType.COD, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_6386079);
        m_0633723(EntityType.DOLPHIN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, DolphinEntity::m_3452078);
        m_0633723(EntityType.DROWNED, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, DrownedEntity::m_7518489);
        m_0633723(EntityType.GUARDIAN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GuardianEntity::m_4420983);
        m_0633723(EntityType.PUFFERFISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_6386079);
        m_0633723(EntityType.SALMON, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_6386079);
        m_0633723(EntityType.SQUID, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SquidEntity::m_2750675);
        m_0633723(EntityType.TROPICAL_FISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, FishEntity::m_6386079);
        m_0633723(EntityType.BAT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, BatEntity::m_6046092);
        m_0633723(EntityType.BLAZE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_9077110);
        m_0633723(EntityType.CAVE_SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.CHICKEN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.COW, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.CREEPER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.DONKEY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.ENDERMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.ENDERMITE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndermiteEntity::m_1422592);
        m_0633723(EntityType.ENDER_DRAGON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.GHAST, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GhastEntity::m_7990073);
        m_0633723(EntityType.GIANT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.HUSK, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, HuskEntity::m_9368477);
        m_0633723(EntityType.IRON_GOLEM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.LLAMA, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.MAGMA_CUBE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MagmaCubeEntity::m_9897887);
        m_0633723(EntityType.MOOSHROOM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MooshroomEntity::m_1290915);
        m_0633723(EntityType.MULE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.OCELOT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, C_3981729::m_7081038);
        m_0633723(EntityType.PARROT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, ParrotEntity::m_0634578);
        m_0633723(EntityType.PIG, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.f_8352723, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, C_4118253::m_5289930);
        m_0633723(EntityType.POLAR_BEAR, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, PolarBearEntity::m_1224599);
        m_0633723(EntityType.RABBIT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, RabbitEntity::m_5482014);
        m_0633723(EntityType.SHEEP, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.SILVERFISH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SilverfishEntity::m_6452397);
        m_0633723(EntityType.SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.SKELETON_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.SLIME, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, SlimeEntity::m_9416597);
        m_0633723(EntityType.SNOWMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.STRAY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, StrayEntity::m_2045391);
        m_0633723(EntityType.TURTLE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, TurtleEntity::m_5952009);
        m_0633723(EntityType.VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.WITCH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.WITCHER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.WITHER_SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.WOLF, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.ZOMBIE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.ZOMBIE_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.ZOMBIE_PIGMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, ZombiePigmanEntity::m_4714342);
        m_0633723(EntityType.ZOMBIE_VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.f_1035284, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.ELDER_GUARDIAN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, GuardianEntity::m_4420983);
        m_0633723(EntityType.EVOCATION_ILLAGER, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.f_5152503, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.ILLUSION_ILLAGER, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.f_2876185, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.PHANTOM, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.f_1709052, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.SHULKER, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
        m_0633723(EntityType.f_2060672, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, AnimalEntity::m_8490700);
        m_0633723(EntityType.VEX, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.VINDICATION_ILLAGER, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MonsterEntity::m_0041776);
        m_0633723(EntityType.f_8836400, SpawnPlacement.SpawnEnvironment.f_7952837, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::m_2372403);
    }

    @FunctionalInterface
    public interface C_2332750<T extends Entity> {
        boolean test(EntityType<T> entityType, WorldAccess worldAccess, C_6558498 c_6558498, BlockPos blockPos, Random random);
    }

    static class SpawnConditions {
        private final HeightMap.Type heightMap;
        private final SpawnPlacement.SpawnEnvironment environment;
        private final SpawnPlacement.C_2332750<?> f_2294897;

        public SpawnConditions(HeightMap.Type type, SpawnPlacement.SpawnEnvironment spawnEnvironment, SpawnPlacement.C_2332750<?> c_2332750) {
            this.heightMap = type;
            this.environment = spawnEnvironment;
            this.f_2294897 = c_2332750;
        }
    }

    public enum SpawnEnvironment {
        ON_GROUND,
        IN_WATER,
        f_7952837;
    }
}

