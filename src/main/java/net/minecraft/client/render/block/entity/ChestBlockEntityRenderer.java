package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.render.entity.model.ChestBlockEntityModel;
import net.minecraft.client.render.entity.model.LargeChestBlockEntityModel;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ChestBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier TRAPPED_DOUBLE_TEXTURE = new Identifier("textures/entity/chest/trapped_double.png");
    private static final Identifier CHRISTMAS_DOUBLE_TEXTURE = new Identifier("textures/entity/chest/christmas_double.png");
    private static final Identifier NORMAL_DOUBLE_TEXTURE = new Identifier("textures/entity/chest/normal_double.png");
    private static final Identifier TRAPPED_TEXTURE = new Identifier("textures/entity/chest/trapped.png");
    private static final Identifier CHRISTMAS_TEXTURE = new Identifier("textures/entity/chest/christmas.png");
    private static final Identifier NORMAL_TEXTURE = new Identifier("textures/entity/chest/normal.png");
    private ChestBlockEntityModel model = new ChestBlockEntityModel();
    private ChestBlockEntityModel largeModel = new LargeChestBlockEntityModel();
    private boolean christmas;

    public ChestBlockEntityRenderer() {
        Calendar var1 = Calendar.getInstance();
        if (var1.get(2) + 1 == 12 && var1.get(5) >= 24 && var1.get(5) <= 26) {
            this.christmas = true;
        }
    }

    public void render(ChestBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        int var10;
        if (!var1.hasWorld()) {
            var10 = 0;
        } else {
            Block var11 = var1.getBlock();
            var10 = var1.getDataValue();
            if (var11 instanceof ChestBlock && var10 == 0) {
                ((ChestBlock)var11).getNearbyChest(var1.getEntityWorld(), var1.getPos(), var1.getEntityWorld().getBlockState(var1.getPos()));
                var10 = var1.getDataValue();
            }

            var1.checkNeighborChests();
        }

        if (var1.neighborChestNorth == null && var1.neighborChestWest == null) {
            ChestBlockEntityModel var15;
            if (var1.neighborChestEast == null && var1.neighborChestSouth == null) {
                var15 = this.model;
                if (var9 >= 0) {
                    this.bindTexture(DESTROY_STAGE_TEXTURE[var9]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(4.0F, 4.0F, 1.0F);
                    GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_TEXTURE);
                } else if (this.christmas) {
                    this.bindTexture(CHRISTMAS_TEXTURE);
                } else {
                    this.bindTexture(NORMAL_TEXTURE);
                }
            } else {
                var15 = this.largeModel;
                if (var9 >= 0) {
                    this.bindTexture(DESTROY_STAGE_TEXTURE[var9]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(8.0F, 4.0F, 1.0F);
                    GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_DOUBLE_TEXTURE);
                } else if (this.christmas) {
                    this.bindTexture(CHRISTMAS_DOUBLE_TEXTURE);
                } else {
                    this.bindTexture(NORMAL_DOUBLE_TEXTURE);
                }
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            if (var9 < 0) {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GlStateManager.translate((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
            GlStateManager.scale(1.0F, -1.0F, -1.0F);
            GlStateManager.translate(0.5F, 0.5F, 0.5F);
            short var12 = 0;
            if (var10 == 2) {
                var12 = 180;
            }

            if (var10 == 3) {
                var12 = 0;
            }

            if (var10 == 4) {
                var12 = 90;
            }

            if (var10 == 5) {
                var12 = -90;
            }

            if (var10 == 2 && var1.neighborChestEast != null) {
                GlStateManager.translate(1.0F, 0.0F, 0.0F);
            }

            if (var10 == 5 && var1.neighborChestSouth != null) {
                GlStateManager.translate(0.0F, 0.0F, -1.0F);
            }

            GlStateManager.rotate(var12, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            float var13 = var1.animationAnglePrev + (var1.animationAngle - var1.animationAnglePrev) * var8;
            if (var1.neighborChestNorth != null) {
                float var14 = var1.neighborChestNorth.animationAnglePrev
                    + (var1.neighborChestNorth.animationAngle - var1.neighborChestNorth.animationAnglePrev) * var8;
                if (var14 > var13) {
                    var13 = var14;
                }
            }

            if (var1.neighborChestWest != null) {
                float var18 = var1.neighborChestWest.animationAnglePrev
                    + (var1.neighborChestWest.animationAngle - var1.neighborChestWest.animationAnglePrev) * var8;
                if (var18 > var13) {
                    var13 = var18;
                }
            }

            var13 = 1.0F - var13;
            var13 = 1.0F - var13 * var13 * var13;
            var15.lid.posX = -(var13 * (float) Math.PI / 2.0F);
            var15.renderParts();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (var9 >= 0) {
                GlStateManager.matrixMode(5890);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
            }
        }
    }
}

