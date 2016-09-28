package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.particle.BarrierParticle;
import net.minecraft.client.entity.particle.BlockDustParticle;
import net.minecraft.client.entity.particle.BlockParticle;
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
import net.minecraft.client.entity.particle.FootstepParticle;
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
import net.minecraft.client.entity.particle.SnowShovelParticle;
import net.minecraft.client.entity.particle.SpellParticle;
import net.minecraft.client.entity.particle.SpitParticle;
import net.minecraft.client.entity.particle.SuspendedParticle;
import net.minecraft.client.entity.particle.SweepAttackParticle;
import net.minecraft.client.entity.particle.TotemParticle;
import net.minecraft.client.entity.particle.WakeParticle;
import net.minecraft.client.entity.particle.WaterBubbleParticle;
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
import net.minecraft.entity.particle.ParticleType;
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
    private final Map<Integer, ParticleFactory> factories = Maps.newHashMap();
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
        this.register(ParticleType.EXPLOSION_NORMAL.getId(), new ExplosionParticle.Factory());
        this.register(ParticleType.SPIT.getId(), new SpitParticle.Factory());
        this.register(ParticleType.WATER_BUBBLE.getId(), new WaterBubbleParticle.Factory());
        this.register(ParticleType.WATER_SPLASH.getId(), new WaterSplashParticle.Factory());
        this.register(ParticleType.WATER_WAKE.getId(), new WakeParticle.Factory());
        this.register(ParticleType.WATER_DROP.getId(), new RainSplashParticle.Factory());
        this.register(ParticleType.SUSPENDED.getId(), new SuspendedParticle.Factory());
        this.register(ParticleType.SUSPENDED_DEPTH.getId(), new DepthSuspendParticle.Factory());
        this.register(ParticleType.CRIT.getId(), new CriticalHitParticle.Factory());
        this.register(ParticleType.CRIT_MAGIC.getId(), new CriticalHitParticle.MagicFactory());
        this.register(ParticleType.SMOKE_NORMAL.getId(), new SmokeParticle.Factory());
        this.register(ParticleType.SMOKE_LARGE.getId(), new LargeSmokeParticle.Factory());
        this.register(ParticleType.SPELL.getId(), new SpellParticle.Factory());
        this.register(ParticleType.SPELL_INSTANT.getId(), new SpellParticle.InstantFactory());
        this.register(ParticleType.SPELL_MOB.getId(), new SpellParticle.MobFactory());
        this.register(ParticleType.SPELL_MOB_AMBIENT.getId(), new SpellParticle.MobAmbientFactory());
        this.register(ParticleType.SPELL_WITCH.getId(), new SpellParticle.WitchFactory());
        this.register(ParticleType.DRIP_WATER.getId(), new LiquidDripParticle.WaterFactory());
        this.register(ParticleType.DRIP_LAVA.getId(), new LiquidDripParticle.LavaFactory());
        this.register(ParticleType.VILLAGER_ANGRY.getId(), new EmotionParticle.AngryFactory());
        this.register(ParticleType.VILLAGER_HAPPY.getId(), new DepthSuspendParticle.HappyFactory());
        this.register(ParticleType.TOWN_AURA.getId(), new DepthSuspendParticle.Factory());
        this.register(ParticleType.NOTE.getId(), new NoteParticle.Factory());
        this.register(ParticleType.PORTAL.getId(), new PortalParticle.Factory());
        this.register(ParticleType.ENCHANTMENT_TABLE.getId(), new EnchantingParticle.Factory());
        this.register(ParticleType.FLAME.getId(), new FlameParticle.Factory());
        this.register(ParticleType.LAVA.getId(), new LavaParticle.Factory());
        this.register(ParticleType.FOOTSTEP.getId(), new FootstepParticle.Factory());
        this.register(ParticleType.CLOUD.getId(), new CloudParticle.Factory());
        this.register(ParticleType.REDSTONE.getId(), new RedstoneParticle.Factory());
        this.register(ParticleType.FALLING_DUST.getId(), new FallingDustParticle.Factory());
        this.register(ParticleType.SNOWBALL.getId(), new ItemParticle.SnowballFactory());
        this.register(ParticleType.SNOW_SHOVEL.getId(), new SnowShovelParticle.Factory());
        this.register(ParticleType.SLIME.getId(), new ItemParticle.SlimeBallFactory());
        this.register(ParticleType.HEART.getId(), new EmotionParticle.Factory());
        this.register(ParticleType.BARRIER.getId(), new BarrierParticle.Factory());
        this.register(ParticleType.ITEM_CRACK.getId(), new ItemParticle.Factory());
        this.register(ParticleType.BLOCK_CRACK.getId(), new BlockParticle.Factory());
        this.register(ParticleType.BLOCK_DUST.getId(), new BlockDustParticle.Factory());
        this.register(ParticleType.EXPLOSION_HUGE.getId(), new HugeExplosionParticle.Factory());
        this.register(ParticleType.EXPLOSION_LARGE.getId(), new LargeExplosionParticle.Factory());
        this.register(ParticleType.FIREWORKS_SPARK.getId(), new FireworksParticles.Factory());
        this.register(ParticleType.MOB_APPEARANCE.getId(), new MobAppearanceParticle.Factory());
        this.register(ParticleType.DRAGON_BREATH.getId(), new DragonBreathParticle.Factory());
        this.register(ParticleType.END_ROD.getId(), new EndRodParticle.Factory());
        this.register(ParticleType.DAMAGE_INDICATOR.getId(), new CriticalHitParticle.DamageFactory());
        this.register(ParticleType.SWEEP_ATTACK.getId(), new SweepAttackParticle.Factory());
        this.register(ParticleType.TOTEM.getId(), new TotemParticle.Factory());
    }

    public void register(int i, ParticleFactory particleFactory) {
        this.factories.put(i, particleFactory);
    }

    public void addEmitter(Entity entity, ParticleType particleType) {
        this.emitters.add(new EmitterParticle(this.world, entity, particleType));
    }

    public void addEmitter(Entity entity, ParticleType particleType, int i) {
        this.emitters.add(new EmitterParticle(this.world, entity, particleType, i));
    }

    @Nullable
    public Particle addParticle(int i, double d, double e, double f, double g, double h, double j, int... is) {
        ParticleFactory particleFactory = this.factories.get(i);
        if (particleFactory != null) {
            Particle particle = particleFactory.create(i, this.world, d, e, f, g, h, j, is);
            if (particle != null) {
                this.add(particle);
                return particle;
            }
        }

        return null;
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
        this.world.profiler.push(i + "");

        for (int j = 0; j < 2; j++) {
            this.world.profiler.push(j + "");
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
        float g = (float) (Math.PI / 180.0);
        float h = MathHelper.cos(entity.yaw * (float) (Math.PI / 180.0));
        float i = MathHelper.sin(entity.yaw * (float) (Math.PI / 180.0));
        float j = -i * MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0));
        float k = h * MathHelper.sin(entity.pitch * (float) (Math.PI / 180.0));
        float l = MathHelper.cos(entity.pitch * (float) (Math.PI / 180.0));

        for (int m = 0; m < 2; m++) {
            Queue<Particle> queue = this.particles[3][m];
            if (!queue.isEmpty()) {
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();

                for (Particle particle : queue) {
                    particle.render(bufferBuilder, entity, f, h, l, i, j, k);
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
        if (blockState.getMaterial() != Material.AIR) {
            blockState = blockState.resolveVirtualProperties(this.world, blockPos);
            int i = 4;

            for (int j = 0; j < 4; j++) {
                for (int k = 0; k < 4; k++) {
                    for (int l = 0; l < 4; l++) {
                        double d = blockPos.getX() + (j + 0.5) / 4.0;
                        double e = blockPos.getY() + (k + 0.5) / 4.0;
                        double f = blockPos.getZ() + (l + 0.5) / 4.0;
                        this.add(
                            new BlockParticle(this.world, d, e, f, d - blockPos.getX() - 0.5, e - blockPos.getY() - 0.5, f - blockPos.getZ() - 0.5, blockState)
                                .init(blockPos)
                        );
                    }
                }
            }
        }
    }

    public void addBlockMiningParticles(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.world.getBlockState(blockPos);
        if (blockState.getRenderType() != RenderType.INVISIBLE) {
            int i = blockPos.getX();
            int j = blockPos.getY();
            int k = blockPos.getZ();
            float f = 0.1F;
            Box box = blockState.getShape(this.world, blockPos);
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

        return "" + i;
    }
}

