package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.particle.BarrierParticle__Factory;
import net.minecraft.client.entity.particle.BlockDustParticle__Factory;
import net.minecraft.client.entity.particle.BlockParticle;
import net.minecraft.client.entity.particle.BlockParticle__Factory;
import net.minecraft.client.entity.particle.CloudParticle__Factory;
import net.minecraft.client.entity.particle.CriticalHitParticle__Factory;
import net.minecraft.client.entity.particle.CriticalHitParticle__MagicFactory;
import net.minecraft.client.entity.particle.DepthSuspendParticle__Factory;
import net.minecraft.client.entity.particle.DepthSuspendParticle__HappyFactory;
import net.minecraft.client.entity.particle.EmitterParticle;
import net.minecraft.client.entity.particle.EmotionParticle__AngryFactory;
import net.minecraft.client.entity.particle.EmotionParticle__Factory;
import net.minecraft.client.entity.particle.EnchantingParticle__Factory;
import net.minecraft.client.entity.particle.ExplosionParticle__Factory;
import net.minecraft.client.entity.particle.FireworksParticles__Factory;
import net.minecraft.client.entity.particle.FlameParticle__Factory;
import net.minecraft.client.entity.particle.FootstepParticle__Factory;
import net.minecraft.client.entity.particle.HugeExplosionParticle__Factory;
import net.minecraft.client.entity.particle.ItemParticle__Factory;
import net.minecraft.client.entity.particle.ItemParticle__SlimeBallFactory;
import net.minecraft.client.entity.particle.ItemParticle__SnowballFactory;
import net.minecraft.client.entity.particle.LargeExplosionParticle__Factory;
import net.minecraft.client.entity.particle.LargeSmokeParticle__Factory;
import net.minecraft.client.entity.particle.LavaParticle__Factory;
import net.minecraft.client.entity.particle.LiquidDripParticle__LavaFactory;
import net.minecraft.client.entity.particle.LiquidDripParticle__WaterFactory;
import net.minecraft.client.entity.particle.MobAppearanceParticle__Factory;
import net.minecraft.client.entity.particle.NoteParticle__Factory;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.entity.particle.ParticleFactory;
import net.minecraft.client.entity.particle.PortalParticle__Factory;
import net.minecraft.client.entity.particle.RainSplashParticle__Factory;
import net.minecraft.client.entity.particle.RedstoneParticle__Factory;
import net.minecraft.client.entity.particle.SmokeParticle__Factory;
import net.minecraft.client.entity.particle.SnowShovelParticle__Factory;
import net.minecraft.client.entity.particle.SpellParticle__Factory;
import net.minecraft.client.entity.particle.SpellParticle__InstantFactory;
import net.minecraft.client.entity.particle.SpellParticle__MobAmbientFactory;
import net.minecraft.client.entity.particle.SpellParticle__MobFactory;
import net.minecraft.client.entity.particle.SpellParticle__WitchFactory;
import net.minecraft.client.entity.particle.SuspendedParticle__Factory;
import net.minecraft.client.entity.particle.WakeParticle__Factory;
import net.minecraft.client.entity.particle.WaterBubbleParticle__Factory;
import net.minecraft.client.entity.particle.WaterSplashParticle__Factory;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");
    protected World world;
    private List[][] particles = new List[4][];
    private List emitters = Lists.newArrayList();
    private TextureManager textureManager;
    private Random random = new Random();
    private Map factories = Maps.newHashMap();

    public ParticleManager(World var1, TextureManager var2) {
        this.world = var1;
        this.textureManager = var2;

        for (int var3 = 0; var3 < 4; var3++) {
            this.particles[var3] = new List[2];

            for (int var4 = 0; var4 < 2; var4++) {
                this.particles[var3][var4] = Lists.newArrayList();
            }
        }

        this.registerFactories();
    }

    private void registerFactories() {
        this.register(ParticleType.EXPLOSION_NORMAL.getId(), new ExplosionParticle__Factory());
        this.register(ParticleType.WATER_BUBBLE.getId(), new WaterBubbleParticle__Factory());
        this.register(ParticleType.WATER_SPLASH.getId(), new WaterSplashParticle__Factory());
        this.register(ParticleType.WATER_WAKE.getId(), new WakeParticle__Factory());
        this.register(ParticleType.WATER_DROP.getId(), new RainSplashParticle__Factory());
        this.register(ParticleType.SUSPENDED.getId(), new SuspendedParticle__Factory());
        this.register(ParticleType.SUSPENDED_DEPTH.getId(), new DepthSuspendParticle__Factory());
        this.register(ParticleType.CRIT.getId(), new CriticalHitParticle__Factory());
        this.register(ParticleType.CRIT_MAGIC.getId(), new CriticalHitParticle__MagicFactory());
        this.register(ParticleType.SMOKE_NORMAL.getId(), new SmokeParticle__Factory());
        this.register(ParticleType.SMOKE_LARGE.getId(), new LargeSmokeParticle__Factory());
        this.register(ParticleType.SPELL.getId(), new SpellParticle__Factory());
        this.register(ParticleType.SPELL_INSTANT.getId(), new SpellParticle__InstantFactory());
        this.register(ParticleType.SPELL_MOB.getId(), new SpellParticle__MobFactory());
        this.register(ParticleType.SPELL_MOB_AMBIENT.getId(), new SpellParticle__MobAmbientFactory());
        this.register(ParticleType.SPELL_WITCH.getId(), new SpellParticle__WitchFactory());
        this.register(ParticleType.DRIP_WATER.getId(), new LiquidDripParticle__WaterFactory());
        this.register(ParticleType.DRIP_LAVA.getId(), new LiquidDripParticle__LavaFactory());
        this.register(ParticleType.VILLAGER_ANGRY.getId(), new EmotionParticle__AngryFactory());
        this.register(ParticleType.VILLAGER_HAPPY.getId(), new DepthSuspendParticle__HappyFactory());
        this.register(ParticleType.TOWN_AURA.getId(), new DepthSuspendParticle__Factory());
        this.register(ParticleType.NOTE.getId(), new NoteParticle__Factory());
        this.register(ParticleType.PORTAL.getId(), new PortalParticle__Factory());
        this.register(ParticleType.ENCHANTMENT_TABLE.getId(), new EnchantingParticle__Factory());
        this.register(ParticleType.FLAME.getId(), new FlameParticle__Factory());
        this.register(ParticleType.LAVA.getId(), new LavaParticle__Factory());
        this.register(ParticleType.FOOTSTEP.getId(), new FootstepParticle__Factory());
        this.register(ParticleType.CLOUD.getId(), new CloudParticle__Factory());
        this.register(ParticleType.REDSTONE.getId(), new RedstoneParticle__Factory());
        this.register(ParticleType.SNOWBALL.getId(), new ItemParticle__SnowballFactory());
        this.register(ParticleType.SNOW_SHOVEL.getId(), new SnowShovelParticle__Factory());
        this.register(ParticleType.SLIME.getId(), new ItemParticle__SlimeBallFactory());
        this.register(ParticleType.HEART.getId(), new EmotionParticle__Factory());
        this.register(ParticleType.BARRIER.getId(), new BarrierParticle__Factory());
        this.register(ParticleType.ITEM_CRACK.getId(), new ItemParticle__Factory());
        this.register(ParticleType.BLOCK_CRACK.getId(), new BlockParticle__Factory());
        this.register(ParticleType.BLOCK_DUST.getId(), new BlockDustParticle__Factory());
        this.register(ParticleType.EXPLOSION_HUGE.getId(), new HugeExplosionParticle__Factory());
        this.register(ParticleType.EXPLOSION_LARGE.getId(), new LargeExplosionParticle__Factory());
        this.register(ParticleType.FIREWORKS_SPARK.getId(), new FireworksParticles__Factory());
        this.register(ParticleType.MOB_APPEARANCE.getId(), new MobAppearanceParticle__Factory());
    }

    public void register(int var1, ParticleFactory var2) {
        this.factories.put(var1, var2);
    }

    public void addEmitter(Entity var1, ParticleType var2) {
        this.emitters.add(new EmitterParticle(this.world, var1, var2));
    }

    public Particle addParticle(int var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        ParticleFactory var15 = (ParticleFactory)this.factories.get(var1);
        if (var15 != null) {
            Particle var16 = var15.create(var1, this.world, var2, var4, var6, var8, var10, var12, var14);
            if (var16 != null) {
                this.add(var16);
                return var16;
            }
        }

        return null;
    }

    public void add(Particle var1) {
        int var2 = var1.getAtlasType();
        int var3 = var1.getAlpha() != 1.0F ? 0 : 1;
        if (this.particles[var2][var3].size() >= 4000) {
            this.particles[var2][var3].remove(0);
        }

        this.particles[var2][var3].add(var1);
    }

    public void tick() {
        for (int var1 = 0; var1 < 4; var1++) {
            this.tickParticles(var1);
        }

        ArrayList var4 = Lists.newArrayList();

        for (EmitterParticle var3 : this.emitters) {
            var3.tick();
            if (var3.removed) {
                var4.add(var3);
            }
        }

        this.emitters.removeAll(var4);
    }

    private void tickParticles(int var1) {
        for (int var2 = 0; var2 < 2; var2++) {
            this.tickParticles(this.particles[var1][var2]);
        }
    }

    private void tickParticles(List var1) {
        ArrayList var2 = Lists.newArrayList();

        for (int var3 = 0; var3 < var1.size(); var3++) {
            Particle var4 = (Particle)var1.get(var3);
            this.tickParticle(var4);
            if (var4.removed) {
                var2.add(var4);
            }
        }

        var1.removeAll(var2);
    }

    private void tickParticle(Particle var1) {
        try {
            var1.tick();
        } catch (Throwable var6) {
            CrashReport var3 = CrashReport.of(var6, "Ticking Particle");
            CrashReportCategory var4 = var3.addCategory("Particle being ticked");
            int var5 = var1.getAtlasType();
            var4.add("Particle", new ParticleManager__65390994(this, var1));
            var4.add("Particle Type", new ParticleManager__36396360(this, var5));
            throw new CrashException(var3);
        }
    }

    public void render(Entity var1, float var2) {
        float var3 = Camera.dx();
        float var4 = Camera.dz();
        float var5 = Camera.forwards();
        float var6 = Camera.sideways();
        float var7 = Camera.dy();
        Particle.lerpCameraX = var1.prevX + (var1.x - var1.prevX) * var2;
        Particle.lerpCameraY = var1.prevY + (var1.y - var1.prevY) * var2;
        Particle.lerpCameraZ = var1.prevZ + (var1.z - var1.prevZ) * var2;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.alphaFunc(516, 0.003921569F);

        for (int var8 = 0; var8 < 3; var8++) {
            for (int var9 = 0; var9 < 2; var9++) {
                if (!this.particles[var8][var9].isEmpty()) {
                    switch (var9) {
                        case 0:
                            GlStateManager.depthMask(false);
                            break;
                        case 1:
                            GlStateManager.depthMask(true);
                    }

                    switch (var8) {
                        case 0:
                        default:
                            this.textureManager.bind(PARTICLES_LOCATION);
                            break;
                        case 1:
                            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
                    }

                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    Tesselator var10 = Tesselator.getInstance();
                    BufferBuilder var11 = var10.getBuffer();
                    var11.begin();

                    for (int var12 = 0; var12 < this.particles[var8][var9].size(); var12++) {
                        Particle var13 = (Particle)this.particles[var8][var9].get(var12);
                        var11.brightness(var13.getLightLevel(var2));

                        try {
                            var13.render(var11, var1, var2, var3, var7, var4, var5, var6);
                        } catch (Throwable var18) {
                            CrashReport var15 = CrashReport.of(var18, "Rendering Particle");
                            CrashReportCategory var16 = var15.addCategory("Particle being rendered");
                            int var17 = var8;
                            var16.add("Particle", new ParticleManager__12807494(this, var13));
                            var16.add("Particle Type", new ParticleManager__72565295(this, var17));
                            throw new CrashException(var15);
                        }
                    }

                    var10.end();
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1F);
    }

    public void renderLit(Entity var1, float var2) {
        float var3 = (float) (Math.PI / 180.0);
        float var4 = MathHelper.cos(var1.yaw * (float) (Math.PI / 180.0));
        float var5 = MathHelper.sin(var1.yaw * (float) (Math.PI / 180.0));
        float var6 = -var5 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var7 = var4 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var8 = MathHelper.cos(var1.pitch * (float) (Math.PI / 180.0));

        for (int var9 = 0; var9 < 2; var9++) {
            List var10 = this.particles[3][var9];
            if (!var10.isEmpty()) {
                Tesselator var11 = Tesselator.getInstance();
                BufferBuilder var12 = var11.getBuffer();

                for (int var13 = 0; var13 < var10.size(); var13++) {
                    Particle var14 = (Particle)var10.get(var13);
                    var12.brightness(var14.getLightLevel(var2));
                    var14.render(var12, var1, var2, var4, var8, var5, var6, var7);
                }
            }
        }
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (int var2 = 0; var2 < 4; var2++) {
            for (int var3 = 0; var3 < 2; var3++) {
                this.particles[var2][var3].clear();
            }
        }

        this.emitters.clear();
    }

    public void addBlockMiningParticles(BlockPos var1, BlockState var2) {
        if (var2.getBlock().getMaterial() != Material.AIR) {
            var2 = var2.getBlock().resolveVirtualProperties(var2, this.world, var1);
            byte var3 = 4;

            for (int var4 = 0; var4 < var3; var4++) {
                for (int var5 = 0; var5 < var3; var5++) {
                    for (int var6 = 0; var6 < var3; var6++) {
                        double var7 = var1.getX() + (var4 + 0.5) / var3;
                        double var9 = var1.getY() + (var5 + 0.5) / var3;
                        double var11 = var1.getZ() + (var6 + 0.5) / var3;
                        this.add(
                            new BlockParticle(
                                    this.world, var7, var9, var11, var7 - var1.getX() - 0.5, var9 - var1.getY() - 0.5, var11 - var1.getZ() - 0.5, var2
                                )
                                .init(var1)
                        );
                    }
                }
            }
        }
    }

    public void addBlockMiningParticles(BlockPos var1, Direction var2) {
        BlockState var3 = this.world.getBlockState(var1);
        Block var4 = var3.getBlock();
        if (var4.getRenderType() != -1) {
            int var5 = var1.getX();
            int var6 = var1.getY();
            int var7 = var1.getZ();
            float var8 = 0.1F;
            double var9 = var5 + this.random.nextDouble() * (var4.getMaxX() - var4.getMinX() - var8 * 2.0F) + var8 + var4.getMinX();
            double var11 = var6 + this.random.nextDouble() * (var4.getMaxY() - var4.getMinY() - var8 * 2.0F) + var8 + var4.getMinY();
            double var13 = var7 + this.random.nextDouble() * (var4.getMaxZ() - var4.getMinZ() - var8 * 2.0F) + var8 + var4.getMinZ();
            if (var2 == Direction.DOWN) {
                var11 = var6 + var4.getMinY() - var8;
            }

            if (var2 == Direction.UP) {
                var11 = var6 + var4.getMaxY() + var8;
            }

            if (var2 == Direction.NORTH) {
                var13 = var7 + var4.getMinZ() - var8;
            }

            if (var2 == Direction.SOUTH) {
                var13 = var7 + var4.getMaxZ() + var8;
            }

            if (var2 == Direction.WEST) {
                var9 = var5 + var4.getMinX() - var8;
            }

            if (var2 == Direction.EAST) {
                var9 = var5 + var4.getMaxX() + var8;
            }

            this.add(new BlockParticle(this.world, var9, var11, var13, 0.0, 0.0, 0.0, var3).init(var1).multiplyVelocity(0.2F).multiplySize(0.6F));
        }
    }

    public void setTranslucent(Particle var1) {
        this.changeLayer(var1, 1, 0);
    }

    public void setOpaque(Particle var1) {
        this.changeLayer(var1, 0, 1);
    }

    private void changeLayer(Particle var1, int var2, int var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            if (this.particles[var4][var2].contains(var1)) {
                this.particles[var4][var2].remove(var1);
                this.particles[var4][var3].add(var1);
            }
        }
    }

    public String getDebugInfo() {
        int var1 = 0;

        for (int var2 = 0; var2 < 4; var2++) {
            for (int var3 = 0; var3 < 2; var3++) {
                var1 += this.particles[var2][var3].size();
            }
        }

        return "" + var1;
    }
}

