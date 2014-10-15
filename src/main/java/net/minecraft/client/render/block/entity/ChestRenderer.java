package net.minecraft.client.render.block.entity;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.render.model.block.entity.ChestModel;
import net.minecraft.client.render.model.block.entity.LargeChestModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ChestRenderer extends BlockEntityRenderer {
    private static final Identifier TRAPPED_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped_double.png");
    private static final Identifier CHRISTMAS_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas_double.png");
    private static final Identifier DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/normal_double.png");
    private static final Identifier TRAPPED_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped.png");
    private static final Identifier CHRISTMAS_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas.png");
    private static final Identifier CHEST_LOCATION = new Identifier("textures/entity/chest/normal.png");
    private ChestModel singleChestModel = new ChestModel();
    private ChestModel doubleChestModel = new LargeChestModel();
    private boolean isChristmas;

    public ChestRenderer() {
        Calendar var1 = Calendar.getInstance();
        if (var1.get(2) + 1 == 12 && var1.get(5) >= 24 && var1.get(5) <= 26) {
            this.isChristmas = true;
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
            var10 = var1.getBlockMetadata();
            if (var11 instanceof ChestBlock && var10 == 0) {
                ((ChestBlock)var11).updateState(var1.getWorld(), var1.getPos(), var1.getWorld().getBlockState(var1.getPos()));
                var10 = var1.getBlockMetadata();
            }

            var1.updateShape();
        }

        if (var1.northNeighbor == null && var1.westNeighbor == null) {
            ChestModel var15;
            if (var1.eastNeighbor == null && var1.southNeighbor == null) {
                var15 = this.singleChestModel;
                if (var9 >= 0) {
                    this.bindTexture(MINING_PROGRESS_LOCATIONS[var9]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(4.0F, 4.0F, 1.0F);
                    GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_CHEST_LOCATION);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_CHEST_LOCATION);
                } else {
                    this.bindTexture(CHEST_LOCATION);
                }
            } else {
                var15 = this.doubleChestModel;
                if (var9 >= 0) {
                    this.bindTexture(MINING_PROGRESS_LOCATIONS[var9]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(8.0F, 4.0F, 1.0F);
                    GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_DOUBLE_CHEST_LOCATION);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_DOUBLE_CHEST_LOCATION);
                } else {
                    this.bindTexture(DOUBLE_CHEST_LOCATION);
                }
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            if (var9 < 0) {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GlStateManager.translatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
            GlStateManager.scalef(1.0F, -1.0F, -1.0F);
            GlStateManager.translatef(0.5F, 0.5F, 0.5F);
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

            if (var10 == 2 && var1.eastNeighbor != null) {
                GlStateManager.translatef(1.0F, 0.0F, 0.0F);
            }

            if (var10 == 5 && var1.southNeighbor != null) {
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
            }

            GlStateManager.rotatef(var12, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
            float var13 = var1.lastAnimationProgress + (var1.animationProgress - var1.lastAnimationProgress) * var8;
            if (var1.northNeighbor != null) {
                float var14 = var1.northNeighbor.lastAnimationProgress
                    + (var1.northNeighbor.animationProgress - var1.northNeighbor.lastAnimationProgress) * var8;
                if (var14 > var13) {
                    var13 = var14;
                }
            }

            if (var1.westNeighbor != null) {
                float var18 = var1.westNeighbor.lastAnimationProgress + (var1.westNeighbor.animationProgress - var1.westNeighbor.lastAnimationProgress) * var8;
                if (var18 > var13) {
                    var13 = var18;
                }
            }

            var13 = 1.0F - var13;
            var13 = 1.0F - var13 * var13 * var13;
            var15.lid.rotationX = -(var13 * (float) Math.PI / 2.0F);
            var15.renderParts();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var9 >= 0) {
                GlStateManager.matrixMode(5890);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
            }
        }
    }
}

