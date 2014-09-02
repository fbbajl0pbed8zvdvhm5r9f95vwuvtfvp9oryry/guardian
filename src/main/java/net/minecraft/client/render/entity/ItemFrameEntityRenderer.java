package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.texture.CompassSprite;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SkullItem;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemFrameEntityRenderer extends EntityRenderer {
    private static final Identifier field_6497 = new Identifier("textures/map/map_background.png");
    private final MinecraftClient field_8000 = MinecraftClient.getInstance();
    private final ModelIdentifier field_11111 = new ModelIdentifier("item_frame", "normal");
    private final ModelIdentifier field_11112 = new ModelIdentifier("item_frame", "map");
    private ItemRenderer field_11113;

    public ItemFrameEntityRenderer(EntityRenderDispatcher var1, ItemRenderer var2) {
        super(var1);
        this.field_11113 = var2;
    }

    public void render(ItemFrameEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        BlockPos var10 = var1.getTilePos();
        double var11 = var10.getX() - var1.x + var2;
        double var13 = var10.getY() - var1.y + var4;
        double var15 = var10.getZ() - var1.z + var6;
        GlStateManager.translate(var11 + 0.5, var13 + 0.5, var15 + 0.5);
        GlStateManager.rotate(180.0F - var1.yaw, 0.0F, 1.0F, 0.0F);
        this.dispatcher.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        BlockRenderManager var17 = this.field_8000.getBlockRenderManager();
        BakedModelManager var18 = var17.getModels().getBakedModelManager();
        BakedModel var19;
        if (var1.getHeldItemStack() != null && var1.getHeldItemStack().getItem() == Items.FILLED_MAP) {
            var19 = var18.getByIdentifier(this.field_11112);
        } else {
            var19 = var18.getByIdentifier(this.field_11111);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        var17.getModelRenderer().render(var19, 1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        GlStateManager.translate(0.0F, 0.0F, 0.4375F);
        this.method_4334(var1);
        GlStateManager.popMatrix();
        this.method_10223(var1, var2 + var1.direction.getOffsetX() * 0.3F, var4 - 0.25, var6 + var1.direction.getOffsetZ() * 0.3F);
    }

    protected Identifier getTexture(ItemFrameEntity var1) {
        return null;
    }

    private void method_4334(ItemFrameEntity var1) {
        ItemStack var2 = var1.getHeldItemStack();
        if (var2 != null) {
            ItemEntity var3 = new ItemEntity(var1.world, 0.0, 0.0, 0.0, var2);
            Item var4 = var3.getItemStack().getItem();
            var3.getItemStack().count = 1;
            var3.hoverHeight = 0.0F;
            GlStateManager.pushMatrix();
            GlStateManager.disableLighting();
            int var5 = var1.rotation();
            if (var4 == Items.FILLED_MAP) {
                var5 = var5 % 4 * 2;
            }

            GlStateManager.rotate(var5 * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
            if (var4 == Items.FILLED_MAP) {
                this.dispatcher.textureManager.bindTexture(field_6497);
                GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                float var6 = 0.0078125F;
                GlStateManager.scale(var6, var6, var6);
                GlStateManager.translate(-64.0F, -64.0F, 0.0F);
                MapState var7 = Items.FILLED_MAP.getMapState(var3.getItemStack(), var1.world);
                GlStateManager.translate(0.0F, 0.0F, -1.0F);
                if (var7 != null) {
                    this.field_8000.gameRenderer.getMapRenderer().draw(var7, true);
                }
            } else {
                Sprite var12 = null;
                if (var4 == Items.COMPASS) {
                    var12 = this.field_8000.getSpriteAtlasTexture().getSprite(CompassSprite.field_11201);
                    this.field_8000.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                    if (var12 instanceof CompassSprite) {
                        CompassSprite var13 = (CompassSprite)var12;
                        double var8 = var13.field_2150;
                        double var10 = var13.field_2151;
                        var13.field_2150 = 0.0;
                        var13.field_2151 = 0.0;
                        var13.method_5241(var1.world, var1.x, var1.z, MathHelper.wrapDegrees(180 + var1.direction.getHorizontal() * 90), false, true);
                        var13.field_2150 = var8;
                        var13.field_2151 = var10;
                    } else {
                        var12 = null;
                    }
                }

                GlStateManager.scale(0.5F, 0.5F, 0.5F);
                if (!this.field_11113.hasDepth(var3.getItemStack()) || var4 instanceof SkullItem) {
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.pushLightingAttributes();
                DiffuseLighting.enableNormally();
                this.field_11113.method_10242(var3.getItemStack());
                DiffuseLighting.disable();
                GlStateManager.popAttributes();
                if (var12 != null && var12.getSize() > 0) {
                    var12.update();
                }
            }

            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
    }

    protected void method_10223(ItemFrameEntity var1, double var2, double var4, double var6) {
        if (MinecraftClient.isHudEnabled() && var1.getHeldItemStack() != null && var1.getHeldItemStack().hasCustomName() && this.dispatcher.field_7998 == var1) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.field_11098);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.getHeldItemStack().getCustomName();
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getFontRenderer();
                    GlStateManager.pushMatrix();
                    GlStateManager.translate((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GlStateManager.rotate(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotate(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
                    GlStateManager.scale(-var9, -var9, var9);
                    GlStateManager.disableLighting();
                    GlStateManager.translate(0.0F, 0.25F / var9, 0.0F);
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(770, 771);
                    Tessellator var15 = Tessellator.getInstance();
                    BufferBuilder var16 = var15.getBuffer();
                    GlStateManager.disableTexture();
                    var16.method_21806();
                    int var17 = var14.getStringWidth(var13) / 2;
                    var16.method_9731(0.0F, 0.0F, 0.0F, 0.25F);
                    var16.method_9742(-var17 - 1, -1.0, 0.0);
                    var16.method_9742(-var17 - 1, 8.0, 0.0);
                    var16.method_9742(var17 + 1, 8.0, 0.0);
                    var16.method_9742(var17 + 1, -1.0, 0.0);
                    var15.method_9927();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    var14.draw(var13, -var14.getStringWidth(var13) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.renderLabelIfPresent(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }
}

