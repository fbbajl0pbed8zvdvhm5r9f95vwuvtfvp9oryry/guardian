package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;
import net.minecraft.world.chunk.HeightMap;

public class SpawnPlacement {
    private static final Map<EntityType<?>, SpawnPlacement.SpawnConditions> CONDITIONS = Maps.newHashMap();

    private static void register(EntityType<?> entityType, SpawnPlacement.SpawnEnvironment spawnEnvironment, HeightMap.Type type) {
        register(entityType, spawnEnvironment, type, null);
    }

    private static void register(EntityType<?> entityType, SpawnPlacement.SpawnEnvironment spawnEnvironment, HeightMap.Type type, @Nullable Tag<Block> tag) {
        CONDITIONS.put(entityType, new SpawnPlacement.SpawnConditions(type, spawnEnvironment, tag));
    }

    @Nullable
    public static SpawnPlacement.SpawnEnvironment getEnvironment(EntityType<? extends MobEntity> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? null : spawnConditions.environment;
    }

    public static HeightMap.Type getHeightMap(@Nullable EntityType<? extends MobEntity> entityType) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? HeightMap.Type.MOTION_BLOCKING_NO_LEAVES : spawnConditions.heightMap;
    }

    public static boolean isValidBlock(EntityType<? extends MobEntity> entityType, BlockState blockState) {
        SpawnPlacement.SpawnConditions spawnConditions = CONDITIONS.get(entityType);
        return spawnConditions == null ? false : spawnConditions.validBlocks != null && blockState.is(spawnConditions.validBlocks);
    }

    static {
        register(EntityType.COD, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.DOLPHIN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.DROWNED, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.GUARDIAN, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.PUFFERFISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SALMON, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SQUID, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.TROPICAL_FISH, SpawnPlacement.SpawnEnvironment.IN_WATER, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.OCELOT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, BlockTags.LEAVES);
        register(EntityType.PARROT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING, BlockTags.LEAVES);
        register(EntityType.POLAR_BEAR, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, BlockTags.ICE);
        register(EntityType.BAT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.BLAZE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.CAVE_SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.CHICKEN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.COW, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.CREEPER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.DONKEY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ENDERMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ENDERMITE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ENDER_DRAGON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.GHAST, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.GIANT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.HUSK, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ILLAGER_BEAST, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.LLAMA, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.MAGMA_CUBE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.MOOSHROOM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.MULE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.PIG, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.RABBIT, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SHEEP, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SILVERFISH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SKELETON_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SLIME, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SNOWMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.SPIDER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.STRAY, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.TURTLE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.IRON_GOLEM, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.WITCH, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.WITCHER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.WITHER_SKELETON, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.WOLF, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ZOMBIE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ZOMBIE_HORSE, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ZOMBIE_PIGMAN, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
        register(EntityType.ZOMBIE_VILLAGER, SpawnPlacement.SpawnEnvironment.ON_GROUND, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES);
    }

    static class SpawnConditions {
        private final HeightMap.Type heightMap;
        private final SpawnPlacement.SpawnEnvironment environment;
        @Nullable
        private final Tag<Block> validBlocks;

        public SpawnConditions(HeightMap.Type type, SpawnPlacement.SpawnEnvironment spawnEnvironment, @Nullable Tag<Block> tag) {
            this.heightMap = type;
            this.environment = spawnEnvironment;
            this.validBlocks = tag;
        }
    }

    public enum SpawnEnvironment {
        ON_GROUND,
        IN_WATER;
    }
}

