package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.animal.AnimalEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer {
    protected EntityRenderDispatcher dispatcher;
    private Model model = new HumanoidModel();
    protected BlockRenderer blockRenderer = new BlockRenderer();
    protected float shadowSize = 0.0F;
    protected float shadowDarkness = 1.0F;

    public abstract void render(Entity entity, double d, double e, double f, float g, float h);

    protected void bindTexture(String var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        var2.bind(var2.load(var1));
    }

    protected boolean bindHttpTexture(String var1, String var2) {
        TextureManager var3 = this.dispatcher.textureManager;
        int var4 = var3.loadHttpTexture(var1, var2);
        if (var4 >= 0) {
            var3.bind(var4);
            return true;
        } else {
            return false;
        }
    }

    private void renderOnFire(Entity var1, double var2, double var4, double var6, float var8) {
        GL11.glDisable(2896);
        int var9 = Block.FIRE.sprite;
        int var10 = (var9 & 15) << 4;
        int var11 = var9 & 240;
        float var12 = var10 / 256.0F;
        float var13 = (var10 + 15.99F) / 256.0F;
        float var14 = var11 / 256.0F;
        float var15 = (var11 + 15.99F) / 256.0F;
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var16 = var1.width * 1.4F;
        GL11.glScalef(var16, var16, var16);
        this.bindTexture("/terrain.png");
        Tesselator var17 = Tesselator.INSTANCE;
        float var18 = 0.5F;
        float var19 = 0.0F;
        float var20 = var1.height / var16;
        float var21 = (float)(var1.y - var1.shape.minY);
        GL11.glRotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.0F, -0.3F + (int)var20 * 0.02F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var22 = 0.0F;
        int var23 = 0;
        var17.begin();

        while (var20 > 0.0F) {
            if (var23 % 2 == 0) {
                var12 = var10 / 256.0F;
                var13 = (var10 + 15.99F) / 256.0F;
                var14 = var11 / 256.0F;
                var15 = (var11 + 15.99F) / 256.0F;
            } else {
                var12 = var10 / 256.0F;
                var13 = (var10 + 15.99F) / 256.0F;
                var14 = (var11 + 16) / 256.0F;
                var15 = (var11 + 16 + 15.99F) / 256.0F;
            }

            if (var23 / 2 % 2 == 0) {
                float var24 = var13;
                var13 = var12;
                var12 = var24;
            }

            var17.vertex(var18 - var19, 0.0F - var21, var22, var13, var15);
            var17.vertex(-var18 - var19, 0.0F - var21, var22, var12, var15);
            var17.vertex(-var18 - var19, 1.4F - var21, var22, var12, var14);
            var17.vertex(var18 - var19, 1.4F - var21, var22, var13, var14);
            var20 -= 0.45F;
            var21 -= 0.45F;
            var18 *= 0.9F;
            var22 += 0.03F;
            var23++;
        }

        var17.end();
        GL11.glPopMatrix();
        GL11.glEnable(2896);
    }

    private void renderShadow(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        TextureManager var10 = this.dispatcher.textureManager;
        var10.bind(var10.load("%clamp%/misc/shadow.png"));
        World var11 = this.getWorld();
        GL11.glDepthMask(false);
        float var12 = this.shadowSize;
        if (var1 instanceof MobEntity) {
            MobEntity var13 = (MobEntity)var1;
            var12 *= var13.getShadowSizeModifier();
            if (var13 instanceof AnimalEntity) {
                AnimalEntity var14 = (AnimalEntity)var13;
                if (var14.isBaby()) {
                    var12 *= 0.5F;
                }
            }
        }

        double var36 = var1.prevX + (var1.x - var1.prevX) * var9;
        double var15 = var1.prevY + (var1.y - var1.prevY) * var9 + var1.getShadowHeightOffset();
        double var17 = var1.prevZ + (var1.z - var1.prevZ) * var9;
        int var19 = MathHelper.floor(var36 - var12);
        int var20 = MathHelper.floor(var36 + var12);
        int var21 = MathHelper.floor(var15 - var12);
        int var22 = MathHelper.floor(var15);
        int var23 = MathHelper.floor(var17 - var12);
        int var24 = MathHelper.floor(var17 + var12);
        double var25 = var2 - var36;
        double var27 = var4 - var15;
        double var29 = var6 - var17;
        Tesselator var31 = Tesselator.INSTANCE;
        var31.begin();

        for (int var32 = var19; var32 <= var20; var32++) {
            for (int var33 = var21; var33 <= var22; var33++) {
                for (int var34 = var23; var34 <= var24; var34++) {
                    int var35 = var11.getBlock(var32, var33 - 1, var34);
                    if (var35 > 0 && var11.getRawBrightness(var32, var33, var34) > 3) {
                        this.renderShadowOnBlock(
                            Block.BY_ID[var35],
                            var2,
                            var4 + var1.getShadowHeightOffset(),
                            var6,
                            var32,
                            var33,
                            var34,
                            var8,
                            var12,
                            var25,
                            var27 + var1.getShadowHeightOffset(),
                            var29
                        );
                    }
                }
            }
        }

        var31.end();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glDepthMask(true);
    }

    private World getWorld() {
        return this.dispatcher.world;
    }

    private void renderShadowOnBlock(
        Block var1, double var2, double var4, double var6, int var8, int var9, int var10, float var11, float var12, double var13, double var15, double var17
    ) {
        Tesselator var19 = Tesselator.INSTANCE;
        if (var1.isCube()) {
            double var20 = (var11 - (var4 - (var9 + var15)) / 2.0) * 0.5 * this.getWorld().getBrightness(var8, var9, var10);
            if (!(var20 < 0.0)) {
                if (var20 > 1.0) {
                    var20 = 1.0;
                }

                var19.color(1.0F, 1.0F, 1.0F, (float)var20);
                double var22 = var8 + var1.minX + var13;
                double var24 = var8 + var1.maxX + var13;
                double var26 = var9 + var1.minY + var15 + 0.015625;
                double var28 = var10 + var1.minZ + var17;
                double var30 = var10 + var1.maxZ + var17;
                float var32 = (float)((var2 - var22) / 2.0 / var12 + 0.5);
                float var33 = (float)((var2 - var24) / 2.0 / var12 + 0.5);
                float var34 = (float)((var6 - var28) / 2.0 / var12 + 0.5);
                float var35 = (float)((var6 - var30) / 2.0 / var12 + 0.5);
                var19.vertex(var22, var26, var28, var32, var34);
                var19.vertex(var22, var26, var30, var32, var35);
                var19.vertex(var24, var26, var30, var33, var35);
                var19.vertex(var24, var26, var28, var33, var34);
            }
        }
    }

    public static void renderShape(Box var0, double var1, double var3, double var5) {
        GL11.glDisable(3553);
        Tesselator var7 = Tesselator.INSTANCE;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var7.begin();
        var7.offset(var1, var3, var5);
        var7.normal(0.0F, 0.0F, -1.0F);
        var7.vertex(var0.minX, var0.maxY, var0.minZ);
        var7.vertex(var0.maxX, var0.maxY, var0.minZ);
        var7.vertex(var0.maxX, var0.minY, var0.minZ);
        var7.vertex(var0.minX, var0.minY, var0.minZ);
        var7.normal(0.0F, 0.0F, 1.0F);
        var7.vertex(var0.minX, var0.minY, var0.maxZ);
        var7.vertex(var0.maxX, var0.minY, var0.maxZ);
        var7.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var7.vertex(var0.minX, var0.maxY, var0.maxZ);
        var7.normal(0.0F, -1.0F, 0.0F);
        var7.vertex(var0.minX, var0.minY, var0.minZ);
        var7.vertex(var0.maxX, var0.minY, var0.minZ);
        var7.vertex(var0.maxX, var0.minY, var0.maxZ);
        var7.vertex(var0.minX, var0.minY, var0.maxZ);
        var7.normal(0.0F, 1.0F, 0.0F);
        var7.vertex(var0.minX, var0.maxY, var0.maxZ);
        var7.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var7.vertex(var0.maxX, var0.maxY, var0.minZ);
        var7.vertex(var0.minX, var0.maxY, var0.minZ);
        var7.normal(-1.0F, 0.0F, 0.0F);
        var7.vertex(var0.minX, var0.minY, var0.maxZ);
        var7.vertex(var0.minX, var0.maxY, var0.maxZ);
        var7.vertex(var0.minX, var0.maxY, var0.minZ);
        var7.vertex(var0.minX, var0.minY, var0.minZ);
        var7.normal(1.0F, 0.0F, 0.0F);
        var7.vertex(var0.maxX, var0.minY, var0.minZ);
        var7.vertex(var0.maxX, var0.maxY, var0.minZ);
        var7.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var7.vertex(var0.maxX, var0.minY, var0.maxZ);
        var7.offset(0.0, 0.0, 0.0);
        var7.end();
        GL11.glEnable(3553);
    }

    public static void renderShapeFlat(Box var0) {
        Tesselator var1 = Tesselator.INSTANCE;
        var1.begin();
        var1.vertex(var0.minX, var0.maxY, var0.minZ);
        var1.vertex(var0.maxX, var0.maxY, var0.minZ);
        var1.vertex(var0.maxX, var0.minY, var0.minZ);
        var1.vertex(var0.minX, var0.minY, var0.minZ);
        var1.vertex(var0.minX, var0.minY, var0.maxZ);
        var1.vertex(var0.maxX, var0.minY, var0.maxZ);
        var1.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var1.vertex(var0.minX, var0.maxY, var0.maxZ);
        var1.vertex(var0.minX, var0.minY, var0.minZ);
        var1.vertex(var0.maxX, var0.minY, var0.minZ);
        var1.vertex(var0.maxX, var0.minY, var0.maxZ);
        var1.vertex(var0.minX, var0.minY, var0.maxZ);
        var1.vertex(var0.minX, var0.maxY, var0.maxZ);
        var1.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var1.vertex(var0.maxX, var0.maxY, var0.minZ);
        var1.vertex(var0.minX, var0.maxY, var0.minZ);
        var1.vertex(var0.minX, var0.minY, var0.maxZ);
        var1.vertex(var0.minX, var0.maxY, var0.maxZ);
        var1.vertex(var0.minX, var0.maxY, var0.minZ);
        var1.vertex(var0.minX, var0.minY, var0.minZ);
        var1.vertex(var0.maxX, var0.minY, var0.minZ);
        var1.vertex(var0.maxX, var0.maxY, var0.minZ);
        var1.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var1.vertex(var0.maxX, var0.minY, var0.maxZ);
        var1.end();
    }

    public void init(EntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public void postRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.dispatcher.options.fancyGraphics && this.shadowSize > 0.0F) {
            double var10 = this.dispatcher.squaredDistanceToCamera(var1.x, var1.y, var1.z);
            float var12 = (float)((1.0 - var10 / 256.0) * this.shadowDarkness);
            if (var12 > 0.0F) {
                this.renderShadow(var1, var2, var4, var6, var12, var9);
            }
        }

        if (var1.isOnFire()) {
            this.renderOnFire(var1, var2, var4, var6, var9);
        }
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }
}

