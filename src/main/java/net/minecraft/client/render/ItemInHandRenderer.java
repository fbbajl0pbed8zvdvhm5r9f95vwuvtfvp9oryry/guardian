package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.mob.player.ClientPlayerEntity;
import net.minecraft.client.entity.mob.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private Minecraft minecraft;
    private ItemStack itemInHand = null;
    private float handHeight = 0.0F;
    private float lastHandHeight = 0.0F;
    private BlockRenderer blockRenderer = new BlockRenderer();
    public final MapRenderer mapRenderer;
    private int selectedSlot = -1;

    public ItemInHandRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.mapRenderer = new MapRenderer(var1.textRenderer, var1.options, var1.textureManager);
    }

    public void render(MobEntity var1, ItemStack var2, int var3) {
        GL11.glPushMatrix();
        Block var4 = Block.BY_ID[var2.id];
        if (var4 != null && BlockRenderer.isItem3d(var4.getRenderType())) {
            GL11.glBindTexture(3553, this.minecraft.textureManager.load("/terrain.png"));
            this.blockRenderer.renderAsItem(var4, var2.getMetadata(), 1.0F);
        } else {
            if (var4 != null) {
                GL11.glBindTexture(3553, this.minecraft.textureManager.load("/terrain.png"));
            } else {
                GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/items.png"));
            }

            Tesselator var5 = Tesselator.INSTANCE;
            int var6 = var1.getItemSprite(var2, var3);
            float var7 = (var6 % 16 * 16 + 0.0F) / 256.0F;
            float var8 = (var6 % 16 * 16 + 15.99F) / 256.0F;
            float var9 = (var6 / 16 * 16 + 0.0F) / 256.0F;
            float var10 = (var6 / 16 * 16 + 15.99F) / 256.0F;
            float var11 = 0.0F;
            float var12 = 0.3F;
            GL11.glEnable(32826);
            GL11.glTranslatef(-var11, -var12, 0.0F);
            float var13 = 1.5F;
            GL11.glScalef(var13, var13, var13);
            GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
            this.draw(var5, var8, var9, var7, var10);
            if (var2 != null && var2.hasEnchantmentGlint() && var3 == 0) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                this.minecraft.textureManager.bind(this.minecraft.textureManager.load("%blur%/misc/glint.png"));
                GL11.glEnable(3042);
                GL11.glBlendFunc(768, 1);
                float var14 = 0.76F;
                GL11.glColor4f(0.5F * var14, 0.25F * var14, 0.8F * var14, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glPushMatrix();
                float var15 = 0.125F;
                GL11.glScalef(var15, var15, var15);
                float var16 = (float)(Minecraft.getTime() % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var16, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                this.draw(var5, 0.0F, 0.0F, 1.0F, 1.0F);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(var15, var15, var15);
                var16 = (float)(Minecraft.getTime() % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var16, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                this.draw(var5, 0.0F, 0.0F, 1.0F, 1.0F);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                GL11.glDisable(3042);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            GL11.glDisable(32826);
        }

        GL11.glPopMatrix();
    }

    private void draw(Tesselator var1, float var2, float var3, float var4, float var5) {
        float var6 = 1.0F;
        float var7 = 0.0625F;
        var1.begin();
        var1.normal(0.0F, 0.0F, 1.0F);
        var1.vertex(0.0, 0.0, 0.0, var2, var5);
        var1.vertex(var6, 0.0, 0.0, var4, var5);
        var1.vertex(var6, 1.0, 0.0, var4, var3);
        var1.vertex(0.0, 1.0, 0.0, var2, var3);
        var1.end();
        var1.begin();
        var1.normal(0.0F, 0.0F, -1.0F);
        var1.vertex(0.0, 1.0, 0.0F - var7, var2, var3);
        var1.vertex(var6, 1.0, 0.0F - var7, var4, var3);
        var1.vertex(var6, 0.0, 0.0F - var7, var4, var5);
        var1.vertex(0.0, 0.0, 0.0F - var7, var2, var5);
        var1.end();
        var1.begin();
        var1.normal(-1.0F, 0.0F, 0.0F);

        for (int var8 = 0; var8 < 16; var8++) {
            float var9 = var8 / 16.0F;
            float var10 = var2 + (var4 - var2) * var9 - 0.001953125F;
            float var11 = var6 * var9;
            var1.vertex(var11, 0.0, 0.0F - var7, var10, var5);
            var1.vertex(var11, 0.0, 0.0, var10, var5);
            var1.vertex(var11, 1.0, 0.0, var10, var3);
            var1.vertex(var11, 1.0, 0.0F - var7, var10, var3);
        }

        var1.end();
        var1.begin();
        var1.normal(1.0F, 0.0F, 0.0F);

        for (int var12 = 0; var12 < 16; var12++) {
            float var15 = var12 / 16.0F;
            float var18 = var2 + (var4 - var2) * var15 - 0.001953125F;
            float var21 = var6 * var15 + 0.0625F;
            var1.vertex(var21, 1.0, 0.0F - var7, var18, var3);
            var1.vertex(var21, 1.0, 0.0, var18, var3);
            var1.vertex(var21, 0.0, 0.0, var18, var5);
            var1.vertex(var21, 0.0, 0.0F - var7, var18, var5);
        }

        var1.end();
        var1.begin();
        var1.normal(0.0F, 1.0F, 0.0F);

        for (int var13 = 0; var13 < 16; var13++) {
            float var16 = var13 / 16.0F;
            float var19 = var5 + (var3 - var5) * var16 - 0.001953125F;
            float var22 = var6 * var16 + 0.0625F;
            var1.vertex(0.0, var22, 0.0, var2, var19);
            var1.vertex(var6, var22, 0.0, var4, var19);
            var1.vertex(var6, var22, 0.0F - var7, var4, var19);
            var1.vertex(0.0, var22, 0.0F - var7, var2, var19);
        }

        var1.end();
        var1.begin();
        var1.normal(0.0F, -1.0F, 0.0F);

        for (int var14 = 0; var14 < 16; var14++) {
            float var17 = var14 / 16.0F;
            float var20 = var5 + (var3 - var5) * var17 - 0.001953125F;
            float var23 = var6 * var17;
            var1.vertex(var6, var23, 0.0, var4, var20);
            var1.vertex(0.0, var23, 0.0, var2, var20);
            var1.vertex(0.0, var23, 0.0F - var7, var2, var20);
            var1.vertex(var6, var23, 0.0F - var7, var4, var20);
        }

        var1.end();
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
        if (var3 instanceof ClientPlayerEntity) {
            ClientPlayerEntity var5 = var3;
            float var6 = var5.lastEasedPitch + (var5.easedPitch - var5.lastEasedPitch) * var1;
            float var7 = var5.lastEasedYaw + (var5.easedYaw - var5.lastEasedYaw) * var1;
            GL11.glRotatef((var3.pitch - var6) * 0.1F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((var3.yaw - var7) * 0.1F, 0.0F, 1.0F, 0.0F);
        }

        ItemStack var17 = this.itemInHand;
        float var18 = this.minecraft.world.getBrightness(MathHelper.floor(var3.x), MathHelper.floor(var3.y), MathHelper.floor(var3.z));
        var18 = 1.0F;
        int var20 = this.minecraft.world.getLightColor(MathHelper.floor(var3.x), MathHelper.floor(var3.y), MathHelper.floor(var3.z), 0);
        int var8 = var20 % 65536;
        int var9 = var20 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var8 / 1.0F, var9 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (var17 != null) {
            var20 = Item.BY_ID[var17.id].getDisplayColor(var17, 0);
            float var25 = (var20 >> 16 & 0xFF) / 255.0F;
            float var34 = (var20 >> 8 & 0xFF) / 255.0F;
            float var10 = (var20 & 0xFF) / 255.0F;
            GL11.glColor4f(var18 * var25, var18 * var34, var18 * var10, 1.0F);
        } else {
            GL11.glColor4f(var18, var18, var18, 1.0F);
        }

        if (var17 != null && var17.id == Item.FILLED_MAP.id) {
            GL11.glPushMatrix();
            float var24 = 0.8F;
            float var31 = var3.getAttackAnimationProgress(var1);
            float var40 = MathHelper.sin(var31 * (float) Math.PI);
            float var48 = MathHelper.sin(MathHelper.sqrt(var31) * (float) Math.PI);
            GL11.glTranslatef(-var48 * 0.4F, MathHelper.sin(MathHelper.sqrt(var31) * (float) Math.PI * 2.0F) * 0.2F, -var40 * 0.2F);
            float var32 = 1.0F - var4 / 45.0F + 0.1F;
            if (var32 < 0.0F) {
                var32 = 0.0F;
            }

            if (var32 > 1.0F) {
                var32 = 1.0F;
            }

            float var33 = -MathHelper.cos(var32 * (float) Math.PI) * 0.5F + 0.5F;
            GL11.glTranslatef(0.0F, 0.0F * var24 - (1.0F - var2) * 1.2F - var33 * 0.5F + 0.04F, -0.9F * var24);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var33 * -85.0F, 0.0F, 0.0F, 1.0F);
            GL11.glEnable(32826);
            GL11.glBindTexture(3553, this.minecraft.textureManager.loadHttpTexture(this.minecraft.player.skin, this.minecraft.player.getTexture()));

            for (int var41 = 0; var41 < 2; var41++) {
                int var49 = var41 * 2 - 1;
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.0F, -0.6F, 1.1F * var49);
                GL11.glRotatef(-45 * var49, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-65 * var49, 0.0F, 1.0F, 0.0F);
                EntityRenderer var56 = EntityRenderDispatcher.INSTANCE.getRenderer(this.minecraft.player);
                PlayerRenderer var61 = (PlayerRenderer)var56;
                float var65 = 1.0F;
                GL11.glScalef(var65, var65, var65);
                var61.renderRightHand(this.minecraft.player);
                GL11.glPopMatrix();
            }

            float var42 = var3.getAttackAnimationProgress(var1);
            var48 = MathHelper.sin(var42 * var42 * (float) Math.PI);
            float var57 = MathHelper.sin(MathHelper.sqrt(var42) * (float) Math.PI);
            GL11.glRotatef(-var48 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var57 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var57 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var62 = 0.38F;
            GL11.glScalef(var62, var62, var62);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
            float var66 = 0.015625F;
            GL11.glScalef(var66, var66, var66);
            this.minecraft.textureManager.bind(this.minecraft.textureManager.load("/misc/mapbg.png"));
            Tesselator var69 = Tesselator.INSTANCE;
            GL11.glNormal3f(0.0F, 0.0F, -1.0F);
            var69.begin();
            byte var71 = 7;
            var69.vertex(0 - var71, 128 + var71, 0.0, 0.0, 1.0);
            var69.vertex(128 + var71, 128 + var71, 0.0, 1.0, 1.0);
            var69.vertex(128 + var71, 0 - var71, 0.0, 1.0, 0.0);
            var69.vertex(0 - var71, 0 - var71, 0.0, 0.0, 0.0);
            var69.end();
            SavedMapData var16 = Item.FILLED_MAP.getSavedMapData(var17, this.minecraft.world);
            if (var16 != null) {
                this.mapRenderer.render(this.minecraft.player, this.minecraft.textureManager, var16);
            }

            GL11.glPopMatrix();
        } else if (var17 != null) {
            GL11.glPushMatrix();
            float var22 = 0.8F;
            if (var3.getItemUseTimer() > 0) {
                UseAction var27 = var17.getUseAction();
                if (var27 == UseAction.EAT || var27 == UseAction.DRINK) {
                    float var36 = var3.getItemUseTimer() - var1 + 1.0F;
                    float var44 = 1.0F - var36 / var17.getUseDuration();
                    float var11 = 1.0F - var44;
                    var11 = var11 * var11 * var11;
                    var11 = var11 * var11 * var11;
                    var11 = var11 * var11 * var11;
                    float var12 = 1.0F - var11;
                    GL11.glTranslatef(0.0F, MathHelper.abs(MathHelper.cos(var36 / 4.0F * (float) Math.PI) * 0.1F) * (var44 > 0.2 ? 1 : 0), 0.0F);
                    GL11.glTranslatef(var12 * 0.6F, -var12 * 0.5F, 0.0F);
                    GL11.glRotatef(var12 * 90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(var12 * 10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(var12 * 30.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                float var26 = var3.getAttackAnimationProgress(var1);
                float var35 = MathHelper.sin(var26 * (float) Math.PI);
                float var43 = MathHelper.sin(MathHelper.sqrt(var26) * (float) Math.PI);
                GL11.glTranslatef(-var43 * 0.4F, MathHelper.sin(MathHelper.sqrt(var26) * (float) Math.PI * 2.0F) * 0.2F, -var35 * 0.2F);
            }

            GL11.glTranslatef(0.7F * var22, -0.65F * var22 - (1.0F - var2) * 0.6F, -0.9F * var22);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            float var28 = var3.getAttackAnimationProgress(var1);
            float var37 = MathHelper.sin(var28 * var28 * (float) Math.PI);
            float var45 = MathHelper.sin(MathHelper.sqrt(var28) * (float) Math.PI);
            GL11.glRotatef(-var37 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var45 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var45 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var54 = 0.4F;
            GL11.glScalef(var54, var54, var54);
            if (var3.getItemUseTimer() > 0) {
                UseAction var58 = var17.getUseAction();
                if (var58 == UseAction.BLOCK) {
                    GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
                    GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
                } else if (var58 == UseAction.BOW) {
                    GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
                    float var13 = var17.getUseDuration() - (var3.getItemUseTimer() - var1 + 1.0F);
                    float var14 = var13 / 20.0F;
                    var14 = (var14 * var14 + var14 * 2.0F) / 3.0F;
                    if (var14 > 1.0F) {
                        var14 = 1.0F;
                    }

                    if (var14 > 0.1F) {
                        GL11.glTranslatef(0.0F, MathHelper.sin((var13 - 0.1F) * 1.3F) * 0.01F * (var14 - 0.1F), 0.0F);
                    }

                    GL11.glTranslatef(0.0F, 0.0F, var14 * 0.1F);
                    GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                    float var15 = 1.0F + var14 * 0.2F;
                    GL11.glScalef(1.0F, 1.0F, var15);
                    GL11.glTranslatef(0.0F, -0.5F, 0.0F);
                    GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
                }
            }

            if (var17.getItem().shouldRotate()) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var17.getItem().isLayered()) {
                this.render(var3, var17, 0);
                int var59 = Item.BY_ID[var17.id].getDisplayColor(var17, 1);
                float var63 = (var59 >> 16 & 0xFF) / 255.0F;
                float var68 = (var59 >> 8 & 0xFF) / 255.0F;
                float var70 = (var59 & 0xFF) / 255.0F;
                GL11.glColor4f(var18 * var63, var18 * var68, var18 * var70, 1.0F);
                this.render(var3, var17, 1);
            } else {
                this.render(var3, var17, 0);
            }

            GL11.glPopMatrix();
        } else if (!var3.isInvisible()) {
            GL11.glPushMatrix();
            float var23 = 0.8F;
            float var29 = var3.getAttackAnimationProgress(var1);
            float var38 = MathHelper.sin(var29 * (float) Math.PI);
            float var46 = MathHelper.sin(MathHelper.sqrt(var29) * (float) Math.PI);
            GL11.glTranslatef(-var46 * 0.3F, MathHelper.sin(MathHelper.sqrt(var29) * (float) Math.PI * 2.0F) * 0.4F, -var38 * 0.4F);
            GL11.glTranslatef(0.8F * var23, -0.75F * var23 - (1.0F - var2) * 0.6F, -0.9F * var23);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            float var30 = var3.getAttackAnimationProgress(var1);
            float var39 = MathHelper.sin(var30 * var30 * (float) Math.PI);
            var46 = MathHelper.sin(MathHelper.sqrt(var30) * (float) Math.PI);
            GL11.glRotatef(var46 * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var39 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glBindTexture(3553, this.minecraft.textureManager.loadHttpTexture(this.minecraft.player.skin, this.minecraft.player.getTexture()));
            GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
            GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glTranslatef(5.6F, 0.0F, 0.0F);
            EntityRenderer var55 = EntityRenderDispatcher.INSTANCE.getRenderer(this.minecraft.player);
            PlayerRenderer var60 = (PlayerRenderer)var55;
            float var64 = 1.0F;
            GL11.glScalef(var64, var64, var64);
            var60.renderRightHand(this.minecraft.player);
            GL11.glPopMatrix();
        }

        GL11.glDisable(32826);
        Lighting.turnOff();
    }

    public void renderScreenEffects(float var1) {
        GL11.glDisable(3008);
        if (this.minecraft.player.isOnFire()) {
            int var2 = this.minecraft.textureManager.load("/terrain.png");
            GL11.glBindTexture(3553, var2);
            this.renderOnFireEffect(var1);
        }

        if (this.minecraft.player.isInWall()) {
            int var14 = MathHelper.floor(this.minecraft.player.x);
            int var3 = MathHelper.floor(this.minecraft.player.y);
            int var4 = MathHelper.floor(this.minecraft.player.z);
            int var5 = this.minecraft.textureManager.load("/terrain.png");
            GL11.glBindTexture(3553, var5);
            int var6 = this.minecraft.world.getBlock(var14, var3, var4);
            if (this.minecraft.world.isSolidBlock(var14, var3, var4)) {
                this.renderInWallEffect(var1, Block.BY_ID[var6].getSprite(2));
            } else {
                for (int var7 = 0; var7 < 8; var7++) {
                    float var8 = ((var7 >> 0) % 2 - 0.5F) * this.minecraft.player.width * 0.9F;
                    float var9 = ((var7 >> 1) % 2 - 0.5F) * this.minecraft.player.height * 0.2F;
                    float var10 = ((var7 >> 2) % 2 - 0.5F) * this.minecraft.player.width * 0.9F;
                    int var11 = MathHelper.floor(var14 + var8);
                    int var12 = MathHelper.floor(var3 + var9);
                    int var13 = MathHelper.floor(var4 + var10);
                    if (this.minecraft.world.isSolidBlock(var11, var12, var13)) {
                        var6 = this.minecraft.world.getBlock(var11, var12, var13);
                    }
                }
            }

            if (Block.BY_ID[var6] != null) {
                this.renderInWallEffect(var1, Block.BY_ID[var6].getSprite(2));
            }
        }

        if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
            int var15 = this.minecraft.textureManager.load("/misc/water.png");
            GL11.glBindTexture(3553, var15);
            this.renderInWaterEffect(var1);
        }

        GL11.glEnable(3008);
    }

    private void renderInWallEffect(float var1, int var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        float var4 = this.minecraft.player.getBrightness(var1);
        var4 = 0.1F;
        GL11.glColor4f(var4, var4, var4, 0.5F);
        GL11.glPushMatrix();
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = 0.0078125F;
        float var11 = var2 % 16 / 256.0F - var10;
        float var12 = (var2 % 16 + 15.99F) / 256.0F + var10;
        float var13 = var2 / 16 / 256.0F - var10;
        float var14 = (var2 / 16 + 15.99F) / 256.0F + var10;
        var3.begin();
        var3.vertex(var5, var7, var9, var12, var14);
        var3.vertex(var6, var7, var9, var11, var14);
        var3.vertex(var6, var8, var9, var11, var13);
        var3.vertex(var5, var8, var9, var12, var13);
        var3.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderInWaterEffect(float var1) {
        Tesselator var2 = Tesselator.INSTANCE;
        float var3 = this.minecraft.player.getBrightness(var1);
        GL11.glColor4f(var3, var3, var3, 0.5F);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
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
        GL11.glBlendFunc(770, 771);
        float var3 = 1.0F;

        for (int var4 = 0; var4 < 2; var4++) {
            GL11.glPushMatrix();
            int var5 = Block.FIRE.sprite + var4 * 16;
            int var6 = (var5 & 15) << 4;
            int var7 = var5 & 240;
            float var8 = var6 / 256.0F;
            float var9 = (var6 + 15.99F) / 256.0F;
            float var10 = var7 / 256.0F;
            float var11 = (var7 + 15.99F) / 256.0F;
            float var12 = (0.0F - var3) / 2.0F;
            float var13 = var12 + var3;
            float var14 = 0.0F - var3 / 2.0F;
            float var15 = var14 + var3;
            float var16 = -0.5F;
            GL11.glTranslatef(-(var4 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GL11.glRotatef((var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var2.begin();
            var2.vertex(var12, var14, var16, var9, var11);
            var2.vertex(var13, var14, var16, var8, var11);
            var2.vertex(var13, var15, var16, var8, var10);
            var2.vertex(var12, var15, var16, var9, var10);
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
            && var2.id == this.itemInHand.id
            && var2.getMetadata() == this.itemInHand.getMetadata()) {
            this.itemInHand = var2;
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 1.0F : 0.0F;
        float var6 = var5 - this.handHeight;
        if (var6 < -var4) {
            var6 = -var4;
        }

        if (var6 > var4) {
            var6 = var4;
        }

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

