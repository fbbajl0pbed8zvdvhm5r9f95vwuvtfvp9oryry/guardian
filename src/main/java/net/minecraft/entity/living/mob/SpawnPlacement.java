package net.minecraft.entity.living.mob;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.EntityType;

public class SpawnPlacement {
    private static final Map<EntityType<?>, MobEntity.SpawnEnvironment> ENVIRONMENTS = Maps.newHashMap();

    public static MobEntity.SpawnEnvironment getEnvironment(EntityType<? extends MobEntity> entityType) {
        return ENVIRONMENTS.get(entityType);
    }

    static {
        ENVIRONMENTS.put(EntityType.BAT, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.BLAZE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.CAVE_SPIDER, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.CHICKEN, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.COD, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.COW, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.CREEPER, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.DOLPHIN, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.DONKEY, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.DROWNED, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.ENDER_DRAGON, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ENDERMAN, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ENDERMITE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.GHAST, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.GIANT, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.GUARDIAN, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.HORSE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.HUSK, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.LLAMA, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.MAGMA_CUBE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.MOOSHROOM, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.MULE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.OCELOT, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.PARROT, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.PIG, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.POLAR_BEAR, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.PUFFERFISH, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.TROPICAL_FISH, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.RABBIT, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SALMON, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.SHEEP, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SILVERFISH, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SKELETON_HORSE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SKELETON, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SLIME, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SNOWMAN, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SPIDER, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.SQUID, MobEntity.SpawnEnvironment.IN_WATER);
        ENVIRONMENTS.put(EntityType.STRAY, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.TURTLE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.IRON_GOLEM, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.VILLAGER, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.WITCH, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.WITCHER, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.WITHER_SKELETON, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.WOLF, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ZOMBIE_HORSE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ZOMBIE, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ZOMBIE_PIGMAN, MobEntity.SpawnEnvironment.ON_GROUND);
        ENVIRONMENTS.put(EntityType.ZOMBIE_VILLAGER, MobEntity.SpawnEnvironment.ON_GROUND);
    }
}

