package net.minecraft.client;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tessellator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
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
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_13134743;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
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
    private static final List<C_47379217> f_57447231 = ImmutableList.of(
        C_47379217.f_94587091, C_47379217.f_61215766, C_47379217.f_99474980, C_47379217.f_98102352, C_47379217.f_59267516
    );
    protected World world;
    private final Map<C_47379217, Queue<Particle>> particles = Maps.newIdentityHashMap();
    private final Queue<EmitterParticle> emitters = Queues.newArrayDeque();
    private final TextureManager textureManager;
    private final Random random = new Random();
    private final Int2ObjectMap<ParticleFactory<?>> factories = new Int2ObjectOpenHashMap<>();
    private final Queue<Particle> queue = Queues.newArrayDeque();
    private final TextureAtlas f_08469373;
    private final Set<Identifier> f_33545706 = Sets.newHashSet();

    private C_89347655 m_37363071(Collection<Identifier> collection) {
        if (collection.size() <= 1) {
            Iterator<Identifier> iterator = collection.iterator();
            final Identifier identifier = iterator.hasNext() ? iterator.next() : MissingTextureAtlasSprite.getLocation();
            return new C_89347655() {
                @Override
                public TextureAtlasSprite m_26337173(int i, int j) {
                    return ParticleManager.this.f_08469373.getSprite(identifier);
                }

                @Override
                public TextureAtlasSprite m_62884343(Random random) {
                    return ParticleManager.this.f_08469373.getSprite(identifier);
                }
            };
        } else {
            final List<Identifier> list = ImmutableList.copyOf(collection);
            return new C_89347655() {
                @Override
                public TextureAtlasSprite m_26337173(int i, int j) {
                    Identifier identifier = list.get(i * (list.size() - 1) / j);
                    return ParticleManager.this.f_08469373.getSprite(identifier);
                }

                @Override
                public TextureAtlasSprite m_62884343(Random random) {
                    Identifier identifier = list.get(random.nextInt(list.size()));
                    return ParticleManager.this.f_08469373.getSprite(identifier);
                }
            };
        }
    }

    public ParticleManager(World world, TextureManager textureManager) {
        this.world = world;
        this.textureManager = textureManager;
        this.f_08469373 = new TextureAtlas("textures/particle");
        textureManager.register(TextureAtlas.f_04249339, this.f_08469373);
        this.registerFactories(collection -> {
            this.f_33545706.addAll(collection);
            return this.m_37363071(collection);
        });
    }

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<TextureAtlas.C_59162852>supplyAsync(() -> {
            c_74621486.start();
            c_74621486.push("particle_stitching");
            TextureAtlas.C_59162852 c_59162852 = this.f_08469373.m_29655603(resourceManager, this.f_33545706, c_74621486);
            c_74621486.pop();
            c_74621486.stop();
            return c_59162852;
        }, executor).thenCompose(c_61012229::m_66684198).thenAcceptAsync(c_59162852 -> {
            c_746214862.start();
            c_746214862.push("particle_upload");
            this.f_08469373.m_70235832(c_59162852);
            c_746214862.pop();
            c_746214862.stop();
        }, executor2);
    }

    private void registerFactories(C_82176092 c_82176092) {
        this.register(ParticleTypes.AMBIENT_ENTITY_EFFECT, new SpellParticle.AmbientFactory(c_82176092));
        this.register(ParticleTypes.ANGRY_VILLAGER, new EmotionParticle.AngryFactory(c_82176092));
        this.register(ParticleTypes.BARRIER, new BarrierParticle.Factory());
        this.register(ParticleTypes.BLOCK, new BlockParticle.Factory());
        this.register(ParticleTypes.BUBBLE, new BubbleParticle.Factory(c_82176092));
        this.register(ParticleTypes.BUBBLE_COLUMN_UP, new BubbleColumnParticle.Factory(c_82176092));
        this.register(ParticleTypes.BUBBLE_POP, new BubblePopParticle.Factory(c_82176092));
        this.register(ParticleTypes.CAMPFIRE_COSY_SMOKE, new C_13134743.C_95757717(c_82176092));
        this.register(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, new C_13134743.C_53270990(c_82176092));
        this.register(ParticleTypes.CLOUD, new CloudParticle.Factory(c_82176092));
        this.register(ParticleTypes.COMPOSTER, new DepthSuspendParticle.C_71497934(c_82176092));
        this.register(ParticleTypes.CRIT, new CriticalHitParticle.Factory(c_82176092));
        this.register(ParticleTypes.CURRENT_DOWN, new WaterCurrentDownParticle.Factory(c_82176092));
        this.register(ParticleTypes.DAMAGE_INDICATOR, new CriticalHitParticle.DamageFactory(c_82176092));
        this.register(ParticleTypes.DRAGON_BREATH, new DragonBreathParticle.Factory(c_82176092));
        this.register(ParticleTypes.DOLPHIN, new DepthSuspendParticle.DolphinFactory(c_82176092));
        this.register(ParticleTypes.DRIPPING_LAVA, new LiquidDripParticle.LavaFactory(c_82176092));
        this.register(ParticleTypes.DRIPPING_WATER, new LiquidDripParticle.WaterFactory(c_82176092));
        this.register(ParticleTypes.DUST, new RedstoneParticle.Factory(c_82176092));
        this.register(ParticleTypes.EFFECT, new SpellParticle.Factory(c_82176092));
        this.register(ParticleTypes.ELDER_GUARDIAN, new MobAppearanceParticle.Factory());
        this.register(ParticleTypes.ENCHANTED_HIT, new CriticalHitParticle.MagicFactory(c_82176092));
        this.register(ParticleTypes.ENCHANT, new EnchantingParticle.NautilusFactory(c_82176092));
        this.register(ParticleTypes.END_ROD, new EndRodParticle.Factory(c_82176092));
        this.register(ParticleTypes.ENTITY_EFFECT, new SpellParticle.EffectFactory(c_82176092));
        this.register(ParticleTypes.EXPLOSION_EMITTER, new HugeExplosionParticle.Factory());
        this.register(ParticleTypes.EXPLOSION, new LargeExplosionParticle.Factory(c_82176092));
        this.register(ParticleTypes.FALLING_DUST, new FallingDustParticle.Factory(c_82176092));
        this.register(ParticleTypes.FIREWORK, new FireworksParticles.Factory(c_82176092));
        this.register(ParticleTypes.FISHING, new WakeParticle.Factory(c_82176092));
        this.register(ParticleTypes.FLAME, new FlameParticle.Factory(c_82176092));
        this.register(ParticleTypes.FLASH, new FireworksParticles.C_24635875(c_82176092));
        this.register(ParticleTypes.HAPPY_VILLAGER, new DepthSuspendParticle.HappyFactory(c_82176092));
        this.register(ParticleTypes.HEART, new EmotionParticle.Factory(c_82176092));
        this.register(ParticleTypes.INSTANT_EFFECT, new SpellParticle.InstantEffectFactory(c_82176092));
        this.register(ParticleTypes.ITEM, new ItemParticle.Factory());
        this.register(ParticleTypes.ITEM_SLIME, new ItemParticle.SlimeBallFactory());
        this.register(ParticleTypes.ITEM_SNOWBALL, new ItemParticle.SnowballFactory());
        this.register(ParticleTypes.LARGE_SMOKE, new LargeSmokeParticle.Factory(c_82176092));
        this.register(ParticleTypes.LAVA, new LavaParticle.Factory(c_82176092));
        this.register(ParticleTypes.MYCELIUM, new DepthSuspendParticle.Factory(c_82176092));
        this.register(ParticleTypes.NAUTILUS, new EnchantingParticle.Factory(c_82176092));
        this.register(ParticleTypes.NOTE, new NoteParticle.Factory(c_82176092));
        this.register(ParticleTypes.POOF, new ExplosionParticle.Factory(c_82176092));
        this.register(ParticleTypes.PORTAL, new PortalParticle.Factory(c_82176092));
        this.register(ParticleTypes.RAIN, new RainSplashParticle.Factory(c_82176092));
        this.register(ParticleTypes.SMOKE, new SmokeParticle.Factory(c_82176092));
        this.register(ParticleTypes.SNEEZE, new CloudParticle.C_76890541(c_82176092));
        this.register(ParticleTypes.SPIT, new SpitParticle.Factory(c_82176092));
        this.register(ParticleTypes.SWEEP_ATTACK, new SweepAttackParticle.Factory(c_82176092));
        this.register(ParticleTypes.TOTEM_OF_UNDYING, new TotemParticle.Factory(c_82176092));
        this.register(ParticleTypes.SQUID_INK, new SquidInkParticle.Factory(c_82176092));
        this.register(ParticleTypes.SUSPENDED, new UnderwaterParticle.Factory(c_82176092));
        this.register(ParticleTypes.SPLASH, new WaterSplashParticle.Factory(c_82176092));
        this.register(ParticleTypes.WITCH, new SpellParticle.WitchFactory(c_82176092));
    }

    public <T extends ParticleOptions> void register(ParticleType<T> particleType, ParticleFactory<T> particleFactory) {
        this.factories.put(Registry.PARTICLE_TYPE.getId(particleType), particleFactory);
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
        this.particles.forEach((c_47379217, queue) -> {
            this.world.m_29372137().push(c_47379217.toString());
            this.tickParticles(queue);
            this.world.m_29372137().pop();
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
                this.particles.computeIfAbsent(particle.m_14529142(), c_47379217 -> EvictingQueue.create(16384)).add(particle);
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
            crashReportCategory.add("Particle Type", particle.m_14529142()::toString);
            throw new CrashException(crashReport);
        }
    }

    public void render(Entity entity, float f) {
        float g = Camera.dx();
        float h = Camera.dz();
        float i = Camera.forwards();
        float j = Camera.sideways();
        float k = Camera.dy();
        Particle.lerpCameraX = MathHelper.m_23874002(f, entity.prevX, entity.x);
        Particle.lerpCameraY = MathHelper.m_23874002(f, entity.prevY, entity.y);
        Particle.lerpCameraZ = MathHelper.m_23874002(f, entity.prevZ, entity.z);
        Particle.cameraPos = entity.getRotationVec(f);

        for (C_47379217 c_47379217 : f_57447231) {
            Iterable<Particle> iterable = this.particles.get(c_47379217);
            if (iterable != null) {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                c_47379217.m_62952671(bufferBuilder, this.textureManager);

                for (Particle particle : iterable) {
                    try {
                        particle.render(bufferBuilder, entity, f, g, k, h, i, j);
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Rendering Particle");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being rendered");
                        crashReportCategory.add("Particle", particle::toString);
                        crashReportCategory.add("Particle Type", c_47379217::toString);
                        throw new CrashException(crashReport);
                    }
                }

                c_47379217.m_29053860(tessellator);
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
            VoxelShape voxelShape = blockState.m_61086433(this.world, blockPos);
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
            Box box = blockState.m_61086433(this.world, blockPos).bounds();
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
}

