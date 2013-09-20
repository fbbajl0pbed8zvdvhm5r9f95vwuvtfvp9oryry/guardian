package net.minecraft.client;

import java.util.ArrayList;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");
    protected World world;
    private List[] particles = new List[4];
    private TextureManager textureManager;
    private Random random = new Random();

    public ParticleManager(World var1, TextureManager var2) {
        if (var1 != null) {
            this.world = var1;
        }

        this.textureManager = var2;

        for (int var3 = 0; var3 < 4; var3++) {
            this.particles[var3] = new ArrayList();
        }
    }

    public void add(Particle var1) {
        int var2 = var1.getAtlasType();
        if (this.particles[var2].size() >= 4000) {
            this.particles[var2].remove(0);
        }

        this.particles[var2].add(var1);
    }

    public void tick() {
        for (int var1 = 0; var1 < 4; var1++) {
            for (int var2 = 0; var2 < this.particles[var1].size(); var2++) {
                Particle var3 = (Particle)this.particles[var1].get(var2);

                try {
                    var3.tick();
                } catch (Throwable var8) {
                    CrashReport var5 = CrashReport.of(var8, "Ticking Particle");
                    CrashReportCategory var6 = var5.addCategory("Particle being ticked");
                    int var7 = var1;
                    var6.add("Particle", new ParticleManager__65390994(this, var3));
                    var6.add("Particle Type", new ParticleManager__36396360(this, var7));
                    throw new CrashException(var5);
                }

                if (var3.removed) {
                    this.particles[var1].remove(var2--);
                }
            }
        }
    }

    public void render(Entity var1, float var2) {
        float var3 = Camera.dx;
        float var4 = Camera.dz;
        float var5 = Camera.forwards;
        float var6 = Camera.sideways;
        float var7 = Camera.dy;
        Particle.lerpCameraX = var1.prevX + (var1.x - var1.prevX) * var2;
        Particle.lerpCameraY = var1.prevY + (var1.y - var1.prevY) * var2;
        Particle.lerpCameraZ = var1.prevZ + (var1.z - var1.prevZ) * var2;

        for (int var8 = 0; var8 < 3; var8++) {
            if (!this.particles[var8].isEmpty()) {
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
                GL11.glDepthMask(false);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glAlphaFunc(516, 0.003921569F);
                Tesselator var9 = Tesselator.INSTANCE;
                var9.begin();

                for (int var10 = 0; var10 < this.particles[var8].size(); var10++) {
                    Particle var11 = (Particle)this.particles[var8].get(var10);
                    var9.brightness(var11.getLightLevel(var2));

                    try {
                        var11.render(var9, var2, var3, var7, var4, var5, var6);
                    } catch (Throwable var16) {
                        CrashReport var13 = CrashReport.of(var16, "Rendering Particle");
                        CrashReportCategory var14 = var13.addCategory("Particle being rendered");
                        int var15 = var8;
                        var14.add("Particle", new ParticleManager__12807494(this, var11));
                        var14.add("Particle Type", new ParticleManager__72565295(this, var15));
                        throw new CrashException(var13);
                    }
                }

                var9.end();
                GL11.glDisable(3042);
                GL11.glDepthMask(true);
                GL11.glAlphaFunc(516, 0.1F);
            }
        }
    }

    public void renderLit(Entity var1, float var2) {
        float var3 = (float) (Math.PI / 180.0);
        float var4 = MathHelper.cos(var1.yaw * (float) (Math.PI / 180.0));
        float var5 = MathHelper.sin(var1.yaw * (float) (Math.PI / 180.0));
        float var6 = -var5 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var7 = var4 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var8 = MathHelper.cos(var1.pitch * (float) (Math.PI / 180.0));
        byte var9 = 3;
        List var10 = this.particles[var9];
        if (!var10.isEmpty()) {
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
            this.particles[var2].clear();
        }
    }

    public void handleBlockBreaking(int var1, int var2, int var3, Block var4, int var5) {
        if (var4.getMaterial() != Material.AIR) {
            byte var6 = 4;

            for (int var7 = 0; var7 < var6; var7++) {
                for (int var8 = 0; var8 < var6; var8++) {
                    for (int var9 = 0; var9 < var6; var9++) {
                        double var10 = var1 + (var7 + 0.5) / var6;
                        double var12 = var2 + (var8 + 0.5) / var6;
                        double var14 = var3 + (var9 + 0.5) / var6;
                        this.add(
                            new BlockParticle(this.world, var10, var12, var14, var10 - var1 - 0.5, var12 - var2 - 0.5, var14 - var3 - 0.5, var4, var5)
                                .init(var1, var2, var3)
                        );
                    }
                }
            }
        }
    }

    public void handleBlockMining(int var1, int var2, int var3, int var4) {
        Block var5 = this.world.getBlock(var1, var2, var3);
        if (var5.getMaterial() != Material.AIR) {
            float var6 = 0.1F;
            double var7 = var1 + this.random.nextDouble() * (var5.getMaxX() - var5.getMinX() - var6 * 2.0F) + var6 + var5.getMinX();
            double var9 = var2 + this.random.nextDouble() * (var5.getMaxY() - var5.getMinY() - var6 * 2.0F) + var6 + var5.getMinY();
            double var11 = var3 + this.random.nextDouble() * (var5.getMaxZ() - var5.getMinZ() - var6 * 2.0F) + var6 + var5.getMinZ();
            if (var4 == 0) {
                var9 = var2 + var5.getMinY() - var6;
            }

            if (var4 == 1) {
                var9 = var2 + var5.getMaxY() + var6;
            }

            if (var4 == 2) {
                var11 = var3 + var5.getMinZ() - var6;
            }

            if (var4 == 3) {
                var11 = var3 + var5.getMaxZ() + var6;
            }

            if (var4 == 4) {
                var7 = var1 + var5.getMinX() - var6;
            }

            if (var4 == 5) {
                var7 = var1 + var5.getMaxX() + var6;
            }

            this.add(
                new BlockParticle(this.world, var7, var9, var11, 0.0, 0.0, 0.0, var5, this.world.getBlockMetadata(var1, var2, var3))
                    .init(var1, var2, var3)
                    .multiplyVelocity(0.2F)
                    .multiplySize(0.6F)
            );
        }
    }

    public String getDebugInfo() {
        return "" + (this.particles[0].size() + this.particles[1].size() + this.particles[2].size());
    }
}

