package net.minecraft.client.particle;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2348;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2351;
import net.minecraft.class_2352;
import net.minecraft.class_2353;
import net.minecraft.class_2354;
import net.minecraft.class_2355;
import net.minecraft.class_2356;
import net.minecraft.class_2357;
import net.minecraft.class_2358;
import net.minecraft.class_2360;
import net.minecraft.class_2361;
import net.minecraft.class_2362;
import net.minecraft.class_2363;
import net.minecraft.class_2364;
import net.minecraft.class_2365;
import net.minecraft.class_2366;
import net.minecraft.class_2367;
import net.minecraft.class_2368;
import net.minecraft.class_2370;
import net.minecraft.class_2371;
import net.minecraft.class_2373;
import net.minecraft.class_2374;
import net.minecraft.class_2375;
import net.minecraft.class_2376;
import net.minecraft.class_2377;
import net.minecraft.class_2378;
import net.minecraft.class_2379;
import net.minecraft.class_2380;
import net.minecraft.class_2381;
import net.minecraft.class_2382;
import net.minecraft.class_2383;
import net.minecraft.class_2384;
import net.minecraft.class_2385;
import net.minecraft.class_2386;
import net.minecraft.class_2387;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2391;
import net.minecraft.class_4770;
import net.minecraft.class_4771;
import net.minecraft.class_4772;
import net.minecraft.class_4773;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLE_TEXTURE = new Identifier("textures/particle/particles.png");
    protected World world;
    private List[][] particles = new List[4][];
    private List newEmitterParticles = Lists.newArrayList();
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

        this.registerDefaultFactories();
    }

    private void registerDefaultFactories() {
        this.registerFactory(ParticleType.EXPLOSION.getId(), new class_2358());
        this.registerFactory(ParticleType.BUBBLE.getId(), new class_2352());
        this.registerFactory(ParticleType.WATER.getId(), new class_2383());
        this.registerFactory(ParticleType.WATER_WAKE.getId(), new class_2390());
        this.registerFactory(ParticleType.WATER_DROP.getId(), new class_2391());
        this.registerFactory(ParticleType.SUSPENDED.getId(), new class_2384());
        this.registerFactory(ParticleType.SUSPENDED_DEPTH.getId(), new class_2386());
        this.registerFactory(ParticleType.CRIT.getId(), new class_2354());
        this.registerFactory(ParticleType.CRIT_MAGIC.getId(), new class_2353());
        this.registerFactory(ParticleType.SMOKE.getId(), new class_2376());
        this.registerFactory(ParticleType.SMOKE_LARGE.getId(), new class_2367());
        this.registerFactory(ParticleType.SPELL.getId(), new class_2381());
        this.registerFactory(ParticleType.INSTANT_SPELL.getId(), new class_2379());
        this.registerFactory(ParticleType.MOB_SPELL.getId(), new class_2380());
        this.registerFactory(ParticleType.AMBIENT_MOB_SPELL.getId(), new class_2378());
        this.registerFactory(ParticleType.WITCH_SPELL.getId(), new class_2382());
        this.registerFactory(ParticleType.WATER_DRIP.getId(), new class_2356());
        this.registerFactory(ParticleType.LAVA_DRIP.getId(), new class_2355());
        this.registerFactory(ParticleType.ANGRY_VILLAGER.getId(), new class_2363());
        this.registerFactory(ParticleType.HAPPY_VILLAGER.getId(), new class_2385());
        this.registerFactory(ParticleType.TOWN_AURA.getId(), new class_2386());
        this.registerFactory(ParticleType.NOTE.getId(), new class_2371());
        this.registerFactory(ParticleType.NETHER_PORTAL.getId(), new class_2374());
        this.registerFactory(ParticleType.ENCHANTMENT_TABLE.getId(), new class_2357());
        this.registerFactory(ParticleType.FIRE.getId(), new class_2361());
        this.registerFactory(ParticleType.LAVA.getId(), new class_2368());
        this.registerFactory(ParticleType.FOOTSTEP.getId(), new class_2362());
        this.registerFactory(ParticleType.CLOUD.getId(), new class_2373());
        this.registerFactory(ParticleType.REDSTONE.getId(), new class_2375());
        this.registerFactory(ParticleType.SNOWBALL.getId(), new class_2351());
        this.registerFactory(ParticleType.SNOW_SHOVEL.getId(), new class_2377());
        this.registerFactory(ParticleType.SLIME.getId(), new class_2350());
        this.registerFactory(ParticleType.HEART.getId(), new class_2364());
        this.registerFactory(ParticleType.BARRIER.getId(), new class_2348());
        this.registerFactory(ParticleType.ITEM_CRACK.getId(), new class_2349());
        this.registerFactory(ParticleType.BLOCK_CRACK.getId(), new class_2388());
        this.registerFactory(ParticleType.BLOCK_DUST.getId(), new class_2387());
        this.registerFactory(ParticleType.HUGE_EXPLOSION.getId(), new class_2366());
        this.registerFactory(ParticleType.LARGE_EXPLOSION.getId(), new class_2365());
        this.registerFactory(ParticleType.FIREWORK_SPARK.getId(), new class_2360());
        this.registerFactory(ParticleType.MOB_APPEARANCE.getId(), new class_2370());
    }

    public void registerFactory(int var1, ParticleFactory var2) {
        this.factories.put(var1, var2);
    }

    public void addEmitter(Entity var1, ParticleType var2) {
        this.newEmitterParticles.add(new EmitterParticle(this.world, var1, var2));
    }

    public Particle addParticle(int var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        ParticleFactory var15 = (ParticleFactory)this.factories.get(var1);
        if (var15 != null) {
            Particle var16 = var15.createParticle(var1, this.world, var2, var4, var6, var8, var10, var12, var14);
            if (var16 != null) {
                this.addParticle(var16);
                return var16;
            }
        }

        return null;
    }

    public void addParticle(Particle var1) {
        int var2 = var1.getLayer();
        int var3 = var1.getAlpha() != 1.0F ? 0 : 1;
        if (this.particles[var2][var3].size() >= 4000) {
            this.particles[var2][var3].remove(0);
        }

        this.particles[var2][var3].add(var1);
    }

    public void tick() {
        for (int var1 = 0; var1 < 4; var1++) {
            this.updateLayer(var1);
        }

        ArrayList var4 = Lists.newArrayList();

        for (EmitterParticle var3 : this.newEmitterParticles) {
            var3.tick();
            if (var3.removed) {
                var4.add(var3);
            }
        }

        this.newEmitterParticles.removeAll(var4);
    }

    private void updateLayer(int var1) {
        for (int var2 = 0; var2 < 2; var2++) {
            this.updateLayer(this.particles[var1][var2]);
        }
    }

    private void updateLayer(List var1) {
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
            CrashReport var3 = CrashReport.create(var6, "Ticking Particle");
            CrashReportSection var4 = var3.addElement("Particle being ticked");
            int var5 = var1.getLayer();
            var4.add("Particle", new class_4770(this, var1));
            var4.add("Particle Type", new class_4771(this, var5));
            throw new CrashException(var3);
        }
    }

    public void renderParticles(Entity var1, float var2) {
        float var3 = Camera.getRotationX();
        float var4 = Camera.getRotationZ();
        float var5 = Camera.getRotationYZ();
        float var6 = Camera.getRotationXY();
        float var7 = Camera.getRotationXZ();
        Particle.field_1722 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
        Particle.field_1723 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
        Particle.field_1724 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;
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
                            this.textureManager.bindTexture(PARTICLE_TEXTURE);
                            break;
                        case 1:
                            this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                    }

                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    Tessellator var10 = Tessellator.getInstance();
                    BufferBuilder var11 = var10.getBuffer();
                    var11.method_21806();

                    for (int var12 = 0; var12 < this.particles[var8][var9].size(); var12++) {
                        Particle var13 = (Particle)this.particles[var8][var9].get(var12);
                        var11.method_21804(var13.getLightmapCoordinates(var2));

                        try {
                            var13.draw(var11, var1, var2, var3, var7, var4, var5, var6);
                        } catch (Throwable var18) {
                            CrashReport var15 = CrashReport.create(var18, "Rendering Particle");
                            CrashReportSection var16 = var15.addElement("Particle being rendered");
                            int var17 = var8;
                            var16.add("Particle", new class_4772(this, var13));
                            var16.add("Particle Type", new class_4773(this, var17));
                            throw new CrashException(var15);
                        }
                    }

                    var10.method_9927();
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1F);
    }

    public void method_1299(Entity var1, float var2) {
        float var3 = (float) (Math.PI / 180.0);
        float var4 = MathHelper.cos(var1.yaw * (float) (Math.PI / 180.0));
        float var5 = MathHelper.sin(var1.yaw * (float) (Math.PI / 180.0));
        float var6 = -var5 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var7 = var4 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var8 = MathHelper.cos(var1.pitch * (float) (Math.PI / 180.0));

        for (int var9 = 0; var9 < 2; var9++) {
            List var10 = this.particles[3][var9];
            if (!var10.isEmpty()) {
                Tessellator var11 = Tessellator.getInstance();
                BufferBuilder var12 = var11.getBuffer();

                for (int var13 = 0; var13 < var10.size(); var13++) {
                    Particle var14 = (Particle)var10.get(var13);
                    var12.method_21804(var14.getLightmapCoordinates(var2));
                    var14.draw(var12, var1, var2, var4, var8, var5, var6, var7);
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

        this.newEmitterParticles.clear();
    }

    public void addBlockBreakParticles(BlockPos var1, BlockState var2) {
        if (var2.getBlock().getMaterial() != Material.AIR) {
            var2 = var2.getBlock().getBlockState(var2, this.world, var1);
            byte var3 = 4;

            for (int var4 = 0; var4 < var3; var4++) {
                for (int var5 = 0; var5 < var3; var5++) {
                    for (int var6 = 0; var6 < var3; var6++) {
                        double var7 = var1.getX() + (var4 + 0.5) / var3;
                        double var9 = var1.getY() + (var5 + 0.5) / var3;
                        double var11 = var1.getZ() + (var6 + 0.5) / var3;
                        this.addParticle(
                            new BlockDustParticle(
                                    this.world, var7, var9, var11, var7 - var1.getX() - 0.5, var9 - var1.getY() - 0.5, var11 - var1.getZ() - 0.5, var2
                                )
                                .setBlockPos(var1)
                        );
                    }
                }
            }
        }
    }

    public void addBlockBreakingParticles(BlockPos var1, Direction var2) {
        BlockState var3 = this.world.getBlockState(var1);
        Block var4 = var3.getBlock();
        if (var4.getBlockType() != -1) {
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

            this.addParticle(new BlockDustParticle(this.world, var9, var11, var13, 0.0, 0.0, 0.0, var3).setBlockPos(var1).move(0.2F).scale(0.6F));
        }
    }

    public void moveToAlphaLayer(Particle var1) {
        this.moveToLayer(var1, 1, 0);
    }

    public void moveToNoAlphaLayer(Particle var1) {
        this.moveToLayer(var1, 0, 1);
    }

    private void moveToLayer(Particle var1, int var2, int var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            if (this.particles[var4][var2].contains(var1)) {
                this.particles[var4][var2].remove(var1);
                this.particles[var4][var3].add(var1);
            }
        }
    }

    public String getDebugString() {
        int var1 = 0;

        for (int var2 = 0; var2 < 4; var2++) {
            for (int var3 = 0; var3 < 2; var3++) {
                var1 += this.particles[var2][var3].size();
            }
        }

        return "" + var1;
    }
}

