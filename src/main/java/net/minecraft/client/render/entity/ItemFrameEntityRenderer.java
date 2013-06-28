package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.CompassSprite;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameEntityRenderer extends EntityRenderer {
    private static final Identifier field_6497 = new Identifier("textures/map/map_background.png");
    private final BlockRenderer field_5196 = new BlockRenderer();
    private Texture field_5950;

    @Override
    public void method_5176(TextureRegistry var1) {
        this.field_5950 = var1.registerTexture("itemframe_background");
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        float var10 = (float)(var1.x - var2) - 0.5F;
        float var11 = (float)(var1.y - var4) - 0.5F;
        float var12 = (float)(var1.z - var6) - 0.5F;
        int var13 = var1.field_5329 + Axis.OFFSET_X[var1.field_5328];
        int var14 = var1.field_5330;
        int var15 = var1.field_5331 + Axis.OFFSET_Z[var1.field_5328];
        GL11.glTranslatef(var13 - var10, var14 - var11, var15 - var12);
        this.method_4332(var1);
        this.method_4334(var1);
        GL11.glPopMatrix();
    }

    protected Identifier getTexture(ItemFrameEntity var1) {
        return null;
    }

    private void method_4332(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Block var2 = Block.PLANKS;
        float var3 = 0.0625F;
        float var4 = 0.75F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3 * 0.5F, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        this.field_5196.method_5164(this.field_5950);
        this.field_5196.method_1447(var2, 0, 1.0F);
        this.field_5196.method_1431();
        this.field_5196.method_4322();
        GL11.glPopMatrix();
        this.field_5196.method_5164(Block.PLANKS.getTexture(1, 2));
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        this.field_5196.method_1447(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        this.field_5196.method_1447(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        this.field_5196.method_1447(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        this.field_5196.method_1447(var2, 0, 1.0F);
        GL11.glPopMatrix();
        this.field_5196.method_4322();
        this.field_5196.method_1431();
        GL11.glPopMatrix();
    }

    private void method_4334(ItemFrameEntity var1) {
        ItemStack var2 = var1.getHeldItemStack();
        if (var2 != null) {
            ItemEntity var3 = new ItemEntity(var1.world, 0.0, 0.0, 0.0, var2);
            var3.method_4548().count = 1;
            var3.hoverHeight = 0.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.453125F * Axis.OFFSET_X[var1.field_5328], -0.18F, -0.453125F * Axis.OFFSET_Z[var1.field_5328]);
            GL11.glRotatef(180.0F + var1.yaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-90 * var1.rotation(), 0.0F, 0.0F, 1.0F);
            switch (var1.rotation()) {
                case 1:
                    GL11.glTranslatef(-0.16F, -0.16F, 0.0F);
                    break;
                case 2:
                    GL11.glTranslatef(0.0F, -0.32F, 0.0F);
                    break;
                case 3:
                    GL11.glTranslatef(0.16F, -0.16F, 0.0F);
            }

            if (var3.method_4548().getItem() == Item.MAP) {
                this.dispatcher.textureManager.bindTexture(field_6497);
                Tessellator var4 = Tessellator.INSTANCE;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(0.00390625F, 0.00390625F, 0.00390625F);
                GL11.glTranslatef(-65.0F, -107.0F, -3.0F);
                GL11.glNormal3f(0.0F, 0.0F, -1.0F);
                var4.begin();
                byte var5 = 7;
                var4.vertex(0 - var5, 128 + var5, 0.0, 0.0, 1.0);
                var4.vertex(128 + var5, 128 + var5, 0.0, 1.0, 1.0);
                var4.vertex(128 + var5, 0 - var5, 0.0, 1.0, 0.0);
                var4.vertex(0 - var5, 0 - var5, 0.0, 0.0, 0.0);
                var4.end();
                MapState var6 = Item.MAP.getMapState(var3.method_4548(), var1.world);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var6 != null) {
                    this.dispatcher.heldItemRenderer.mapRenderer.method_5591(null, this.dispatcher.textureManager, var6);
                }
            } else {
                if (var3.method_4548().getItem() == Item.COMPASS) {
                    TextureManager var11 = MinecraftClient.getInstance().getTextureManager();
                    var11.bindTexture(SpriteAtlasTexture.field_6557);
                    Sprite var13 = ((SpriteAtlasTexture)var11.getTexture(SpriteAtlasTexture.field_6557))
                        .getSprite(Item.COMPASS.method_3378(var3.method_4548()).getName());
                    if (var13 instanceof CompassSprite) {
                        CompassSprite var14 = (CompassSprite)var13;
                        double var7 = var14.field_2150;
                        double var9 = var14.field_2151;
                        var14.field_2150 = 0.0;
                        var14.field_2151 = 0.0;
                        var14.method_5241(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.field_5328 * 90), false, true);
                        var14.field_2150 = var7;
                        var14.field_2151 = var9;
                    }
                }

                ItemRenderer.field_5197 = true;
                EntityRenderDispatcher.INSTANCE.render(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                ItemRenderer.field_5197 = false;
                if (var3.method_4548().getItem() == Item.COMPASS) {
                    Sprite var12 = ((SpriteAtlasTexture)MinecraftClient.getInstance().getTextureManager().getTexture(SpriteAtlasTexture.field_6557))
                        .getSprite(Item.COMPASS.method_3378(var3.method_4548()).getName());
                    if (var12.getSize() > 0) {
                        var12.update();
                    }
                }
            }

            GL11.glPopMatrix();
        }
    }
}

