package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.AshParticle;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.particle.BlockFallingDustParticle;
import net.minecraft.client.particle.BlockLeakParticle;
import net.minecraft.client.particle.BlockMarkerParticle;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.CloudParticle;
import net.minecraft.client.particle.ConnectionParticle;
import net.minecraft.client.particle.CrackParticle;
import net.minecraft.client.particle.CurrentDownParticle;
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.DragonBreathParticle;
import net.minecraft.client.particle.DustColorTransitionParticle;
import net.minecraft.client.particle.DustPlumeParticle;
import net.minecraft.client.particle.EmotionParticle;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.client.particle.ExplosionEmitterParticle;
import net.minecraft.client.particle.ExplosionLargeParticle;
import net.minecraft.client.particle.ExplosionSmokeParticle;
import net.minecraft.client.particle.FireSmokeParticle;
import net.minecraft.client.particle.FireflyParticle;
import net.minecraft.client.particle.FireworksSparkParticle;
import net.minecraft.client.particle.FishingParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.GlowParticle;
import net.minecraft.client.particle.GustEmitterParticle;
import net.minecraft.client.particle.GustParticle;
import net.minecraft.client.particle.LargeFireSmokeParticle;
import net.minecraft.client.particle.LavaEmberParticle;
import net.minecraft.client.particle.LeavesParticle;
import net.minecraft.client.particle.NoteParticle;
import net.minecraft.client.particle.OminousSpawningParticle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureData;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.RainSplashParticle;
import net.minecraft.client.particle.RedDustParticle;
import net.minecraft.client.particle.ReversePortalParticle;
import net.minecraft.client.particle.SculkChargeParticle;
import net.minecraft.client.particle.SculkChargePopParticle;
import net.minecraft.client.particle.ShriekParticle;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.particle.SoulParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SpitParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.particle.SquidInkParticle;
import net.minecraft.client.particle.SuspendParticle;
import net.minecraft.client.particle.SweepAttackParticle;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.client.particle.TrailParticle;
import net.minecraft.client.particle.TrialSpawnerDetectionParticle;
import net.minecraft.client.particle.VibrationParticle;
import net.minecraft.client.particle.WaterBubbleParticle;
import net.minecraft.client.particle.WaterSplashParticle;
import net.minecraft.client.particle.WaterSuspendParticle;
import net.minecraft.client.particle.WhiteAshParticle;
import net.minecraft.client.particle.WhiteSmokeParticle;
import net.minecraft.client.texture.AtlasManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteLoader;
import net.minecraft.client.texture.atlas.Atlases;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.Util;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class class_11939 implements ResourceReloader {
    private static final Logger field_62625 = LogUtils.getLogger();
    private static final ResourceFinder field_62626 = ResourceFinder.json("particles");
    private final Map<Identifier, class_11939.SimpleSpriteProvider> field_62627 = Maps.newHashMap();
    private final Int2ObjectMap<ParticleFactory<?>> field_62628 = new Int2ObjectOpenHashMap<>();
    @Nullable
    private Runnable field_62629;

    public class_11939() {
        this.method_74302();
    }

    public void method_74296(Runnable runnable) {
        this.field_62629 = runnable;
    }

    private void method_74302() {
        this.method_74301(ParticleTypes.ANGRY_VILLAGER, EmotionParticle.AngryVillagerFactory::new);
        this.method_74300(ParticleTypes.BLOCK_MARKER, new BlockMarkerParticle.Factory());
        this.method_74300(ParticleTypes.BLOCK, new BlockDustParticle.Factory());
        this.method_74301(ParticleTypes.BUBBLE, WaterBubbleParticle.Factory::new);
        this.method_74301(ParticleTypes.BUBBLE_COLUMN_UP, BubbleColumnUpParticle.Factory::new);
        this.method_74301(ParticleTypes.BUBBLE_POP, BubblePopParticle.Factory::new);
        this.method_74301(ParticleTypes.CAMPFIRE_COSY_SMOKE, CampfireSmokeParticle.CosySmokeFactory::new);
        this.method_74301(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, CampfireSmokeParticle.SignalSmokeFactory::new);
        this.method_74301(ParticleTypes.CLOUD, CloudParticle.CloudFactory::new);
        this.method_74301(ParticleTypes.COMPOSTER, SuspendParticle.Factory::new);
        this.method_74301(ParticleTypes.COPPER_FIRE_FLAME, FlameParticle.Factory::new);
        this.method_74301(ParticleTypes.CRIT, DamageParticle.Factory::new);
        this.method_74301(ParticleTypes.CURRENT_DOWN, CurrentDownParticle.Factory::new);
        this.method_74301(ParticleTypes.DAMAGE_INDICATOR, DamageParticle.DefaultFactory::new);
        this.method_74301(ParticleTypes.DRAGON_BREATH, DragonBreathParticle.Factory::new);
        this.method_74301(ParticleTypes.DOLPHIN, SuspendParticle.DolphinFactory::new);
        this.method_74301(ParticleTypes.DRIPPING_LAVA, BlockLeakParticle.class_11921::new);
        this.method_74301(ParticleTypes.FALLING_LAVA, BlockLeakParticle.class_11920::new);
        this.method_74301(ParticleTypes.LANDING_LAVA, BlockLeakParticle.class_11922::new);
        this.method_74301(ParticleTypes.DRIPPING_WATER, BlockLeakParticle.class_11929::new);
        this.method_74301(ParticleTypes.FALLING_WATER, BlockLeakParticle.class_11928::new);
        this.method_74301(ParticleTypes.DUST, RedDustParticle.Factory::new);
        this.method_74301(ParticleTypes.DUST_COLOR_TRANSITION, DustColorTransitionParticle.Factory::new);
        this.method_74301(ParticleTypes.EFFECT, SpellParticle.InstantFactory::new);
        this.method_74300(ParticleTypes.ELDER_GUARDIAN, new class_11930.Factory());
        this.method_74301(ParticleTypes.ENCHANTED_HIT, DamageParticle.EnchantedHitFactory::new);
        this.method_74301(ParticleTypes.ENCHANT, ConnectionParticle.EnchantFactory::new);
        this.method_74301(ParticleTypes.END_ROD, EndRodParticle.Factory::new);
        this.method_74301(ParticleTypes.ENTITY_EFFECT, SpellParticle.EntityFactory::new);
        this.method_74300(ParticleTypes.EXPLOSION_EMITTER, new ExplosionEmitterParticle.Factory());
        this.method_74301(ParticleTypes.EXPLOSION, ExplosionLargeParticle.Factory::new);
        this.method_74301(ParticleTypes.SONIC_BOOM, SonicBoomParticle.Factory::new);
        this.method_74301(ParticleTypes.FALLING_DUST, BlockFallingDustParticle.Factory::new);
        this.method_74301(ParticleTypes.GUST, GustParticle.Factory::new);
        this.method_74301(ParticleTypes.SMALL_GUST, GustParticle.SmallGustFactory::new);
        this.method_74300(ParticleTypes.GUST_EMITTER_LARGE, new GustEmitterParticle.Factory(3.0, 7, 0));
        this.method_74300(ParticleTypes.GUST_EMITTER_SMALL, new GustEmitterParticle.Factory(1.0, 3, 2));
        this.method_74301(ParticleTypes.FIREWORK, FireworksSparkParticle.ExplosionFactory::new);
        this.method_74301(ParticleTypes.FISHING, FishingParticle.Factory::new);
        this.method_74301(ParticleTypes.FLAME, FlameParticle.Factory::new);
        this.method_74301(ParticleTypes.INFESTED, SpellParticle.DefaultFactory::new);
        this.method_74301(ParticleTypes.SCULK_SOUL, SoulParticle.SculkSoulFactory::new);
        this.method_74301(ParticleTypes.SCULK_CHARGE, SculkChargeParticle.Factory::new);
        this.method_74301(ParticleTypes.SCULK_CHARGE_POP, SculkChargePopParticle.Factory::new);
        this.method_74301(ParticleTypes.SOUL, SoulParticle.Factory::new);
        this.method_74301(ParticleTypes.SOUL_FIRE_FLAME, FlameParticle.Factory::new);
        this.method_74301(ParticleTypes.FLASH, FireworksSparkParticle.FlashFactory::new);
        this.method_74301(ParticleTypes.HAPPY_VILLAGER, SuspendParticle.HappyVillagerFactory::new);
        this.method_74301(ParticleTypes.HEART, EmotionParticle.HeartFactory::new);
        this.method_74301(ParticleTypes.INSTANT_EFFECT, SpellParticle.InstantFactory::new);
        this.method_74300(ParticleTypes.ITEM, new CrackParticle.ItemFactory());
        this.method_74300(ParticleTypes.ITEM_SLIME, new CrackParticle.SlimeballFactory());
        this.method_74300(ParticleTypes.ITEM_COBWEB, new CrackParticle.CobwebFactory());
        this.method_74300(ParticleTypes.ITEM_SNOWBALL, new CrackParticle.SnowballFactory());
        this.method_74301(ParticleTypes.LARGE_SMOKE, LargeFireSmokeParticle.Factory::new);
        this.method_74301(ParticleTypes.LAVA, LavaEmberParticle.Factory::new);
        this.method_74301(ParticleTypes.MYCELIUM, SuspendParticle.MyceliumFactory::new);
        this.method_74301(ParticleTypes.NAUTILUS, ConnectionParticle.NautilusFactory::new);
        this.method_74301(ParticleTypes.NOTE, NoteParticle.Factory::new);
        this.method_74301(ParticleTypes.POOF, ExplosionSmokeParticle.Factory::new);
        this.method_74301(ParticleTypes.PORTAL, PortalParticle.Factory::new);
        this.method_74301(ParticleTypes.RAIN, RainSplashParticle.Factory::new);
        this.method_74301(ParticleTypes.SMOKE, FireSmokeParticle.Factory::new);
        this.method_74301(ParticleTypes.WHITE_SMOKE, WhiteSmokeParticle.Factory::new);
        this.method_74301(ParticleTypes.SNEEZE, CloudParticle.SneezeFactory::new);
        this.method_74301(ParticleTypes.SNOWFLAKE, SnowflakeParticle.Factory::new);
        this.method_74301(ParticleTypes.SPIT, SpitParticle.Factory::new);
        this.method_74301(ParticleTypes.SWEEP_ATTACK, SweepAttackParticle.Factory::new);
        this.method_74301(ParticleTypes.TOTEM_OF_UNDYING, TotemParticle.Factory::new);
        this.method_74301(ParticleTypes.SQUID_INK, SquidInkParticle.Factory::new);
        this.method_74301(ParticleTypes.UNDERWATER, WaterSuspendParticle.UnderwaterFactory::new);
        this.method_74301(ParticleTypes.SPLASH, WaterSplashParticle.SplashFactory::new);
        this.method_74301(ParticleTypes.WITCH, SpellParticle.WitchFactory::new);
        this.method_74301(ParticleTypes.DRIPPING_HONEY, BlockLeakParticle.class_11918::new);
        this.method_74301(ParticleTypes.FALLING_HONEY, BlockLeakParticle.class_11917::new);
        this.method_74301(ParticleTypes.LANDING_HONEY, BlockLeakParticle.class_11919::new);
        this.method_74301(ParticleTypes.FALLING_NECTAR, BlockLeakParticle.class_11923::new);
        this.method_74301(ParticleTypes.FALLING_SPORE_BLOSSOM, BlockLeakParticle.class_11927::new);
        this.method_74301(ParticleTypes.SPORE_BLOSSOM_AIR, WaterSuspendParticle.SporeBlossomAirFactory::new);
        this.method_74301(ParticleTypes.ASH, AshParticle.Factory::new);
        this.method_74301(ParticleTypes.CRIMSON_SPORE, WaterSuspendParticle.CrimsonSporeFactory::new);
        this.method_74301(ParticleTypes.WARPED_SPORE, WaterSuspendParticle.WarpedSporeFactory::new);
        this.method_74301(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, BlockLeakParticle.class_11925::new);
        this.method_74301(ParticleTypes.FALLING_OBSIDIAN_TEAR, BlockLeakParticle.class_11924::new);
        this.method_74301(ParticleTypes.LANDING_OBSIDIAN_TEAR, BlockLeakParticle.class_11926::new);
        this.method_74301(ParticleTypes.REVERSE_PORTAL, ReversePortalParticle.Factory::new);
        this.method_74301(ParticleTypes.WHITE_ASH, WhiteAshParticle.Factory::new);
        this.method_74301(ParticleTypes.SMALL_FLAME, FlameParticle.SmallFactory::new);
        this.method_74301(ParticleTypes.DRIPPING_DRIPSTONE_WATER, BlockLeakParticle.class_11916::new);
        this.method_74301(ParticleTypes.FALLING_DRIPSTONE_WATER, BlockLeakParticle.class_11915::new);
        this.method_74301(ParticleTypes.CHERRY_LEAVES, LeavesParticle.CherryLeavesFactory::new);
        this.method_74301(ParticleTypes.PALE_OAK_LEAVES, LeavesParticle.PaleOakLeavesFactory::new);
        this.method_74301(ParticleTypes.TINTED_LEAVES, LeavesParticle.TintedLeavesFactory::new);
        this.method_74301(ParticleTypes.DRIPPING_DRIPSTONE_LAVA, BlockLeakParticle.class_11914::new);
        this.method_74301(ParticleTypes.FALLING_DRIPSTONE_LAVA, BlockLeakParticle.class_11913::new);
        this.method_74301(ParticleTypes.VIBRATION, VibrationParticle.Factory::new);
        this.method_74301(ParticleTypes.TRAIL, TrailParticle.Factory::new);
        this.method_74301(ParticleTypes.GLOW_SQUID_INK, SquidInkParticle.GlowSquidInkFactory::new);
        this.method_74301(ParticleTypes.GLOW, GlowParticle.GlowFactory::new);
        this.method_74301(ParticleTypes.WAX_ON, GlowParticle.WaxOnFactory::new);
        this.method_74301(ParticleTypes.WAX_OFF, GlowParticle.WaxOffFactory::new);
        this.method_74301(ParticleTypes.ELECTRIC_SPARK, GlowParticle.ElectricSparkFactory::new);
        this.method_74301(ParticleTypes.SCRAPE, GlowParticle.ScrapeFactory::new);
        this.method_74301(ParticleTypes.SHRIEK, ShriekParticle.Factory::new);
        this.method_74301(ParticleTypes.EGG_CRACK, SuspendParticle.EggCrackFactory::new);
        this.method_74301(ParticleTypes.DUST_PLUME, DustPlumeParticle.Factory::new);
        this.method_74301(ParticleTypes.TRIAL_SPAWNER_DETECTION, TrialSpawnerDetectionParticle.Factory::new);
        this.method_74301(ParticleTypes.TRIAL_SPAWNER_DETECTION_OMINOUS, TrialSpawnerDetectionParticle.Factory::new);
        this.method_74301(ParticleTypes.VAULT_CONNECTION, ConnectionParticle.VaultConnectionFactory::new);
        this.method_74300(ParticleTypes.DUST_PILLAR, new BlockDustParticle.DustPillarFactory());
        this.method_74301(ParticleTypes.RAID_OMEN, SpellParticle.DefaultFactory::new);
        this.method_74301(ParticleTypes.TRIAL_OMEN, SpellParticle.DefaultFactory::new);
        this.method_74301(ParticleTypes.OMINOUS_SPAWNING, OminousSpawningParticle.Factory::new);
        this.method_74300(ParticleTypes.BLOCK_CRUMBLE, new BlockDustParticle.CrumbleFactory());
        this.method_74301(ParticleTypes.FIREFLY, FireflyParticle.Factory::new);
    }

    private <T extends ParticleEffect> void method_74300(ParticleType<T> particleType, ParticleFactory<T> particleFactory) {
        this.field_62628.put(Registries.PARTICLE_TYPE.getRawId(particleType), particleFactory);
    }

    private <T extends ParticleEffect> void method_74301(ParticleType<T> particleType, class_11939.SpriteAwareFactory<T> spriteAwareFactory) {
        class_11939.SimpleSpriteProvider simpleSpriteProvider = new class_11939.SimpleSpriteProvider();
        this.field_62627.put(Registries.PARTICLE_TYPE.getId(particleType), simpleSpriteProvider);
        this.field_62628.put(Registries.PARTICLE_TYPE.getRawId(particleType), spriteAwareFactory.create(simpleSpriteProvider));
    }

    @Override
    public CompletableFuture<Void> reload(
        ResourceReloader.Store store, Executor prepareExecutor, ResourceReloader.Synchronizer reloadSynchronizer, Executor applyExecutor
    ) {
        ResourceManager resourceManager = store.getResourceManager();

        @Environment(EnvType.CLIENT)
        record ReloadResult(Identifier id, Optional<List<Identifier>> sprites) {
        }

        CompletableFuture<List<ReloadResult>> completableFuture = CompletableFuture.<Map<Identifier, Resource>>supplyAsync(
                () -> field_62626.findResources(resourceManager), prepareExecutor
            )
            .thenCompose(map -> {
                List<CompletableFuture<ReloadResult>> list = new ArrayList<>(map.size());
                map.forEach((identifier, resource) -> {
                    Identifier identifier2 = field_62626.toResourceId(identifier);
                    list.add(CompletableFuture.supplyAsync(() -> new ReloadResult(identifier2, this.method_74293(identifier2, resource)), prepareExecutor));
                });
                return Util.combineSafe(list);
            });
        CompletableFuture<SpriteLoader.StitchResult> completableFuture2 = store.getOrThrow(AtlasManager.stitchKey).getPreparations(Atlases.PARTICLES);
        return CompletableFuture.allOf(completableFuture, completableFuture2).thenCompose(reloadSynchronizer::whenPrepared).thenAcceptAsync(void_ -> {
            if (this.field_62629 != null) {
                this.field_62629.run();
            }

            Profiler profiler = Profilers.get();
            profiler.push("upload");
            SpriteLoader.StitchResult stitchResult = completableFuture2.join();
            profiler.swap("bindSpriteSets");
            Set<Identifier> set = new HashSet<>();
            Sprite sprite = stitchResult.missing();
            completableFuture.join().forEach(reloadResult -> {
                Optional<List<Identifier>> optional = reloadResult.sprites();
                if (!optional.isEmpty()) {
                    List<Sprite> list = new ArrayList<>();

                    for (Identifier identifier : optional.get()) {
                        Sprite sprite2 = stitchResult.getSprite(identifier);
                        if (sprite2 == null) {
                            set.add(identifier);
                            list.add(sprite);
                        } else {
                            list.add(sprite2);
                        }
                    }

                    if (list.isEmpty()) {
                        list.add(sprite);
                    }

                    this.field_62627.get(reloadResult.id()).setSprites(list);
                }
            });
            if (!set.isEmpty()) {
                field_62625.warn("Missing particle sprites: {}", set.stream().sorted().map(Identifier::toString).collect(Collectors.joining(",")));
            }

            profiler.pop();
        }, applyExecutor);
    }

    private Optional<List<Identifier>> method_74293(Identifier identifier, Resource resource) {
        if (!this.field_62627.containsKey(identifier)) {
            field_62625.debug("Redundant texture list for particle: {}", identifier);
            return Optional.empty();
        }

        try (Reader reader = resource.getReader()) {
            ParticleTextureData particleTextureData = ParticleTextureData.load(JsonHelper.deserialize(reader));
            return Optional.of(particleTextureData.getTextureList());
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load description for particle " + identifier, iOException);
        }
    }

    public Int2ObjectMap<ParticleFactory<?>> method_74292() {
        return this.field_62628;
    }

    @Environment(EnvType.CLIENT)
    static class SimpleSpriteProvider implements SpriteProvider {
        private List<Sprite> sprites;

        @Override
        public Sprite getSprite(int age, int maxAge) {
            return this.sprites.get(age * (this.sprites.size() - 1) / maxAge);
        }

        @Override
        public Sprite getSprite(Random random) {
            return this.sprites.get(random.nextInt(this.sprites.size()));
        }

        @Override
        public Sprite method_74304() {
            return this.sprites.getFirst();
        }

        public void setSprites(List<Sprite> sprites) {
            this.sprites = ImmutableList.copyOf(sprites);
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface SpriteAwareFactory<T extends ParticleEffect> {
        ParticleFactory<T> create(SpriteProvider spriteProvider);
    }
}

