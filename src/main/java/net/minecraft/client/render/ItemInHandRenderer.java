package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ColoredBlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private static final Identifier ENCHANTMENT_GLINT_LOCATION = new Identifier("textures/misc/enchanted_item_glint.png");
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private static final Identifier UNDERWATER_LOCATION = new Identifier("textures/misc/underwater.png");
    private final Minecraft minecraft;
    private ItemStack itemInHand;
    private float handHeight;
    private float lastHandHeight;
    private int selectedSlot = -1;

    public ItemInHandRenderer(Minecraft var1) {
        this.minecraft = var1;
    }

    public void render(LivingEntity var1, ItemStack var2, int var3) {
        GL11.glPushMatrix();
        TextureManager var4 = this.minecraft.getTextureManager();
        Item var5 = var2.getItem();
        Block var6 = Block.byItem(var5);
        if (var2 != null && var6 != null && var6.getRenderLayer() == BlockLayer.TRANSLUCENT) {
            GL11.glEnable(3042);
            GL11.glEnable(2884);
            GLX.blendFuncSeparate(770, 771, 1, 0);
        }

        BlockRenderDispatcher var7 = Minecraft.getInstance().getBlockRenderDispatcher();
        if (var2 != null && var2.getAtlasType() == 0 && var5 instanceof BlockItem && var6 != null && var7.isItem3d(var6, var2.getMetadata())) {
            var4.bind(var4.getAtlas(0));
            int var20 = var6.getMetadataForRendering(var2.getMetadata());
            int var21 = var20 >= 0 ? var20 : var2.getMetadata();
            if (var6.getRenderLayer() == BlockLayer.TRANSLUCENT) {
                GL11.glDepthMask(false);
                var7.renderAsItem(var6, var21, 1.0F);
                GL11.glDepthMask(true);
            } else {
                var7.renderAsItem(var6, var21, 1.0F);
            }
        } else if (var2 != null) {
            Sprite var8 = var1.getItemSprite(var2, var3);
            if (var8 == null) {
                GL11.glPopMatrix();
                return;
            }

            var4.bind(var4.getAtlas(var2.getAtlasType()));
            TextureUtil.m_23274534(false, false, 1.0F);
            Tesselator var9 = Tesselator.INSTANCE;
            float var10 = var8.getUMin();
            float var11 = var8.getUMax();
            float var12 = var8.getVMin();
            float var13 = var8.getVMax();
            float var14 = 0.0F;
            float var15 = 0.3F;
            GL11.glEnable(32826);
            GL11.glTranslatef(-var14, -var15, 0.0F);
            float var16 = 1.5F;
            GL11.glScalef(var16, var16, var16);
            GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
            draw(var9, var11, var12, var10, var13, var8.getWidth(), var8.getHeight(), 0.0625F);
            if (var2.hasEnchantmentGlint() && var3 == 0) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                var4.bind(ENCHANTMENT_GLINT_LOCATION);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(768, 1, 1, 0);
                float var17 = 0.76F;
                GL11.glColor4f(0.5F * var17, 0.25F * var17, 0.8F * var17, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glPushMatrix();
                float var18 = 0.125F;
                GL11.glScalef(var18, var18, var18);
                float var19 = (float)(Minecraft.getTime() % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var19, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                draw(var9, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(var18, var18, var18);
                var19 = (float)(Minecraft.getTime() % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var19, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                draw(var9, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                GL11.glDisable(3042);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            GL11.glDisable(32826);
            var4.bind(var4.getAtlas(var2.getAtlasType()));
            TextureUtil.resetTextureFilter();
        }

        if (var6 != null && var6.getRenderLayer() == BlockLayer.TRANSLUCENT) {
            GL11.glDisable(3042);
        }

        GL11.glPopMatrix();
    }

    public static void draw(Tesselator var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
        var0.begin();
        var0.normal(0.0F, 0.0F, -1.0F);
        var0.vertex(0.0, 1.0, 0.0F - var7, var1, var2);
        var0.vertex(1.0, 1.0, 0.0F - var7, var3, var2);
        var0.vertex(1.0, 0.0, 0.0F - var7, var3, var4);
        var0.vertex(0.0, 0.0, 0.0F - var7, var1, var4);
        var0.end();
        var0.begin();
        var0.normal(0.0F, 0.0F, 1.0F);
        var0.vertex(0.0, 0.0, 0.0, var1, var4);
        var0.vertex(1.0, 0.0, 0.0, var3, var4);
        var0.vertex(1.0, 1.0, 0.0, var3, var2);
        var0.vertex(0.0, 1.0, 0.0, var1, var2);
        var0.end();
        float var8 = 0.5F * (var1 - var3) / var5;
        float var9 = 0.5F * (var4 - var2) / var6;
        var0.begin();
        var0.normal(-1.0F, 0.0F, 0.0F);

        for (int var10 = 0; var10 < var5; var10++) {
            float var11 = (float)var10 / var5;
            float var12 = var1 + (var3 - var1) * var11 - var8;
            float var13 = var11;
            var0.vertex(var13, 0.0, 0.0F - var7, var12, var4);
            var0.vertex(var13, 0.0, 0.0, var12, var4);
            var0.vertex(var13, 1.0, 0.0, var12, var2);
            var0.vertex(var13, 1.0, 0.0F - var7, var12, var2);
        }

        var0.end();
        var0.begin();
        var0.normal(1.0F, 0.0F, 0.0F);

        for (int var14 = 0; var14 < var5; var14++) {
            float var17 = (float)var14 / var5;
            float var20 = var1 + (var3 - var1) * var17 - var8;
            float var23 = var17 + 1.0F / var5;
            var0.vertex(var23, 1.0, 0.0F - var7, var20, var2);
            var0.vertex(var23, 1.0, 0.0, var20, var2);
            var0.vertex(var23, 0.0, 0.0, var20, var4);
            var0.vertex(var23, 0.0, 0.0F - var7, var20, var4);
        }

        var0.end();
        var0.begin();
        var0.normal(0.0F, 1.0F, 0.0F);

        for (int var15 = 0; var15 < var6; var15++) {
            float var18 = (float)var15 / var6;
            float var21 = var4 + (var2 - var4) * var18 - var9;
            float var24 = var18 + 1.0F / var6;
            var0.vertex(0.0, var24, 0.0, var1, var21);
            var0.vertex(1.0, var24, 0.0, var3, var21);
            var0.vertex(1.0, var24, 0.0F - var7, var3, var21);
            var0.vertex(0.0, var24, 0.0F - var7, var1, var21);
        }

        var0.end();
        var0.begin();
        var0.normal(0.0F, -1.0F, 0.0F);

        for (int var16 = 0; var16 < var6; var16++) {
            float var19 = (float)var16 / var6;
            float var22 = var4 + (var2 - var4) * var19 - var9;
            float var25 = var19;
            var0.vertex(1.0, var25, 0.0, var3, var22);
            var0.vertex(0.0, var25, 0.0, var1, var22);
            var0.vertex(0.0, var25, 0.0F - var7, var1, var22);
            var0.vertex(1.0, var25, 0.0F - var7, var3, var22);
        }

        var0.end();
    }

    public void renderHand(float var1) {
        float var2 = this.lastHandHeight + (this.handHeight - this.lastHandHeight) * var1;
        LocalClientPlayerEntity var3 = this.minecraft.player;
        float var4 = var3.lastPitch + (var3.pitch - var3.lastPitch) * var1;
        GL11.glPushMatrix();
        GL11.glRotatef(var4, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var3.lastYaw + (var3.yaw - var3.lastYaw) * var1, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GL11.glPopMatrix();
        LocalClientPlayerEntity var5 = var3;
        float var6 = var5.lastEasedPitch + (var5.easedPitch - var5.lastEasedPitch) * var1;
        float var7 = var5.lastEasedYaw + (var5.easedYaw - var5.lastEasedYaw) * var1;
        GL11.glRotatef((var3.pitch - var6) * 0.1F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef((var3.yaw - var7) * 0.1F, 0.0F, 1.0F, 0.0F);
        ItemStack var8 = this.itemInHand;
        if (var8 != null && var8.getItem() instanceof ColoredBlockItem) {
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
        }

        int var9 = this.minecraft.world.getLightColor(new BlockPos(var3), 0);
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var10 / 1.0F, var11 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (var8 != null) {
            int var12 = var8.getItem().getDisplayColor(var8, 0);
            float var13 = (var12 >> 16 & 0xFF) / 255.0F;
            float var14 = (var12 >> 8 & 0xFF) / 255.0F;
            float var15 = (var12 & 0xFF) / 255.0F;
            GL11.glColor4f(var13, var14, var15, 1.0F);
        } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var8 != null && var8.getItem() == Items.FILLED_MAP) {
            GL11.glPushMatrix();
            float var26 = 0.8F;
            float var32 = var3.getAttackAnimationProgress(var1);
            float var41 = MathHelper.sin(var32 * (float) Math.PI);
            float var48 = MathHelper.sin(MathHelper.sqrt(var32) * (float) Math.PI);
            GL11.glTranslatef(-var48 * 0.4F, MathHelper.sin(MathHelper.sqrt(var32) * (float) Math.PI * 2.0F) * 0.2F, -var41 * 0.2F);
            var32 = 1.0F - var4 / 45.0F + 0.1F;
            var32 = MathHelper.clamp(var32, 0.0F, 1.0F);
            var32 = -MathHelper.cos(var32 * (float) Math.PI) * 0.5F + 0.5F;
            GL11.glTranslatef(0.0F, 0.0F * var26 - (1.0F - var2) * 1.2F - var32 * 0.5F + 0.04F, -0.9F * var26);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var32 * -85.0F, 0.0F, 0.0F, 1.0F);
            GL11.glEnable(32826);
            this.minecraft.getTextureManager().bind(var3.getSkinTextureLocation());
            EntityRenderer var42 = EntityRenderDispatcher.INSTANCE.getRenderer(this.minecraft.player);
            PlayerRenderer var49 = (PlayerRenderer)var42;
            GL11.glPushMatrix();
            GL11.glRotatef(54.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(64.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-62.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.25F, -0.85F, 0.75F);
            var49.renderRightHand(this.minecraft.player);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glRotatef(92.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(41.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.3F, -1.1F, 0.45F);
            var49.renderPlayerLeftHandModel(this.minecraft.player);
            GL11.glPopMatrix();
            float var55 = var3.getAttackAnimationProgress(var1);
            float var59 = MathHelper.sin(var55 * var55 * (float) Math.PI);
            float var62 = MathHelper.sin(MathHelper.sqrt(var55) * (float) Math.PI);
            GL11.glRotatef(-var59 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var62 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var62 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var65 = 0.38F;
            GL11.glScalef(var65, var65, var65);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
            float var67 = 0.015625F;
            GL11.glScalef(var67, var67, var67);
            this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
            Tesselator var21 = Tesselator.INSTANCE;
            GL11.glNormal3f(0.0F, 0.0F, -1.0F);
            var21.begin();
            byte var22 = 7;
            var21.vertex(0 - var22, 128 + var22, 0.0, 0.0, 1.0);
            var21.vertex(128 + var22, 128 + var22, 0.0, 1.0, 1.0);
            var21.vertex(128 + var22, 0 - var22, 0.0, 1.0, 0.0);
            var21.vertex(0 - var22, 0 - var22, 0.0, 0.0, 0.0);
            var21.end();
            SavedMapData var23 = Items.FILLED_MAP.getSavedMapData(var8, this.minecraft.world);
            if (var23 != null) {
                this.minecraft.gameRenderer.getMapRenderer().draw(var23, false);
            }

            GL11.glPopMatrix();
        } else if (var8 != null) {
            GL11.glPushMatrix();
            float var24 = 0.8F;
            if (var3.getItemUseTimer() > 0) {
                UseAction var28 = var8.getUseAction();
                if (var28 == UseAction.EAT || var28 == UseAction.DRINK) {
                    float var37 = var3.getItemUseTimer() - var1 + 1.0F;
                    float var44 = 1.0F - var37 / var8.getUseDuration();
                    float var16 = 1.0F - var44;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    float var17 = 1.0F - var16;
                    GL11.glTranslatef(0.0F, MathHelper.abs(MathHelper.cos(var37 / 4.0F * (float) Math.PI) * 0.1F) * (var44 > 0.2 ? 1 : 0), 0.0F);
                    GL11.glTranslatef(var17 * 0.6F, -var17 * 0.5F, 0.0F);
                    GL11.glRotatef(var17 * 90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(var17 * 10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(var17 * 30.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                float var27 = var3.getAttackAnimationProgress(var1);
                float var36 = MathHelper.sin(var27 * (float) Math.PI);
                float var43 = MathHelper.sin(MathHelper.sqrt(var27) * (float) Math.PI);
                GL11.glTranslatef(-var43 * 0.4F, MathHelper.sin(MathHelper.sqrt(var27) * (float) Math.PI * 2.0F) * 0.2F, -var36 * 0.2F);
            }

            GL11.glTranslatef(0.7F * var24, -0.65F * var24 - (1.0F - var2) * 0.6F, -0.9F * var24);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            float var29 = var3.getAttackAnimationProgress(var1);
            float var38 = MathHelper.sin(var29 * var29 * (float) Math.PI);
            float var45 = MathHelper.sin(MathHelper.sqrt(var29) * (float) Math.PI);
            GL11.glRotatef(-var38 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var45 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var45 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var53 = 0.4F;
            GL11.glScalef(var53, var53, var53);
            if (var3.getItemUseTimer() > 0) {
                UseAction var56 = var8.getUseAction();
                if (var56 == UseAction.BLOCK) {
                    GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
                    GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
                } else if (var56 == UseAction.BOW) {
                    GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
                    float var18 = var8.getUseDuration() - (var3.getItemUseTimer() - var1 + 1.0F);
                    float var19 = var18 / 20.0F;
                    var19 = (var19 * var19 + var19 * 2.0F) / 3.0F;
                    if (var19 > 1.0F) {
                        var19 = 1.0F;
                    }

                    if (var19 > 0.1F) {
                        GL11.glTranslatef(0.0F, MathHelper.sin((var18 - 0.1F) * 1.3F) * 0.01F * (var19 - 0.1F), 0.0F);
                    }

                    GL11.glTranslatef(0.0F, 0.0F, var19 * 0.1F);
                    GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                    float var20 = 1.0F + var19 * 0.2F;
                    GL11.glScalef(1.0F, 1.0F, var20);
                    GL11.glTranslatef(0.0F, -0.5F, 0.0F);
                    GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
                }
            }

            if (var8.getItem().shouldRotate()) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8.getItem().isLayered()) {
                this.render(var3, var8, 0);
                int var57 = var8.getItem().getDisplayColor(var8, 1);
                float var60 = (var57 >> 16 & 0xFF) / 255.0F;
                float var64 = (var57 >> 8 & 0xFF) / 255.0F;
                float var66 = (var57 & 0xFF) / 255.0F;
                GL11.glColor4f(1.0F * var60, 1.0F * var64, 1.0F * var66, 1.0F);
                this.render(var3, var8, 1);
            } else {
                this.render(var3, var8, 0);
            }

            GL11.glPopMatrix();
        } else if (!var3.isInvisible()) {
            GL11.glPushMatrix();
            float var25 = 0.8F;
            float var30 = var3.getAttackAnimationProgress(var1);
            float var39 = MathHelper.sin(var30 * (float) Math.PI);
            float var46 = MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI);
            GL11.glTranslatef(-var46 * 0.3F, MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI * 2.0F) * 0.4F, -var39 * 0.4F);
            GL11.glTranslatef(0.8F * var25, -0.75F * var25 - (1.0F - var2) * 0.6F, -0.9F * var25);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            var30 = var3.getAttackAnimationProgress(var1);
            var39 = MathHelper.sin(var30 * var30 * (float) Math.PI);
            var46 = MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI);
            GL11.glRotatef(var46 * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var39 * 20.0F, 0.0F, 0.0F, 1.0F);
            this.minecraft.getTextureManager().bind(var3.getSkinTextureLocation());
            GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
            GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glTranslatef(5.6F, 0.0F, 0.0F);
            EntityRenderer var54 = EntityRenderDispatcher.INSTANCE.getRenderer(this.minecraft.player);
            PlayerRenderer var58 = (PlayerRenderer)var54;
            float var61 = 1.0F;
            GL11.glScalef(var61, var61, var61);
            var58.renderRightHand(this.minecraft.player);
            GL11.glPopMatrix();
        }

        if (var8 != null && var8.getItem() instanceof ColoredBlockItem) {
            GL11.glDisable(3042);
        }

        GL11.glDisable(32826);
        Lighting.turnOff();
    }

    public void renderScreenEffects(float var1) {
        GL11.glDisable(3008);
        if (this.minecraft.player.isOnFire()) {
            this.renderOnFireEffect(var1);
        }

        if (this.minecraft.player.isInWall()) {
            BlockPos var2 = new BlockPos(this.minecraft.player);
            Block var3 = this.minecraft.world.getBlock(var2);
            if (!var3.isSolid()) {
                for (int var4 = 0; var4 < 8; var4++) {
                    LocalClientPlayerEntity var5 = this.minecraft.player;
                    double var6 = var5.x + ((var4 >> 0) % 2 - 0.5F) * var5.width * 0.9F;
                    double var8 = var5.y + ((var4 >> 1) % 2 - 0.5F) * var5.height * 0.2F;
                    double var10 = var5.z + ((var4 >> 2) % 2 - 0.5F) * var5.width * 0.9F;
                    Block var12 = this.minecraft.world.getBlock(new BlockPos(var6, var8, var10));
                    if (var12.isSolid()) {
                        var3 = var12;
                        break;
                    }
                }
            }

            if (var3.getRenderType() != -1) {
                this.renderInWallEffect(var1, var3.getSprite(Direction.NORTH));
            }
        }

        if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
            this.renderInWaterEffect(var1);
        }

        GL11.glEnable(3008);
    }

    private void renderInWallEffect(float var1, Sprite var2) {
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Tesselator var3 = Tesselator.INSTANCE;
        float var4 = 0.1F;
        GL11.glColor4f(var4, var4, var4, 0.5F);
        GL11.glPushMatrix();
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = var2.getUMin();
        float var11 = var2.getUMax();
        float var12 = var2.getVMin();
        float var13 = var2.getVMax();
        var3.begin();
        var3.vertex(var5, var7, var9, var11, var13);
        var3.vertex(var6, var7, var9, var10, var13);
        var3.vertex(var6, var8, var9, var10, var12);
        var3.vertex(var5, var8, var9, var11, var12);
        var3.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderInWaterEffect(float var1) {
        this.minecraft.getTextureManager().bind(UNDERWATER_LOCATION);
        Tesselator var2 = Tesselator.INSTANCE;
        float var3 = this.minecraft.player.getBrightness(var1);
        GL11.glColor4f(var3, var3, var3, 0.5F);
        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glPushMatrix();
        float var4 = 4.0F;
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = -this.minecraft.player.yaw / 64.0F;
        float var11 = this.minecraft.player.pitch / 64.0F;
        var2.begin();
        var2.vertex(var5, var7, var9, var4 + var10, var4 + var11);
        var2.vertex(var6, var7, var9, 0.0F + var10, var4 + var11);
        var2.vertex(var6, var8, var9, 0.0F + var10, 0.0F + var11);
        var2.vertex(var5, var8, var9, var4 + var10, 0.0F + var11);
        var2.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    private void renderOnFireEffect(float var1) {
        Tesselator var2 = Tesselator.INSTANCE;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.9F);
        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        float var3 = 1.0F;

        for (int var4 = 0; var4 < 2; var4++) {
            GL11.glPushMatrix();
            Sprite var5 = Blocks.FIRE.get(1);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            float var6 = var5.getUMin();
            float var7 = var5.getUMax();
            float var8 = var5.getVMin();
            float var9 = var5.getVMax();
            float var10 = (0.0F - var3) / 2.0F;
            float var11 = var10 + var3;
            float var12 = 0.0F - var3 / 2.0F;
            float var13 = var12 + var3;
            float var14 = -0.5F;
            GL11.glTranslatef(-(var4 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GL11.glRotatef((var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var2.begin();
            var2.vertex(var10, var12, var14, var7, var9);
            var2.vertex(var11, var12, var14, var6, var9);
            var2.vertex(var11, var13, var14, var6, var8);
            var2.vertex(var10, var13, var14, var7, var8);
            var2.end();
            GL11.glPopMatrix();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    public void tick() {
        this.lastHandHeight = this.handHeight;
        LocalClientPlayerEntity var1 = this.minecraft.player;
        ItemStack var2 = var1.inventory.getSelectedItem();
        boolean var3 = this.selectedSlot == var1.inventory.selectedSlot && var2 == this.itemInHand;
        if (this.itemInHand == null && var2 == null) {
            var3 = true;
        }

        if (var2 != null
            && this.itemInHand != null
            && var2 != this.itemInHand
            && var2.getItem() == this.itemInHand.getItem()
            && var2.getMetadata() == this.itemInHand.getMetadata()) {
            this.itemInHand = var2;
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 1.0F : 0.0F;
        float var6 = var5 - this.handHeight;
        var6 = MathHelper.clamp(var6, -var4, var4);
        this.handHeight += var6;
        if (this.handHeight < 0.1F) {
            this.itemInHand = var2;
            this.selectedSlot = var1.inventory.selectedSlot;
        }
    }

    public void onBlockUsed() {
        this.handHeight = 0.0F;
    }

    public void onItemUsed() {
        this.handHeight = 0.0F;
    }
}

