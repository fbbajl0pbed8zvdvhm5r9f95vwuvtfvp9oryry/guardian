package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Random;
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
import net.minecraft.client.entity.particle.WakeParticle;
import net.minecraft.client.entity.particle.WaterBubbleParticle;
import net.minecraft.client.entity.particle.WaterCurrentDownParticle;
import net.minecraft.client.entity.particle.WaterSplashParticle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");
    protected World world;
    private final ArrayDeque<Particle>[][] particles = new ArrayDeque[4][];
    private final Queue<EmitterParticle> emitters = Queues.newArrayDeque();
    private final TextureManager textureManager;
    private final Random random = new Random();
    private final Int2ObjectMap<ParticleFactory<?>> factories = new Int2ObjectOpenHashMap<>();
    private final Queue<Particle> queue = Queues.newArrayDeque();

    public ParticleManager(World world, TextureManager textureManager) {
        this.world = world;
        this.textureManager = textureManager;

        for (int i = 0; i < 4; i++) {
            this.particles[i] = new ArrayDeque[2];

            for (int j = 0; j < 2; j++) {
                this.particles[i][j] = Queues.newArrayDeque();
            }
        }

        this.registerFactories();
    }

    private void registerFactories() {
        this.register(ParticleTypes.AMBIENT_ENTITY_EFFECT, new SpellParticle.MobAmbientFactory());
        this.register(ParticleTypes.ANGRY_VILLAGER, new EmotionParticle.AngryFactory());
        this.register(ParticleTypes.BARRIER, new BarrierParticle.Factory());
        this.register(ParticleTypes.BLOCK, new BlockParticle.Factory());
        this.register(ParticleTypes.BUBBLE, new BubbleParticle.Factory());
        this.register(ParticleTypes.BUBBLE_COLUMN_UP, new BubbleColumnParticle.Factory());
        this.register(ParticleTypes.BUBBLE_POP, new BubblePopParticle.Factory());
        this.register(ParticleTypes.CLOUD, new CloudParticle.Factory());
        this.register(ParticleTypes.CRIT, new CriticalHitParticle.Factory());
        this.register(ParticleTypes.CURRENT_DOWN, new WaterCurrentDownParticle.Factory());
        this.register(ParticleTypes.DAMAGE_INDICATOR, new CriticalHitParticle.DamageFactory());
        this.register(ParticleTypes.DRAGON_BREATH, new DragonBreathParticle.Factory());
        this.register(ParticleTypes.DOLPHIN, new DepthSuspendParticle.DolphinFactory());
        this.register(ParticleTypes.DRIPPING_LAVA, new LiquidDripParticle.LavaFactory());
        this.register(ParticleTypes.DRIPPING_WATER, new LiquidDripParticle.WaterFactory());
        this.register(ParticleTypes.DUST, new RedstoneParticle.Factory());
        this.register(ParticleTypes.EFFECT, new SpellParticle.Factory());
        this.register(ParticleTypes.ELDER_GUARDIAN, new MobAppearanceParticle.Factory());
        this.register(ParticleTypes.ENCHANTED_HIT, new CriticalHitParticle.MagicFactory());
        this.register(ParticleTypes.ENCHANT, new EnchantingParticle.Factory());
        this.register(ParticleTypes.END_ROD, new EndRodParticle.Factory());
        this.register(ParticleTypes.ENTITY_EFFECT, new SpellParticle.MobFactory());
        this.register(ParticleTypes.EXPLOSION_EMITTER, new HugeExplosionParticle.Factory());
        this.register(ParticleTypes.EXPLOSION, new LargeExplosionParticle.Factory());
        this.register(ParticleTypes.FALLING_DUST, new FallingDustParticle.Factory());
        this.register(ParticleTypes.FIREWORK, new FireworksParticles.Factory());
        this.register(ParticleTypes.FISHING, new WakeParticle.Factory());
        this.register(ParticleTypes.FLAME, new FlameParticle.Factory());
        this.register(ParticleTypes.HAPPY_VILLAGER, new DepthSuspendParticle.HappyFactory());
        this.register(ParticleTypes.HEART, new EmotionParticle.Factory());
        this.register(ParticleTypes.INSTANT_EFFECT, new SpellParticle.InstantFactory());
        this.register(ParticleTypes.ITEM, new ItemParticle.Factory());
        this.register(ParticleTypes.ITEM_SLIME, new ItemParticle.SlimeBallFactory());
        this.register(ParticleTypes.ITEM_SNOWBALL, new ItemParticle.SnowballFactory());
        this.register(ParticleTypes.LARGE_SMOKE, new LargeSmokeParticle.Factory());
        this.register(ParticleTypes.LAVA, new LavaParticle.Factory());
        this.register(ParticleTypes.MYCELIUM, new DepthSuspendParticle.Factory());
        this.register(ParticleTypes.NAUTILUS, new EnchantingParticle.NautilusFactory());
        this.register(ParticleTypes.NOTE, new NoteParticle.Factory());
        this.register(ParticleTypes.POOF, new ExplosionParticle.Factory());
        this.register(ParticleTypes.PORTAL, new PortalParticle.Factory());
        this.register(ParticleTypes.RAIN, new RainSplashParticle.Factory());
        this.register(ParticleTypes.SMOKE, new SmokeParticle.Factory());
        this.register(ParticleTypes.SPIT, new SpitParticle.Factory());
        this.register(ParticleTypes.SWEEP_ATTACK, new SweepAttackParticle.Factory());
        this.register(ParticleTypes.TOTEM_OF_UNDYING, new TotemParticle.Factory());
        this.register(ParticleTypes.SQUID_INK, new SquidInkParticle.Factory());
        this.register(ParticleTypes.SUSPENDED, new WaterBubbleParticle.Factory());
        this.register(ParticleTypes.SPLASH, new WaterSplashParticle.Factory());
        this.register(ParticleTypes.WITCH, new SpellParticle.WitchFactory());
    }

    public <T extends ParticleOptions> void register(ParticleType<T> particleType, ParticleFactory<T> particleFactory) {
        this.factories.put(ParticleType.BY_ID.getId(particleType), particleFactory);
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
            .get(ParticleType.BY_ID.getId((ParticleType<? extends ParticleOptions>)particleOptions.getType()));
        return particleFactory == null ? null : particleFactory.create(particleOptions, this.world, d, e, f, g, h, i);
    }

    public void add(Particle particle) {
        this.queue.add(particle);
    }

    public void tick() {
        for (int i = 0; i < 4; i++) {
            this.tickParticles(i);
        }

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

        if (!this.queue.isEmpty()) {
            for (Particle particle = this.queue.poll(); particle != null; particle = this.queue.poll()) {
                int j = particle.getAtlasType();
                int k = particle.hasNoDepth() ? 0 : 1;
                if (this.particles[j][k].size() >= 16384) {
                    this.particles[j][k].removeFirst();
                }

                this.particles[j][k].add(particle);
            }
        }
    }

    private void tickParticles(int i) {
        this.world.profiler.push(String.valueOf(i));

        for (int j = 0; j < 2; j++) {
            this.world.profiler.push(String.valueOf(j));
            this.tickParticles(this.particles[i][j]);
            this.world.profiler.pop();
        }

        this.world.profiler.pop();
    }

    private void tickParticles(Queue<Particle> queue) {
        if (!queue.isEmpty()) {
            Iterator<Particle> iterator = queue.iterator();

            while (iterator.hasNext()) {
                Particle particle = iterator.next();
                this.tickParticle(particle);
                if (!particle.isAlive()) {
                    iterator.remove();
                }
            }
        }
    }

    private void tickParticle(final Particle particle) {
        try {
            particle.tick();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Ticking Particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being ticked");
            final int i = particle.getAtlasType();
            crashReportCategory.add("Particle", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return particle.toString();
                }
            });
            crashReportCategory.add("Particle Type", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    if (i == 0) {
                        return "MISC_TEXTURE";
                    } else if (i == 1) {
                        return "TERRAIN_TEXTURE";
                    } else {
                        return i == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + i;
                    }
                }
            });
            throw new CrashException(crashReport);
        }
    }

    public void render(Entity entity, float f) {
        float g = Camera.dx();
        float h = Camera.dz();
        float i = Camera.forwards();
        float j = Camera.sideways();
        float k = Camera.dy();
        Particle.lerpCameraX = entity.prevX + (entity.x - entity.prevX) * f;
        Particle.lerpCameraY = entity.prevY + (entity.y - entity.prevY) * f;
        Particle.lerpCameraZ = entity.prevZ + (entity.z - entity.prevZ) * f;
        Particle.cameraPos = entity.getRotationVec(f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.alphaFunc(516, 0.003921569F);

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 2; m++) {
                if (!this.particles[l][m].isEmpty()) {
                    switch (m) {
                        case 0:
                            GlStateManager.depthMask(false);
                            break;
                        case 1:
                            GlStateManager.depthMask(true);
                    }

                    switch (l) {
                        case 0:
                        default:
                            this.textureManager.bind(PARTICLES_LOCATION);
                            break;
                        case 1:
                            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
                    }

                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);

                    for (final Particle particle : this.particles[l][m]) {
                        try {
                            particle.render(bufferBuilder, entity, f, g, k, h, i, j);
                        } catch (Throwable throwable) {
                            CrashReport crashReport = CrashReport.of(throwable, "Rendering Particle");
                            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being rendered");
                            final int n = l;
                            crashReportCategory.add("Particle", new CrashReportDetail<String>() {
                                public String call() throws Exception {
                                    return particle.toString();
                                }
                            });
                            crashReportCategory.add("Particle Type", new CrashReportDetail<String>() {
                                public String call() throws Exception {
                                    if (n == 0) {
                                        return "MISC_TEXTURE";
                                    } else if (n == 1) {
                                        return "TERRAIN_TEXTURE";
                                    } else {
                                        return n == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + n;
                                    }
                                }
                            });
                            throw new CrashException(crashReport);
                        }
                    }

                    tesselator.end();
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1F);
    }

    public void renderLit(Entity entity, float f) {
        float g = MathHelper.cos(entity.yaw * (float) (Math.PI / 180.0));
        float h = MathHelper.sin(entity.yaw * (float) (Math.PI / 180.0));
        float i = -h * MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0));
        float j = g * MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0));
        float k = MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0));

        for (int l = 0; l < 2; l++) {
            Queue<Particle> queue = this.particles[3][l];
            if (!queue.isEmpty()) {
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();

                for (Particle particle : queue) {
                    particle.render(bufferBuilder, entity, f, g, k, h, i, j);
                }
            }
        }
    }

    public void setWorld(@Nullable World world) {
        this.world = world;

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
                this.particles[i][j].clear();
            }
        }

        this.emitters.clear();
    }

    public void addBlockMiningParticles(BlockPos blockPos, BlockState blockState) {
        if (!blockState.isAir()) {
            VoxelShape voxelShape = blockState.getShape(this.world, blockPos);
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
            Box box = blockState.getShape(this.world, blockPos).bounds();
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
        int i = 0;

        for (int j = 0; j < 4; j++) {
            for (int k = 0; k < 2; k++) {
                i += this.particles[j][k].size();
            }
        }

        return String.valueOf(i);
    }
}

