package net.minecraft.client.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.class_1852;
import net.minecraft.client.class_1853;
import net.minecraft.client.class_1854;
import net.minecraft.client.class_1855;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final Identifier PARTICLE_TEXTURE = new Identifier("textures/particle/particles.png");
    protected World world;
    private List[] field_1735 = new List[4];
    private TextureManager textureManager;
    private Random random = new Random();

    public ParticleManager(World var1, TextureManager var2) {
        if (var1 != null) {
            this.world = var1;
        }

        this.textureManager = var2;

        for (int var3 = 0; var3 < 4; var3++) {
            this.field_1735[var3] = new ArrayList();
        }
    }

    public void addParticle(Particle var1) {
        int var2 = var1.getLayer();
        if (this.field_1735[var2].size() >= 4000) {
            this.field_1735[var2].remove(0);
        }

        this.field_1735[var2].add(var1);
    }

    public void tick() {
        for (int var1 = 0; var1 < 4; var1++) {
            for (int var2 = 0; var2 < this.field_1735[var1].size(); var2++) {
                Particle var3 = (Particle)this.field_1735[var1].get(var2);

                try {
                    var3.tick();
                } catch (Throwable var8) {
                    CrashReport var5 = CrashReport.create(var8, "Ticking Particle");
                    CrashReportSection var6 = var5.addElement("Particle being ticked");
                    int var7 = var1;
                    var6.add("Particle", new class_1852(this, var3));
                    var6.add("Particle Type", new class_1853(this, var7));
                    throw new CrashException(var5);
                }

                if (var3.removed) {
                    this.field_1735[var1].remove(var2--);
                }
            }
        }
    }

    public void renderParticles(Entity var1, float var2) {
        float var3 = Camera.rotationX;
        float var4 = Camera.rotationZ;
        float var5 = Camera.rotationYZ;
        float var6 = Camera.rotationXY;
        float var7 = Camera.rotationXZ;
        Particle.field_1722 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
        Particle.field_1723 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
        Particle.field_1724 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;

        for (int var8 = 0; var8 < 3; var8++) {
            if (!this.field_1735[var8].isEmpty()) {
                switch (var8) {
                    case 0:
                    default:
                        this.textureManager.bindTexture(PARTICLE_TEXTURE);
                        break;
                    case 1:
                        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                        break;
                    case 2:
                        this.textureManager.bindTexture(SpriteAtlasTexture.field_6557);
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDepthMask(false);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glAlphaFunc(516, 0.003921569F);
                Tessellator var9 = Tessellator.INSTANCE;
                var9.begin();

                for (int var10 = 0; var10 < this.field_1735[var8].size(); var10++) {
                    Particle var11 = (Particle)this.field_1735[var8].get(var10);
                    var9.setLight(var11.getLightmapCoordinates(var2));

                    try {
                        var11.method_1283(var9, var2, var3, var7, var4, var5, var6);
                    } catch (Throwable var16) {
                        CrashReport var13 = CrashReport.create(var16, "Rendering Particle");
                        CrashReportSection var14 = var13.addElement("Particle being rendered");
                        int var15 = var8;
                        var14.add("Particle", new class_1854(this, var11));
                        var14.add("Particle Type", new class_1855(this, var15));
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

    public void method_1299(Entity var1, float var2) {
        float var3 = (float) (Math.PI / 180.0);
        float var4 = MathHelper.cos(var1.yaw * (float) (Math.PI / 180.0));
        float var5 = MathHelper.sin(var1.yaw * (float) (Math.PI / 180.0));
        float var6 = -var5 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var7 = var4 * MathHelper.sin(var1.pitch * (float) (Math.PI / 180.0));
        float var8 = MathHelper.cos(var1.pitch * (float) (Math.PI / 180.0));
        byte var9 = 3;
        List var10 = this.field_1735[var9];
        if (!var10.isEmpty()) {
            Tessellator var11 = Tessellator.INSTANCE;

            for (int var12 = 0; var12 < var10.size(); var12++) {
                Particle var13 = (Particle)var10.get(var12);
                var11.setLight(var13.getLightmapCoordinates(var2));
                var13.method_1283(var11, var2, var4, var8, var5, var6, var7);
            }
        }
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (int var2 = 0; var2 < 4; var2++) {
            this.field_1735[var2].clear();
        }
    }

    public void method_1294(int var1, int var2, int var3, Block var4, int var5) {
        if (var4.getMaterial() != Material.AIR) {
            byte var6 = 4;

            for (int var7 = 0; var7 < var6; var7++) {
                for (int var8 = 0; var8 < var6; var8++) {
                    for (int var9 = 0; var9 < var6; var9++) {
                        double var10 = var1 + (var7 + 0.5) / var6;
                        double var12 = var2 + (var8 + 0.5) / var6;
                        double var14 = var3 + (var9 + 0.5) / var6;
                        this.addParticle(
                            new BlockDustParticle(this.world, var10, var12, var14, var10 - var1 - 0.5, var12 - var2 - 0.5, var14 - var3 - 0.5, var4, var5)
                                .method_1301(var1, var2, var3)
                        );
                    }
                }
            }
        }
    }

    public void method_1293(int var1, int var2, int var3, int var4) {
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

            this.addParticle(
                new BlockDustParticle(this.world, var7, var9, var11, 0.0, 0.0, 0.0, var5, this.world.getBlockData(var1, var2, var3))
                    .method_1301(var1, var2, var3)
                    .move(0.2F)
                    .scale(0.6F)
            );
        }
    }

    public String getDebugString() {
        return "" + (this.field_1735[0].size() + this.field_1735[1].size() + this.field_1735[2].size());
    }
}

