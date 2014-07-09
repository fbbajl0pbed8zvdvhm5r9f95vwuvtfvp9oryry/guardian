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

    public void render(ChestBlockEntity var1, double var2, double var4, double var6, float var8) {
        int var9;
        if (!var1.hasWorld()) {
            var9 = 0;
        } else {
            Block var10 = var1.getBlock();
            var9 = var1.getBlockMetadata();
            if (var10 instanceof ChestBlock && var9 == 0) {
                ((ChestBlock)var10).updateState(var1.getWorld(), var1.getPos(), var1.getWorld().getBlockState(var1.getPos()));
                var9 = var1.getBlockMetadata();
            }

            var1.updateShape();
        }

        if (var1.northNeighbor == null && var1.westNeighbor == null) {
            ChestModel var14;
            if (var1.eastNeighbor == null && var1.southNeighbor == null) {
                var14 = this.singleChestModel;
                if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_CHEST_LOCATION);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_CHEST_LOCATION);
                } else {
                    this.bindTexture(CHEST_LOCATION);
                }
            } else {
                var14 = this.doubleChestModel;
                if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_DOUBLE_CHEST_LOCATION);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_DOUBLE_CHEST_LOCATION);
                } else {
                    this.bindTexture(DOUBLE_CHEST_LOCATION);
                }
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.translatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
            GlStateManager.scalef(1.0F, -1.0F, -1.0F);
            GlStateManager.translatef(0.5F, 0.5F, 0.5F);
            short var11 = 0;
            if (var9 == 2) {
                var11 = 180;
            }

            if (var9 == 3) {
                var11 = 0;
            }

            if (var9 == 4) {
                var11 = 90;
            }

            if (var9 == 5) {
                var11 = -90;
            }

            if (var9 == 2 && var1.eastNeighbor != null) {
                GlStateManager.translatef(1.0F, 0.0F, 0.0F);
            }

            if (var9 == 5 && var1.southNeighbor != null) {
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
            }

            GlStateManager.rotatef(var11, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
            float var12 = var1.lastAnimationProgress + (var1.animationProgress - var1.lastAnimationProgress) * var8;
            if (var1.northNeighbor != null) {
                float var13 = var1.northNeighbor.lastAnimationProgress
                    + (var1.northNeighbor.animationProgress - var1.northNeighbor.lastAnimationProgress) * var8;
                if (var13 > var12) {
                    var12 = var13;
                }
            }

            if (var1.westNeighbor != null) {
                float var17 = var1.westNeighbor.lastAnimationProgress + (var1.westNeighbor.animationProgress - var1.westNeighbor.lastAnimationProgress) * var8;
                if (var17 > var12) {
                    var12 = var17;
                }
            }

            var12 = 1.0F - var12;
            var12 = 1.0F - var12 * var12 * var12;
            var14.lid.rotationX = -(var12 * (float) Math.PI / 2.0F);
            var14.renderParts();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}

