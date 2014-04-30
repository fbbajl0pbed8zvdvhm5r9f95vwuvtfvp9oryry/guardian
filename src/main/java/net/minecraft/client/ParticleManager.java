package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.particle.BlockParticle;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");
    protected World world;
    private List[][] particles = new List[4][];
    private TextureManager textureManager;
    private Random random = new Random();

    public ParticleManager(World var1, TextureManager var2) {
        if (var1 != null) {
            this.world = var1;
        }

        this.textureManager = var2;

        for (int var3 = 0; var3 < 4; var3++) {
            this.particles[var3] = new List[2];

            for (int var4 = 0; var4 < 2; var4++) {
                this.particles[var3][var4] = Lists.newArrayList();
            }
        }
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
            for (int var2 = 0; var2 < 2; var2++) {
                for (int var3 = 0; var3 < this.particles[var1][var2].size(); var3++) {
                    Particle var4 = (Particle)this.particles[var1][var2].get(var3);

                    try {
                        var4.tick();
                    } catch (Throwable var9) {
                        CrashReport var6 = CrashReport.of(var9, "Ticking Particle");
                        CrashReportCategory var7 = var6.addCategory("Particle being ticked");
                        int var8 = var1;
                        var7.add("Particle", new ParticleManager__65390994(this, var4));
                        var7.add("Particle Type", new ParticleManager__36396360(this, var8));
                        throw new CrashException(var6);
                    }

                    if (var4.removed) {
                        this.particles[var1][var2].remove(var3--);
                    }
                }
            }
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
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glAlphaFunc(516, 0.003921569F);

        for (int var8 = 0; var8 < 3; var8++) {
            for (int var9 = 0; var9 < 2; var9++) {
                if (!this.particles[var8][var9].isEmpty()) {
                    switch (var9) {
                        case 0:
                            GL11.glDepthMask(false);
                            break;
                        case 1:
                            GL11.glDepthMask(true);
                    }

                    switch (var8) {
                        case 0:
                        default:
                            this.textureManager.bind(PARTICLES_LOCATION);
                            break;
                        case 1:
                            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
                            break;
                        case 2:
                            this.textureManager.bind(TextureAtlas.ITEMS_LOCATION);
                    }

                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    Tesselator var10 = Tesselator.INSTANCE;
                    var10.begin();

                    for (int var11 = 0; var11 < this.particles[var8][var9].size(); var11++) {
                        Particle var12 = (Particle)this.particles[var8][var9].get(var11);
                        var10.brightness(var12.getLightLevel(var2));

                        try {
                            var12.render(var10, var2, var3, var7, var4, var5, var6);
                        } catch (Throwable var17) {
                            CrashReport var14 = CrashReport.of(var17, "Rendering Particle");
                            CrashReportCategory var15 = var14.addCategory("Particle being rendered");
                            int var16 = var8;
                            var15.add("Particle", new ParticleManager__12807494(this, var12));
                            var15.add("Particle Type", new ParticleManager__72565295(this, var16));
                            throw new CrashException(var14);
                        }
                    }

                    var10.end();
                }
            }
        }

        GL11.glDepthMask(true);
        GL11.glDisable(3042);
        GL11.glAlphaFunc(516, 0.1F);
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
            if (var10.isEmpty()) {
                return;
            }

            Tesselator var11 = Tesselator.INSTANCE;

            for (int var12 = 0; var12 < var10.size(); var12++) {
                Particle var13 = (Particle)var10.get(var12);
                var11.brightness(var13.getLightLevel(var2));
                var13.render(var11, var2, var4, var8, var5, var6, var7);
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
    }

    public void addBlockMiningParticles(BlockPos var1, Block var2, int var3) {
        if (var2.getMaterial() != Material.AIR) {
            byte var4 = 4;

            for (int var5 = 0; var5 < var4; var5++) {
                for (int var6 = 0; var6 < var4; var6++) {
                    for (int var7 = 0; var7 < var4; var7++) {
                        double var8 = var1.getX() + (var5 + 0.5) / var4;
                        double var10 = var1.getY() + (var6 + 0.5) / var4;
                        double var12 = var1.getZ() + (var7 + 0.5) / var4;
                        this.add(
                            new BlockParticle(
                                    this.world, var8, var10, var12, var8 - var1.getX() - 0.5, var10 - var1.getY() - 0.5, var12 - var1.getZ() - 0.5, var2, var3
                                )
                                .init(var1)
                        );
                    }
                }
            }
        }
    }

    public void addBlockMiningParticles(BlockPos var1, Direction var2) {
        Block var3 = this.world.getBlock(var1);
        if (var3.getRenderType() != -1) {
            int var4 = var1.getX();
            int var5 = var1.getY();
            int var6 = var1.getZ();
            float var7 = 0.1F;
            double var8 = var4 + this.random.nextDouble() * (var3.getMaxX() - var3.getMinX() - var7 * 2.0F) + var7 + var3.getMinX();
            double var10 = var5 + this.random.nextDouble() * (var3.getMaxY() - var3.getMinY() - var7 * 2.0F) + var7 + var3.getMinY();
            double var12 = var6 + this.random.nextDouble() * (var3.getMaxZ() - var3.getMinZ() - var7 * 2.0F) + var7 + var3.getMinZ();
            if (var2 == Direction.DOWN) {
                var10 = var5 + var3.getMinY() - var7;
            }

            if (var2 == Direction.UP) {
                var10 = var5 + var3.getMaxY() + var7;
            }

            if (var2 == Direction.NORTH) {
                var12 = var6 + var3.getMinZ() - var7;
            }

            if (var2 == Direction.SOUTH) {
                var12 = var6 + var3.getMaxZ() + var7;
            }

            if (var2 == Direction.WEST) {
                var8 = var4 + var3.getMinX() - var7;
            }

            if (var2 == Direction.EAST) {
                var8 = var4 + var3.getMaxX() + var7;
            }

            this.add(
                new BlockParticle(this.world, var8, var10, var12, 0.0, 0.0, 0.0, var3, this.world.getBlockMetadata(var1))
                    .init(var1)
                    .multiplyVelocity(0.2F)
                    .multiplySize(0.6F)
            );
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

