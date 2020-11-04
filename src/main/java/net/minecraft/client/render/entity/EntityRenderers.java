package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5617;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class EntityRenderers {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<EntityType<?>, class_5617<?>> field_27768 = Maps.newHashMap();
    private static final Map<String, class_5617<AbstractClientPlayerEntity>> field_27769 = ImmutableMap.of(
        "default", lvt0 -> new PlayerEntityRenderer(lvt0, false), "slim", lvt0 -> new PlayerEntityRenderer(lvt0, true)
    );

    private static <T extends Entity> void register(EntityType<? extends T> type, class_5617<T> lvt1) {
        field_27768.put(type, lvt1);
    }

    public static Map<EntityType<?>, EntityRenderer<?>> method_32176(class_5617.class_5618 lvt0) {
        Builder<EntityType<?>, EntityRenderer<?>> builder = ImmutableMap.builder();
        field_27768.forEach((entityType, lvt3) -> {
            try {
                builder.put((EntityType<?>)entityType, lvt3.create(lvt0));
            } catch (Exception exception) {
                throw new IllegalArgumentException("Failed to create model for " + Registry.ENTITY_TYPE.getId((EntityType<?>)entityType), exception);
            }
        });
        return builder.build();
    }

    public static Map<String, EntityRenderer<? extends PlayerEntity>> method_32177(class_5617.class_5618 lvt0) {
        Builder<String, EntityRenderer<? extends PlayerEntity>> builder = ImmutableMap.builder();
        field_27769.forEach((string, lvt3) -> {
            try {
                builder.put(string, lvt3.create(lvt0));
            } catch (Exception exception) {
                throw new IllegalArgumentException("Failed to create player model for " + string, exception);
            }
        });
        return builder.build();
    }

    public static boolean method_32172() {
        boolean bl = true;

        for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
            if (entityType != EntityType.PLAYER && !field_27768.containsKey(entityType)) {
                LOGGER.warn("No renderer registered for {}", Registry.ENTITY_TYPE.getId(entityType));
                bl = false;
            }
        }

        return !bl;
    }

    static {
        register(EntityType.AREA_EFFECT_CLOUD, AreaEffectCloudEntityRenderer::new);
        register(EntityType.ARMOR_STAND, ArmorStandEntityRenderer::new);
        register(EntityType.ARROW, ArrowEntityRenderer::new);
        register(EntityType.BAT, BatEntityRenderer::new);
        register(EntityType.BEE, BeeEntityRenderer::new);
        register(EntityType.BLAZE, BlazeEntityRenderer::new);
        register(EntityType.BOAT, BoatEntityRenderer::new);
        register(EntityType.CAT, CatEntityRenderer::new);
        register(EntityType.CAVE_SPIDER, CaveSpiderEntityRenderer::new);
        register(EntityType.CHEST_MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.CHEST_MINECART));
        register(EntityType.CHICKEN, ChickenEntityRenderer::new);
        register(EntityType.COD, CodEntityRenderer::new);
        register(EntityType.COMMAND_BLOCK_MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.COMMAND_BLOCK_MINECART));
        register(EntityType.COW, CowEntityRenderer::new);
        register(EntityType.CREEPER, CreeperEntityRenderer::new);
        register(EntityType.DOLPHIN, DolphinEntityRenderer::new);
        register(EntityType.DONKEY, lvt0 -> new DonkeyEntityRenderer<>(lvt0, 0.87F, EntityModelLayers.DONKEY));
        register(EntityType.DRAGON_FIREBALL, DragonFireballEntityRenderer::new);
        register(EntityType.DROWNED, DrownedEntityRenderer::new);
        register(EntityType.EGG, FlyingItemEntityRenderer::new);
        register(EntityType.ELDER_GUARDIAN, ElderGuardianEntityRenderer::new);
        register(EntityType.ENDERMAN, EndermanEntityRenderer::new);
        register(EntityType.ENDERMITE, EndermiteEntityRenderer::new);
        register(EntityType.ENDER_DRAGON, EnderDragonEntityRenderer::new);
        register(EntityType.ENDER_PEARL, FlyingItemEntityRenderer::new);
        register(EntityType.END_CRYSTAL, EndCrystalEntityRenderer::new);
        register(EntityType.EVOKER, EvokerEntityRenderer::new);
        register(EntityType.EVOKER_FANGS, EvokerFangsEntityRenderer::new);
        register(EntityType.EXPERIENCE_BOTTLE, FlyingItemEntityRenderer::new);
        register(EntityType.EXPERIENCE_ORB, ExperienceOrbEntityRenderer::new);
        register(EntityType.EYE_OF_ENDER, lvt0 -> new FlyingItemEntityRenderer<>(lvt0, 1.0F, true));
        register(EntityType.FALLING_BLOCK, FallingBlockEntityRenderer::new);
        register(EntityType.FIREBALL, lvt0 -> new FlyingItemEntityRenderer<>(lvt0, 3.0F, true));
        register(EntityType.FIREWORK_ROCKET, FireworkEntityRenderer::new);
        register(EntityType.FISHING_BOBBER, FishingBobberEntityRenderer::new);
        register(EntityType.FOX, FoxEntityRenderer::new);
        register(EntityType.FURNACE_MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.FURNACE_MINECART));
        register(EntityType.GHAST, GhastEntityRenderer::new);
        register(EntityType.GIANT, lvt0 -> new GiantEntityRenderer(lvt0, 6.0F));
        register(EntityType.GUARDIAN, GuardianEntityRenderer::new);
        register(EntityType.HOGLIN, HoglinEntityRenderer::new);
        register(EntityType.HOPPER_MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.HOPPER_MINECART));
        register(EntityType.HORSE, HorseEntityRenderer::new);
        register(EntityType.HUSK, HuskEntityRenderer::new);
        register(EntityType.ILLUSIONER, IllusionerEntityRenderer::new);
        register(EntityType.IRON_GOLEM, IronGolemEntityRenderer::new);
        register(EntityType.ITEM, ItemEntityRenderer::new);
        register(EntityType.ITEM_FRAME, ItemFrameEntityRenderer::new);
        register(EntityType.LEASH_KNOT, LeashKnotEntityRenderer::new);
        register(EntityType.LIGHTNING_BOLT, LightningEntityRenderer::new);
        register(EntityType.LLAMA, lvt0 -> new LlamaEntityRenderer(lvt0, EntityModelLayers.LLAMA));
        register(EntityType.LLAMA_SPIT, LlamaSpitEntityRenderer::new);
        register(EntityType.MAGMA_CUBE, MagmaCubeEntityRenderer::new);
        register(EntityType.MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.MINECART));
        register(EntityType.MOOSHROOM, MooshroomEntityRenderer::new);
        register(EntityType.MULE, lvt0 -> new DonkeyEntityRenderer<>(lvt0, 0.92F, EntityModelLayers.MULE));
        register(EntityType.OCELOT, OcelotEntityRenderer::new);
        register(EntityType.PAINTING, PaintingEntityRenderer::new);
        register(EntityType.PANDA, PandaEntityRenderer::new);
        register(EntityType.PARROT, ParrotEntityRenderer::new);
        register(EntityType.PHANTOM, PhantomEntityRenderer::new);
        register(EntityType.PIG, PigEntityRenderer::new);
        register(
            EntityType.PIGLIN,
            lvt0 -> new PiglinEntityRenderer(lvt0, EntityModelLayers.PIGLIN, EntityModelLayers.PIGLIN_INNER_ARMOR, EntityModelLayers.PIGLIN_OUTER_ARMOR, false)
        );
        register(
            EntityType.PIGLIN_BRUTE,
            lvt0 -> new PiglinEntityRenderer(
                lvt0, EntityModelLayers.PIGLIN_BRUTE, EntityModelLayers.PIGLIN_BRUTE_INNER_ARMOR, EntityModelLayers.PIGLIN_BRUTE_OUTER_ARMOR, false
            )
        );
        register(EntityType.PILLAGER, PillagerEntityRenderer::new);
        register(EntityType.POLAR_BEAR, PolarBearEntityRenderer::new);
        register(EntityType.POTION, FlyingItemEntityRenderer::new);
        register(EntityType.PUFFERFISH, PufferfishEntityRenderer::new);
        register(EntityType.RABBIT, RabbitEntityRenderer::new);
        register(EntityType.RAVAGER, RavagerEntityRenderer::new);
        register(EntityType.SALMON, SalmonEntityRenderer::new);
        register(EntityType.SHEEP, SheepEntityRenderer::new);
        register(EntityType.SHULKER, ShulkerEntityRenderer::new);
        register(EntityType.SHULKER_BULLET, ShulkerBulletEntityRenderer::new);
        register(EntityType.SILVERFISH, SilverfishEntityRenderer::new);
        register(EntityType.SKELETON, SkeletonEntityRenderer::new);
        register(EntityType.SKELETON_HORSE, lvt0 -> new ZombieHorseEntityRenderer(lvt0, EntityModelLayers.SKELETON_HORSE));
        register(EntityType.SLIME, SlimeEntityRenderer::new);
        register(EntityType.SMALL_FIREBALL, lvt0 -> new FlyingItemEntityRenderer<>(lvt0, 0.75F, true));
        register(EntityType.SNOWBALL, FlyingItemEntityRenderer::new);
        register(EntityType.SNOW_GOLEM, SnowGolemEntityRenderer::new);
        register(EntityType.SPAWNER_MINECART, lvt0 -> new MinecartEntityRenderer<>(lvt0, EntityModelLayers.SPAWNER_MINECART));
        register(EntityType.SPECTRAL_ARROW, SpectralArrowEntityRenderer::new);
        register(EntityType.SPIDER, SpiderEntityRenderer::new);
        register(EntityType.SQUID, SquidEntityRenderer::new);
        register(EntityType.STRAY, StrayEntityRenderer::new);
        register(EntityType.STRIDER, StriderEntityRenderer::new);
        register(EntityType.TNT, TntEntityRenderer::new);
        register(EntityType.TNT_MINECART, TntMinecartEntityRenderer::new);
        register(EntityType.TRADER_LLAMA, lvt0 -> new LlamaEntityRenderer(lvt0, EntityModelLayers.TRADER_LLAMA));
        register(EntityType.TRIDENT, TridentEntityRenderer::new);
        register(EntityType.TROPICAL_FISH, TropicalFishEntityRenderer::new);
        register(EntityType.TURTLE, TurtleEntityRenderer::new);
        register(EntityType.VEX, VexEntityRenderer::new);
        register(EntityType.VILLAGER, VillagerEntityRenderer::new);
        register(EntityType.VINDICATOR, VindicatorEntityRenderer::new);
        register(EntityType.WANDERING_TRADER, WanderingTraderEntityRenderer::new);
        register(EntityType.WITCH, WitchEntityRenderer::new);
        register(EntityType.WITHER, WitherEntityRenderer::new);
        register(EntityType.WITHER_SKELETON, WitherSkeletonEntityRenderer::new);
        register(EntityType.WITHER_SKULL, WitherSkullEntityRenderer::new);
        register(EntityType.WOLF, WolfEntityRenderer::new);
        register(EntityType.ZOGLIN, ZoglinEntityRenderer::new);
        register(EntityType.ZOMBIE, ZombieEntityRenderer::new);
        register(EntityType.ZOMBIE_HORSE, lvt0 -> new ZombieHorseEntityRenderer(lvt0, EntityModelLayers.ZOMBIE_HORSE));
        register(EntityType.ZOMBIE_VILLAGER, ZombieVillagerEntityRenderer::new);
        register(
            EntityType.ZOMBIFIED_PIGLIN,
            lvt0 -> new PiglinEntityRenderer(
                lvt0, EntityModelLayers.ZOMBIFIED_PIGLIN, EntityModelLayers.ZOMBIFIED_PIGLIN_INNER_ARMOR, EntityModelLayers.ZOMBIFIED_PIGLIN_OUTER_ARMOR, true
            )
        );
    }
}

