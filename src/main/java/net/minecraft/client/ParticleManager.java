package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tessellator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.particle.BarrierParticle;
import net.minecraft.client.entity.particle.BlockParticle;
import net.minecraft.client.entity.particle.BubbleColumnParticle;
import net.minecraft.client.entity.particle.BubbleParticle;
import net.minecraft.client.entity.particle.BubblePopParticle;
import net.minecraft.client.entity.particle.CloudParticle;
import net.minecraft.client.entity.particle.CriticalHitParticle;
import net.minecraft.client.entity.particle.DepthSuspendParticle;
import net.minecraft.client.entity.particle.DragonBreathParticle;
import net.minecraft.client.entity.particle.EmitterParticle;
import net.minecraft.client.entity.particle.EmotionParticle;
import net.minecraft.client.entity.particle.EnchantingParticle;
import net.minecraft.client.entity.particle.EndRodParticle;
import net.minecraft.client.entity.particle.ExplosionParticle;
import net.minecraft.client.entity.particle.FallingDustParticle;
import net.minecraft.client.entity.particle.FireworksParticles;
import net.minecraft.client.entity.particle.FlameParticle;
import net.minecraft.client.entity.particle.HugeExplosionParticle;
import net.minecraft.client.entity.particle.ItemParticle;
import net.minecraft.client.entity.particle.LargeExplosionParticle;
import net.minecraft.client.entity.particle.LargeSmokeParticle;
import net.minecraft.client.entity.particle.LavaParticle;
import net.minecraft.client.entity.particle.LiquidDripParticle;
import net.minecraft.client.entity.particle.MobAppearanceParticle;
import net.minecraft.client.entity.particle.NoteParticle;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.entity.particle.ParticleFactory;
import net.minecraft.client.entity.particle.PortalParticle;
import net.minecraft.client.entity.particle.RainSplashParticle;
import net.minecraft.client.entity.particle.RedstoneParticle;
import net.minecraft.client.entity.particle.SmokeParticle;
import net.minecraft.client.entity.particle.SpellParticle;
import net.minecraft.client.entity.particle.SpitParticle;
import net.minecraft.client.entity.particle.SquidInkParticle;
import net.minecraft.client.entity.particle.SweepAttackParticle;
import net.minecraft.client.entity.particle.TotemParticle;
import net.minecraft.client.entity.particle.UnderwaterParticle;
import net.minecraft.client.entity.particle.WakeParticle;
import net.minecraft.client.entity.particle.WaterCurrentDownParticle;
import net.minecraft.client.entity.particle.WaterSplashParticle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_0191314;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_6493950;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ParticleManager implements ResourceReloadListener {
    private static final List<C_2206606> f_8113459 = ImmutableList.of(
        C_2206606.f_7709489, C_2206606.f_2208636, C_2206606.f_4999733, C_2206606.f_0247475, C_2206606.f_5866460
    );
    protected World world;
    private final Map<C_2206606, Queue<Particle>> particles = Maps.newIdentityHashMap();
    private final Queue<EmitterParticle> emitters = Queues.newArrayDeque();
    private final TextureManager textureManager;
    private final Random random = new Random();
    private final Int2ObjectMap<ParticleFactory<?>> factories = new Int2ObjectOpenHashMap<>();
    private final Queue<Particle> queue = Queues.newArrayDeque();
    private final Map<Identifier, ParticleManager.C_5529309> f_4228922 = Maps.newHashMap();
    private final TextureAtlas f_9857394 = new TextureAtlas("textures/particle");

    public ParticleManager(World world, TextureManager textureManager) {
        textureManager.register(TextureAtlas.f_0408333, this.f_9857394);
        this.world = world;
        this.textureManager = textureManager;
        this.registerFactories();
    }

    private void registerFactories() {
        this.m_7971707(ParticleTypes.AMBIENT_ENTITY_EFFECT, SpellParticle.AmbientFactory::new);
        this.m_7971707(ParticleTypes.ANGRY_VILLAGER, EmotionParticle.AngryFactory::new);
        this.register(ParticleTypes.BARRIER, new BarrierParticle.Factory());
        this.register(ParticleTypes.BLOCK, new BlockParticle.Factory());
        this.m_7971707(ParticleTypes.BUBBLE, BubbleParticle.Factory::new);
        this.m_7971707(ParticleTypes.BUBBLE_COLUMN_UP, BubbleColumnParticle.Factory::new);
        this.m_7971707(ParticleTypes.BUBBLE_POP, BubblePopParticle.Factory::new);
        this.m_7971707(ParticleTypes.f_4350464, C_0191314.C_6716143::new);
        this.m_7971707(ParticleTypes.f_6390083, C_0191314.C_5835686::new);
        this.m_7971707(ParticleTypes.CLOUD, CloudParticle.Factory::new);
        this.m_7971707(ParticleTypes.f_9081291, DepthSuspendParticle.C_7791630::new);
        this.m_7971707(ParticleTypes.CRIT, CriticalHitParticle.C_4040728::new);
        this.m_7971707(ParticleTypes.CURRENT_DOWN, WaterCurrentDownParticle.Factory::new);
        this.m_7971707(ParticleTypes.DAMAGE_INDICATOR, CriticalHitParticle.DamageFactory::new);
        this.m_7971707(ParticleTypes.DRAGON_BREATH, DragonBreathParticle.Factory::new);
        this.m_7971707(ParticleTypes.DOLPHIN, DepthSuspendParticle.DolphinFactory::new);
        this.m_7971707(ParticleTypes.DRIPPING_LAVA, LiquidDripParticle.LavaFactory::new);
        this.m_7971707(ParticleTypes.f_6625501, LiquidDripParticle.C_1962217::new);
        this.m_7971707(ParticleTypes.f_1413568, LiquidDripParticle.C_8789889::new);
        this.m_7971707(ParticleTypes.DRIPPING_WATER, LiquidDripParticle.C_2260961::new);
        this.m_7971707(ParticleTypes.f_8162066, LiquidDripParticle.WaterFactory::new);
        this.m_7971707(ParticleTypes.DUST, RedstoneParticle.Factory::new);
        this.m_7971707(ParticleTypes.EFFECT, SpellParticle.InstantEffectFactory::new);
        this.register(ParticleTypes.ELDER_GUARDIAN, new MobAppearanceParticle.Factory());
        this.m_7971707(ParticleTypes.ENCHANTED_HIT, CriticalHitParticle.MagicFactory::new);
        this.m_7971707(ParticleTypes.ENCHANT, EnchantingParticle.Factory::new);
        this.m_7971707(ParticleTypes.END_ROD, EndRodParticle.Factory::new);
        this.m_7971707(ParticleTypes.ENTITY_EFFECT, SpellParticle.EffectFactory::new);
        this.register(ParticleTypes.EXPLOSION_EMITTER, new HugeExplosionParticle.Factory());
        this.m_7971707(ParticleTypes.EXPLOSION, LargeExplosionParticle.Factory::new);
        this.m_7971707(ParticleTypes.FALLING_DUST, FallingDustParticle.Factory::new);
        this.m_7971707(ParticleTypes.FIREWORK, FireworksParticles.Factory::new);
        this.m_7971707(ParticleTypes.FISHING, WakeParticle.Factory::new);
        this.m_7971707(ParticleTypes.FLAME, FlameParticle.Factory::new);
        this.m_7971707(ParticleTypes.f_7844762, FireworksParticles.C_4660324::new);
        this.m_7971707(ParticleTypes.HAPPY_VILLAGER, DepthSuspendParticle.HappyFactory::new);
        this.m_7971707(ParticleTypes.HEART, EmotionParticle.Factory::new);
        this.m_7971707(ParticleTypes.INSTANT_EFFECT, SpellParticle.Factory::new);
        this.register(ParticleTypes.ITEM, new ItemParticle.Factory());
        this.register(ParticleTypes.ITEM_SLIME, new ItemParticle.SlimeBallFactory());
        this.register(ParticleTypes.ITEM_SNOWBALL, new ItemParticle.SnowballFactory());
        this.m_7971707(ParticleTypes.LARGE_SMOKE, LargeSmokeParticle.Factory::new);
        this.m_7971707(ParticleTypes.LAVA, LavaParticle.Factory::new);
        this.m_7971707(ParticleTypes.MYCELIUM, DepthSuspendParticle.Factory::new);
        this.m_7971707(ParticleTypes.NAUTILUS, EnchantingParticle.NautilusFactory::new);
        this.m_7971707(ParticleTypes.NOTE, NoteParticle.Factory::new);
        this.m_7971707(ParticleTypes.POOF, ExplosionParticle.Factory::new);
        this.m_7971707(ParticleTypes.PORTAL, PortalParticle.Factory::new);
        this.m_7971707(ParticleTypes.RAIN, RainSplashParticle.Factory::new);
        this.m_7971707(ParticleTypes.SMOKE, SmokeParticle.Factory::new);
        this.m_7971707(ParticleTypes.f_6323916, CloudParticle.C_5388741::new);
        this.m_7971707(ParticleTypes.SPIT, SpitParticle.Factory::new);
        this.m_7971707(ParticleTypes.SWEEP_ATTACK, SweepAttackParticle.Factory::new);
        this.m_7971707(ParticleTypes.TOTEM_OF_UNDYING, TotemParticle.Factory::new);
        this.m_7971707(ParticleTypes.SQUID_INK, SquidInkParticle.Factory::new);
        this.m_7971707(ParticleTypes.SUSPENDED, UnderwaterParticle.Factory::new);
        this.m_7971707(ParticleTypes.SPLASH, WaterSplashParticle.Factory::new);
        this.m_7971707(ParticleTypes.WITCH, SpellParticle.WitchFactory::new);
    }

    private <T extends ParticleOptions> void register(ParticleType<T> particleType, ParticleFactory<T> particleFactory) {
        this.factories.put(Registry.PARTICLE_TYPE.getId(particleType), particleFactory);
    }

    private <T extends ParticleOptions> void m_7971707(ParticleType<T> particleType, ParticleManager.C_7517929<T> c_7517929) {
        ParticleManager.C_5529309 c_5529309 = new ParticleManager.C_5529309();
        this.f_4228922.put(Registry.PARTICLE_TYPE.getKey(particleType), c_5529309);
        this.factories.put(Registry.PARTICLE_TYPE.getId(particleType), c_7517929.create(c_5529309));
    }

    @Override
    public CompletableFuture<Void> m_2814469(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        Map<Identifier, List<Identifier>> map = Maps.newConcurrentMap();
        CompletableFuture<?>[] completableFutures = Registry.PARTICLE_TYPE
            .keySet()
            .stream()
            .map(identifier -> CompletableFuture.runAsync(() -> this.m_2368352(resourceManager, identifier, map), executor))
            .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(completableFutures)
            .thenApplyAsync(void_ -> {
                c_5142493.start();
                c_5142493.push("stitching");
                Set<Identifier> set = map.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
                TextureAtlas.C_5897828 c_5897828 = this.f_9857394.m_7090936(resourceManager, set, c_5142493);
                c_5142493.pop();
                c_5142493.stop();
                return c_5897828;
            }, executor)
            .thenCompose(c_4125937::m_1060725)
            .thenAcceptAsync(
                c_5897828 -> {
                    c_51424932.start();
                    c_51424932.push("upload");
                    this.f_9857394.m_3299210(c_5897828);
                    c_51424932.swap("bindSpriteSets");
                    TextureAtlasSprite textureAtlasSprite = this.f_9857394.getSprite(MissingTextureAtlasSprite.getLocation());
                    map.forEach(
                        (identifier, list) -> {
                            ImmutableList<TextureAtlasSprite> immutableList = list.isEmpty()
                                ? ImmutableList.of(textureAtlasSprite)
                                : list.stream().map(this.f_9857394::getSprite).collect(ImmutableList.toImmutableList());
                            this.f_4228922.get(identifier).m_5503881(immutableList);
                        }
                    );
                    c_51424932.pop();
                    c_51424932.stop();
                },
                executor2
            );
    }

    public void m_4343355() {
        this.f_9857394.clear();
    }

    private void m_2368352(ResourceManager resourceManager, Identifier identifier, Map<Identifier, List<Identifier>> map) {
        Identifier identifier2 = new Identifier(identifier.getNamespace(), "particles/" + identifier.getPath() + ".json");

        try (
            Resource resource = resourceManager.getResource(identifier2);
            Reader reader = new InputStreamReader(resource.asStream(), Charsets.UTF_8);
        ) {
            C_6493950 c_6493950 = C_6493950.m_9558484(JsonUtils.getJsonObject(reader));
            List<Identifier> list = c_6493950.m_0431285();
            boolean bl = this.f_4228922.containsKey(identifier);
            if (list == null) {
                if (bl) {
                    throw new IllegalStateException("Missing texture list for particle " + identifier);
                }
            } else {
                if (!bl) {
                    throw new IllegalStateException("Redundant texture list for particle " + identifier);
                }

                map.put(identifier, list);
            }
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load description for particle " + identifier, iOException);
        }
    }

    public void addEmitter(Entity entity, ParticleOptions particleOptions) {
        this.emitters.add(new EmitterParticle(this.world, entity, particleOptions));
    }

    public void addEmitter(Entity entity, ParticleOptions particleOptions, int i) {
        this.emitters.add(new EmitterParticle(this.world, entity, particleOptions, i));
    }

    @Nullable
    public Particle addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        Particle particle = this.createParticle(particleOptions, d, e, f, g, h, i);
        if (particle != null) {
            this.add(particle);
            return particle;
        } else {
            return null;
        }
    }

    @Nullable
    private <T extends ParticleOptions> Particle createParticle(T particleOptions, double d, double e, double f, double g, double h, double i) {
        ParticleFactory<T> particleFactory = (ParticleFactory<T>)this.factories
            .get(Registry.PARTICLE_TYPE.getId((ParticleType<? extends ParticleOptions>)particleOptions.getType()));
        return particleFactory == null ? null : particleFactory.create(particleOptions, this.world, d, e, f, g, h, i);
    }

    public void add(Particle particle) {
        this.queue.add(particle);
    }

    public void tick() {
        this.particles.forEach((c_2206606, queue) -> {
            this.world.m_6826177().push(c_2206606.toString());
            this.tickParticles(queue);
            this.world.m_6826177().pop();
        });
        if (!this.emitters.isEmpty()) {
            List<EmitterParticle> list = Lists.newArrayList();

            for (EmitterParticle emitterParticle : this.emitters) {
                emitterParticle.tick();
                if (!emitterParticle.isAlive()) {
                    list.add(emitterParticle);
                }
            }

            this.emitters.removeAll(list);
        }

        Particle particle;
        if (!this.queue.isEmpty()) {
            while ((particle = this.queue.poll()) != null) {
                this.particles.computeIfAbsent(particle.m_7185001(), c_2206606 -> EvictingQueue.create(16384)).add(particle);
            }
        }
    }

    private void tickParticles(Collection<Particle> collection) {
        if (!collection.isEmpty()) {
            Iterator<Particle> iterator = collection.iterator();

            while (iterator.hasNext()) {
                Particle particle = iterator.next();
                this.tickParticle(particle);
                if (!particle.isAlive()) {
                    iterator.remove();
                }
            }
        }
    }

    private void tickParticle(Particle particle) {
        try {
            particle.tick();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Ticking Particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being ticked");
            crashReportCategory.add("Particle", particle::toString);
            crashReportCategory.add("Particle Type", particle.m_7185001()::toString);
            throw new CrashException(crashReport);
        }
    }

    public void render(Camera camera, float f) {
        float g = MathHelper.cos(camera.m_9688554() * (float) (Math.PI / 180.0));
        float h = MathHelper.sin(camera.m_9688554() * (float) (Math.PI / 180.0));
        float i = -h * MathHelper.sin(camera.m_8023207() * (float) (Math.PI / 180.0));
        float j = g * MathHelper.sin(camera.m_8023207() * (float) (Math.PI / 180.0));
        float k = MathHelper.cos(camera.m_8023207() * (float) (Math.PI / 180.0));
        Particle.lerpCameraX = camera.m_0477329().x;
        Particle.lerpCameraY = camera.m_0477329().y;
        Particle.lerpCameraZ = camera.m_0477329().z;

        for (C_2206606 c_2206606 : f_8113459) {
            Iterable<Particle> iterable = this.particles.get(c_2206606);
            if (iterable != null) {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                c_2206606.m_1263040(bufferBuilder, this.textureManager);

                for (Particle particle : iterable) {
                    try {
                        particle.render(bufferBuilder, camera, f, g, k, h, i, j);
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Rendering Particle");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being rendered");
                        crashReportCategory.add("Particle", particle::toString);
                        crashReportCategory.add("Particle Type", c_2206606::toString);
                        throw new CrashException(crashReport);
                    }
                }

                c_2206606.m_0239953(tessellator);
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1F);
    }

    public void setWorld(@Nullable World world) {
        this.world = world;
        this.particles.clear();
        this.emitters.clear();
    }

    public void addBlockMiningParticles(BlockPos blockPos, BlockState blockState) {
        if (!blockState.isAir()) {
            VoxelShape voxelShape = blockState.m_7006476(this.world, blockPos);
            double d = 0.25;
            voxelShape.forEachBox(
                (dx, e, f, g, h, i) -> {
                    double j = Math.min(1.0, g - dx);
                    double k = Math.min(1.0, h - e);
                    double l = Math.min(1.0, i - f);
                    int m = Math.max(2, MathHelper.ceil(j / 0.25));
                    int n = Math.max(2, MathHelper.ceil(k / 0.25));
                    int o = Math.max(2, MathHelper.ceil(l / 0.25));

                    for (int p = 0; p < m; p++) {
                        for (int q = 0; q < n; q++) {
                            for (int r = 0; r < o; r++) {
                                double s = (p + 0.5) / m;
                                double t = (q + 0.5) / n;
                                double u = (r + 0.5) / o;
                                double v = s * j + dx;
                                double w = t * k + e;
                                double x = u * l + f;
                                this.add(
                                    new BlockParticle(
                                            this.world, blockPos.getX() + v, blockPos.getY() + w, blockPos.getZ() + x, s - 0.5, t - 0.5, u - 0.5, blockState
                                        )
                                        .init(blockPos)
                                );
                            }
                        }
                    }
                }
            );
        }
    }

    public void addBlockMiningParticles(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.world.getBlockState(blockPos);
        if (blockState.getRenderType() != RenderType.INVISIBLE) {
            int i = blockPos.getX();
            int j = blockPos.getY();
            int k = blockPos.getZ();
            float f = 0.1F;
            Box box = blockState.m_7006476(this.world, blockPos).bounds();
            double d = i + this.random.nextDouble() * (box.maxX - box.minX - 0.2F) + 0.1F + box.minX;
            double e = j + this.random.nextDouble() * (box.maxY - box.minY - 0.2F) + 0.1F + box.minY;
            double g = k + this.random.nextDouble() * (box.maxZ - box.minZ - 0.2F) + 0.1F + box.minZ;
            if (direction == Direction.DOWN) {
                e = j + box.minY - 0.1F;
            }

            if (direction == Direction.UP) {
                e = j + box.maxY + 0.1F;
            }

            if (direction == Direction.NORTH) {
                g = k + box.minZ - 0.1F;
            }

            if (direction == Direction.SOUTH) {
                g = k + box.maxZ + 0.1F;
            }

            if (direction == Direction.WEST) {
                d = i + box.minX - 0.1F;
            }

            if (direction == Direction.EAST) {
                d = i + box.maxX + 0.1F;
            }

            this.add(new BlockParticle(this.world, d, e, g, 0.0, 0.0, 0.0, blockState).init(blockPos).multiplyVelocity(0.2F).multiplySize(0.6F));
        }
    }

    public String getDebugInfo() {
        return String.valueOf(this.particles.values().stream().mapToInt(Collection::size).sum());
    }

    @Environment(EnvType.CLIENT)
    class C_5529309 implements C_9875924 {
        private List<TextureAtlasSprite> f_6148917;

        private C_5529309() {
        }

        @Override
        public TextureAtlasSprite m_1741368(int i, int j) {
            return this.f_6148917.get(i * (this.f_6148917.size() - 1) / j);
        }

        @Override
        public TextureAtlasSprite m_1473339(Random random) {
            return this.f_6148917.get(random.nextInt(this.f_6148917.size()));
        }

        public void m_5503881(List<TextureAtlasSprite> list) {
            this.f_6148917 = ImmutableList.copyOf(list);
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface C_7517929<T extends ParticleOptions> {
        ParticleFactory<T> create(C_9875924 c_9875924);
    }
}

