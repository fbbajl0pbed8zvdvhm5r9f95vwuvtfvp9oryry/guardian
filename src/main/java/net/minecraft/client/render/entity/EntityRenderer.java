package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer {
    private static final Identifier SHADOW_TEXTURE = new Identifier("textures/misc/shadow.png");
    protected EntityRenderDispatcher dispatcher;
    protected BlockRenderer field_2112 = new BlockRenderer();
    protected float shadowSize;
    protected float shadowDarkness = 1.0F;
    private boolean field_7999 = false;

    public abstract void render(Entity entity, double x, double y, double z, float yaw, float tickDelta);

    protected abstract Identifier getTexture(Entity entity);

    public boolean method_6916() {
        return this.field_7999;
    }

    protected void method_5746(Entity var1) {
        this.bindTexture(this.getTexture(var1));
    }

    protected void bindTexture(Identifier var1) {
        this.dispatcher.textureManager.bindTexture(var1);
    }

    private void renderFire(Entity var1, double var2, double var4, double var6, float var8) {
        GL11.glDisable(2896);
        Texture var9 = Blocks.FIRE.method_4772(0);
        Texture var10 = Blocks.FIRE.method_4772(1);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var11 = var1.width * 1.4F;
        GL11.glScalef(var11, var11, var11);
        Tessellator var12 = Tessellator.INSTANCE;
        float var13 = 0.5F;
        float var14 = 0.0F;
        float var15 = var1.height / var11;
        float var16 = (float)(var1.y - var1.boundingBox.minY);
        GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.0F, -0.3F + (int)var15 * 0.02F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var17 = 0.0F;
        int var18 = 0;
        var12.begin();

        while (var15 > 0.0F) {
            Texture var19 = var18 % 2 == 0 ? var9 : var10;
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var20 = var19.getMinU();
            float var21 = var19.getMinV();
            float var22 = var19.getMaxU();
            float var23 = var19.getMaxV();
            if (var18 / 2 % 2 == 0) {
                float var24 = var22;
                var22 = var20;
                var20 = var24;
            }

            var12.vertex(var13 - var14, 0.0F - var16, var17, var22, var23);
            var12.vertex(-var13 - var14, 0.0F - var16, var17, var20, var23);
            var12.vertex(-var13 - var14, 1.4F - var16, var17, var20, var21);
            var12.vertex(var13 - var14, 1.4F - var16, var17, var22, var21);
            var15 -= 0.45F;
            var16 -= 0.45F;
            var13 *= 0.9F;
            var17 += 0.03F;
            var18++;
        }

        var12.end();
        GL11.glPopMatrix();
        GL11.glEnable(2896);
    }

    private void renderShadow(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        this.dispatcher.textureManager.bindTexture(SHADOW_TEXTURE);
        World var10 = this.getWorld();
        GL11.glDepthMask(false);
        float var11 = this.shadowSize;
        if (var1 instanceof MobEntity) {
            MobEntity var12 = (MobEntity)var1;
            var11 *= var12.method_2638();
            if (var12.isBaby()) {
                var11 *= 0.5F;
            }
        }

        double var35 = var1.prevTickX + (var1.x - var1.prevTickX) * var9;
        double var14 = var1.prevTickY + (var1.y - var1.prevTickY) * var9 + var1.method_2475();
        double var16 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var9;
        int var18 = MathHelper.floor(var35 - var11);
        int var19 = MathHelper.floor(var35 + var11);
        int var20 = MathHelper.floor(var14 - var11);
        int var21 = MathHelper.floor(var14);
        int var22 = MathHelper.floor(var16 - var11);
        int var23 = MathHelper.floor(var16 + var11);
        double var24 = var2 - var35;
        double var26 = var4 - var14;
        double var28 = var6 - var16;
        Tessellator var30 = Tessellator.INSTANCE;
        var30.begin();

        for (int var31 = var18; var31 <= var19; var31++) {
            for (int var32 = var20; var32 <= var21; var32++) {
                for (int var33 = var22; var33 <= var23; var33++) {
                    Block var34 = var10.getBlock(var31, var32 - 1, var33);
                    if (var34.getMaterial() != Material.AIR && var10.method_3720(var31, var32, var33) > 3) {
                        this.method_1525(
                            var34, var2, var4 + var1.method_2475(), var6, var31, var32, var33, var8, var11, var24, var26 + var1.method_2475(), var28
                        );
                    }
                }
            }
        }

        var30.end();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glDepthMask(true);
    }

    private World getWorld() {
        return this.dispatcher.world;
    }

    private void method_1525(
        Block var1, double var2, double var4, double var6, int var8, int var9, int var10, float var11, float var12, double var13, double var15, double var17
    ) {
        Tessellator var19 = Tessellator.INSTANCE;
        if (var1.renderAsNormalBlock()) {
            double var20 = (var11 - (var4 - (var9 + var15)) / 2.0) * 0.5 * this.getWorld().method_3780(var8, var9, var10);
            if (!(var20 < 0.0)) {
                if (var20 > 1.0) {
                    var20 = 1.0;
                }

                var19.color(1.0F, 1.0F, 1.0F, (float)var20);
                double var22 = var8 + var1.getMinX() + var13;
                double var24 = var8 + var1.getMaxX() + var13;
                double var26 = var9 + var1.getMinY() + var15 + 0.015625;
                double var28 = var10 + var1.getMinZ() + var17;
                double var30 = var10 + var1.getMaxZ() + var17;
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

    public static void method_1527(Box var0, double var1, double var3, double var5) {
        GL11.glDisable(3553);
        Tessellator var7 = Tessellator.INSTANCE;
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

    public static void method_1526(Box var0) {
        Tessellator var1 = Tessellator.INSTANCE;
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

    public void setRenderDispatcher(EntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public void postRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.dispatcher.options.fancyGraphics && this.shadowSize > 0.0F && !var1.isInvisible()) {
            double var10 = this.dispatcher.squaredDistanceToCamera(var1.x, var1.y, var1.z);
            float var12 = (float)((1.0 - var10 / 256.0) * this.shadowDarkness);
            if (var12 > 0.0F) {
                this.renderShadow(var1, var2, var4, var6, var12, var9);
            }
        }

        if (var1.doesRenderOnFire()) {
            this.renderFire(var1, var2, var4, var6, var9);
        }
    }

    public TextRenderer getFontRenderer() {
        return this.dispatcher.getTextRenderer();
    }

    public void method_5176(TextureRegistry var1) {
    }

    protected void renderLabelIfPresent(Entity var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.squaredDistanceTo(this.dispatcher.field_6482);
        if (!(var10 > var9 * var9)) {
            TextRenderer var12 = this.getFontRenderer();
            float var13 = 1.6F;
            float var14 = 0.016666668F * var13;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var3 + 0.0F, (float)var5 + var1.height + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-var14, -var14, var14);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            Tessellator var15 = Tessellator.INSTANCE;
            byte var16 = 0;
            if (var2.equals("deadmau5")) {
                var16 = -10;
            }

            GL11.glDisable(3553);
            var15.begin();
            int var17 = var12.getStringWidth(var2) / 2;
            var15.color(0.0F, 0.0F, 0.0F, 0.25F);
            var15.vertex(-var17 - 1, -1 + var16, 0.0);
            var15.vertex(-var17 - 1, 8 + var16, 0.0);
            var15.vertex(var17 + 1, 8 + var16, 0.0);
            var15.vertex(var17 + 1, -1 + var16, 0.0);
            var15.end();
            GL11.glEnable(3553);
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var16, 553648127);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var16, -1);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }
}

