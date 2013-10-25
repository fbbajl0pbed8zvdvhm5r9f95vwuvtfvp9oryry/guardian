package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.font.TextRenderer;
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
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameEntityRenderer extends EntityRenderer {
    private static final Identifier field_6497 = new Identifier("textures/map/map_background.png");
    private final BlockRenderer field_5196 = new BlockRenderer();
    private final MinecraftClient field_8000 = MinecraftClient.getInstance();
    private Texture field_5950;

    @Override
    public void method_5176(TextureRegistry var1) {
        this.field_5950 = var1.registerTexture("itemframe_background");
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        double var10 = var1.x - var2 - 0.5;
        double var12 = var1.y - var4 - 0.5;
        double var14 = var1.z - var6 - 0.5;
        int var16 = var1.field_5329 + Axis.OFFSET_X[var1.field_5328];
        int var17 = var1.field_5330;
        int var18 = var1.field_5331 + Axis.OFFSET_Z[var1.field_5328];
        GL11.glTranslated(var16 - var10, var17 - var12, var18 - var14);
        if (var1.getHeldItemStack() != null && var1.getHeldItemStack().getItem() == Items.FILLED_MAP) {
            this.method_4332(var1);
        } else {
            this.method_6919(var1);
        }

        this.method_4334(var1);
        GL11.glPopMatrix();
        this.method_6918(var1, var2 + Axis.OFFSET_X[var1.field_5328] * 0.3F, var4 - 0.25, var6 + Axis.OFFSET_Z[var1.field_5328] * 0.3F);
    }

    protected Identifier getTexture(ItemFrameEntity var1) {
        return null;
    }

    private void method_4332(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Block var2 = Blocks.PLANKS;
        float var3 = 0.0625F;
        float var4 = 1.0F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        this.field_5196.method_4323(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        this.field_5196.method_5164(this.field_5950);
        this.field_5196.method_1447(var2, 0, 1.0F);
        this.field_5196.method_1431();
        this.field_5196.method_4322();
        GL11.glPopMatrix();
        this.field_5196.method_5164(Blocks.PLANKS.getTexture(1, 2));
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

    private void method_6919(ItemFrameEntity var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Block var2 = Blocks.PLANKS;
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
        this.field_5196.method_5164(Blocks.PLANKS.getTexture(1, 2));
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
            Item var4 = var3.getItemStack().getItem();
            var3.getItemStack().count = 1;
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

            if (var4 == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bindTexture(field_6497);
                Tessellator var5 = Tessellator.INSTANCE;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float var6 = 0.0078125F;
                GL11.glScalef(var6, var6, var6);
                switch (var1.rotation()) {
                    case 0:
                        GL11.glTranslatef(-64.0F, -87.0F, -1.5F);
                        break;
                    case 1:
                        GL11.glTranslatef(-66.5F, -84.5F, -1.5F);
                        break;
                    case 2:
                        GL11.glTranslatef(-64.0F, -82.0F, -1.5F);
                        break;
                    case 3:
                        GL11.glTranslatef(-61.5F, -84.5F, -1.5F);
                }

                GL11.glNormal3f(0.0F, 0.0F, -1.0F);
                MapState var7 = Items.FILLED_MAP.getMapState(var3.getItemStack(), var1.world);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var7 != null) {
                    this.field_8000.gameRenderer.getMapRenderer().draw(var7, true);
                }
            } else {
                if (var4 == Items.COMPASS) {
                    TextureManager var12 = MinecraftClient.getInstance().getTextureManager();
                    var12.bindTexture(SpriteAtlasTexture.field_6557);
                    Sprite var14 = ((SpriteAtlasTexture)var12.getTexture(SpriteAtlasTexture.field_6557))
                        .getSprite(Items.COMPASS.method_3378(var3.getItemStack()).getName());
                    if (var14 instanceof CompassSprite) {
                        CompassSprite var15 = (CompassSprite)var14;
                        double var8 = var15.field_2150;
                        double var10 = var15.field_2151;
                        var15.field_2150 = 0.0;
                        var15.field_2151 = 0.0;
                        var15.method_5241(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.field_5328 * 90), false, true);
                        var15.field_2150 = var8;
                        var15.field_2151 = var10;
                    }
                }

                ItemRenderer.field_5197 = true;
                EntityRenderDispatcher.INSTANCE.render(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                ItemRenderer.field_5197 = false;
                if (var4 == Items.COMPASS) {
                    Sprite var13 = ((SpriteAtlasTexture)MinecraftClient.getInstance().getTextureManager().getTexture(SpriteAtlasTexture.field_6557))
                        .getSprite(Items.COMPASS.method_3378(var3.getItemStack()).getName());
                    if (var13.getSize() > 0) {
                        var13.update();
                    }
                }
            }

            GL11.glPopMatrix();
        }
    }

    protected void method_6918(ItemFrameEntity var1, double var2, double var4, double var6) {
        if (MinecraftClient.isHudEnabled() && var1.getHeldItemStack() != null && var1.getHeldItemStack().hasCustomName() && this.dispatcher.field_7998 == var1) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.field_6482);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.getHeldItemStack().getCustomName();
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getFontRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    Tessellator var15 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var15.begin();
                    int var16 = var14.getStringWidth(var13) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var15.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.draw(var13, -var14.getStringWidth(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else {
                    this.renderLabelIfPresent(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }
}

