package net.minecraft.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.entity.particle.BlockParticle;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    protected World world;
    private List[] particles = new List[4];
    private List f_07414915 = new ArrayList();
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

    public void m_94589438(Particle var1) {
        this.f_07414915.add(var1);
    }

    private void add(Particle var1) {
        int var2 = var1.getAtlasType();
        if (this.particles[var2].size() >= 4000) {
            this.particles[var2].remove(0);
        }

        this.particles[var2].add(var1);
    }

    public void tick() {
        for (int var1 = 0; var1 < 4; var1++) {
            Particle var2 = null;

            try {
                for (int var3 = 0; var3 < this.particles[var1].size(); var3++) {
                    var2 = (Particle)this.particles[var1].get(var3);
                    var2.tick();
                    if (var2.removed) {
                        this.particles[var1].remove(var3--);
                    }
                }
            } catch (Throwable var7) {
                CrashReport var4 = CrashReport.of(var7, "Uncaught exception while ticking particles");
                CrashReportCategory var5 = var4.addCategory("Particle engine details");
                Particle var6 = var2;
                var5.add("Last ticked particle", new ParticleManager__21532809(this, var6));
                var5.add("Texture index", var1);
                throw new CrashException(var4);
            }
        }

        Iterator var8 = this.f_07414915.iterator();

        while (var8.hasNext()) {
            this.add((Particle)var8.next());
        }

        this.f_07414915.clear();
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
                int var9 = 0;
                if (var8 == 0) {
                    var9 = this.textureManager.load("/particles.png");
                }

                if (var8 == 1) {
                    var9 = this.textureManager.load("/terrain.png");
                }

                if (var8 == 2) {
                    var9 = this.textureManager.load("/gui/items.png");
                }

                GL11.glBindTexture(3553, var9);
                Tesselator var10 = Tesselator.INSTANCE;
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                var10.begin();

                for (int var11 = 0; var11 < this.particles[var8].size(); var11++) {
                    Particle var12 = (Particle)this.particles[var8].get(var11);
                    var10.brightness(var12.getLightLevel(var2));
                    var12.render(var10, var2, var3, var7, var4, var5, var6);
                }

                var10.end();
                GL11.glDisable(3042);
            }
        }
    }

    public void renderLit(Entity var1, float var2) {
        float var4 = MathHelper.cos(var1.yaw * (float) (Math.PI / 180.0));
        float var5 = MathHelper.sin(var1.yaw * (float) (Math.PI / 180.0));
        float var6 = -var5 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var7 = var4 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var8 = MathHelper.cos(var1.pitch * (float) (Math.PI / 180.0));
        byte var9 = 3;
        if (!this.particles[var9].isEmpty()) {
            Tesselator var10 = Tesselator.INSTANCE;

            for (int var11 = 0; var11 < this.particles[var9].size(); var11++) {
                Particle var12 = (Particle)this.particles[var9].get(var11);
                var10.brightness(var12.getLightLevel(var2));
                var12.render(var10, var2, var4, var8, var5, var6, var7);
            }
        }
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (int var2 = 0; var2 < 4; var2++) {
            this.particles[var2].clear();
        }
    }

    public void handleBlockBreaking(int var1, int var2, int var3, int var4, int var5) {
        if (var4 != 0) {
            Block var6 = Block.BY_ID[var4];
            byte var7 = 4;

            for (int var8 = 0; var8 < var7; var8++) {
                for (int var9 = 0; var9 < var7; var9++) {
                    for (int var10 = 0; var10 < var7; var10++) {
                        double var11 = var1 + (var8 + 0.5) / var7;
                        double var13 = var2 + (var9 + 0.5) / var7;
                        double var15 = var3 + (var10 + 0.5) / var7;
                        int var17 = this.random.nextInt(6);
                        this.m_94589438(
                            new BlockParticle(this.world, var11, var13, var15, var11 - var1 - 0.5, var13 - var2 - 0.5, var15 - var3 - 0.5, var6, var17, var5)
                                .init(var1, var2, var3)
                        );
                    }
                }
            }
        }
    }

    public void handleBlockMining(int var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlock(var1, var2, var3);
        if (var5 != 0) {
            Block var6 = Block.BY_ID[var5];
            float var7 = 0.1F;
            double var8 = var1 + this.random.nextDouble() * (var6.getMaxX() - var6.getMinX() - var7 * 2.0F) + var7 + var6.getMinX();
            double var10 = var2 + this.random.nextDouble() * (var6.getMaxY() - var6.getMinY() - var7 * 2.0F) + var7 + var6.getMinY();
            double var12 = var3 + this.random.nextDouble() * (var6.getMaxZ() - var6.getMinZ() - var7 * 2.0F) + var7 + var6.getMinZ();
            if (var4 == 0) {
                var10 = var2 + var6.getMinY() - var7;
            }

            if (var4 == 1) {
                var10 = var2 + var6.getMaxY() + var7;
            }

            if (var4 == 2) {
                var12 = var3 + var6.getMinZ() - var7;
            }

            if (var4 == 3) {
                var12 = var3 + var6.getMaxZ() + var7;
            }

            if (var4 == 4) {
                var8 = var1 + var6.getMinX() - var7;
            }

            if (var4 == 5) {
                var8 = var1 + var6.getMaxX() + var7;
            }

            this.m_94589438(
                new BlockParticle(this.world, var8, var10, var12, 0.0, 0.0, 0.0, var6, var4, this.world.getBlockMetadata(var1, var2, var3))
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

