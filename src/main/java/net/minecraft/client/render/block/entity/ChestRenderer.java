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
public class ChestRenderer extends BlockEntityRenderer<ChestBlockEntity> {
    private static final Identifier TRAPPED_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped_double.png");
    private static final Identifier CHRISTMAS_DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas_double.png");
    private static final Identifier DOUBLE_CHEST_LOCATION = new Identifier("textures/entity/chest/normal_double.png");
    private static final Identifier TRAPPED_CHEST_LOCATION = new Identifier("textures/entity/chest/trapped.png");
    private static final Identifier CHRISTMAS_CHEST_LOCATION = new Identifier("textures/entity/chest/christmas.png");
    private static final Identifier CHEST_LOCATION = new Identifier("textures/entity/chest/normal.png");
    private final ChestModel singleChestModel = new ChestModel();
    private final ChestModel doubleChestModel = new LargeChestModel();
    private boolean isChristmas;

    public ChestRenderer() {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26) {
            this.isChristmas = true;
        }
    }

    public void render(ChestBlockEntity chestBlockEntity, double d, double e, double f, float g, int i, float h) {
        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        int j;
        if (chestBlockEntity.hasWorld()) {
            Block block = chestBlockEntity.getBlock();
            j = chestBlockEntity.getBlockMetadata();
            if (block instanceof ChestBlock && j == 0) {
                ((ChestBlock)block)
                    .updateState(chestBlockEntity.getWorld(), chestBlockEntity.getPos(), chestBlockEntity.getWorld().getBlockState(chestBlockEntity.getPos()));
                j = chestBlockEntity.getBlockMetadata();
            }

            chestBlockEntity.updateShape();
        } else {
            j = 0;
        }

        if (chestBlockEntity.northNeighbor == null && chestBlockEntity.westNeighbor == null) {
            ChestModel chestModel2;
            if (chestBlockEntity.eastNeighbor == null && chestBlockEntity.southNeighbor == null) {
                chestModel2 = this.singleChestModel;
                if (i >= 0) {
                    this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(4.0F, 4.0F, 1.0F);
                    GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_CHEST_LOCATION);
                } else if (chestBlockEntity.getType() == ChestBlock.Type.TRAP) {
                    this.bindTexture(TRAPPED_CHEST_LOCATION);
                } else {
                    this.bindTexture(CHEST_LOCATION);
                }
            } else {
                chestModel2 = this.doubleChestModel;
                if (i >= 0) {
                    this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(8.0F, 4.0F, 1.0F);
                    GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (this.isChristmas) {
                    this.bindTexture(CHRISTMAS_DOUBLE_CHEST_LOCATION);
                } else if (chestBlockEntity.getType() == ChestBlock.Type.TRAP) {
                    this.bindTexture(TRAPPED_DOUBLE_CHEST_LOCATION);
                } else {
                    this.bindTexture(DOUBLE_CHEST_LOCATION);
                }
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            if (i < 0) {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, h);
            }

            GlStateManager.translatef((float)d, (float)e + 1.0F, (float)f + 1.0F);
            GlStateManager.scalef(1.0F, -1.0F, -1.0F);
            GlStateManager.translatef(0.5F, 0.5F, 0.5F);
            int l = 0;
            if (j == 2) {
                l = 180;
            }

            if (j == 3) {
                l = 0;
            }

            if (j == 4) {
                l = 90;
            }

            if (j == 5) {
                l = -90;
            }

            if (j == 2 && chestBlockEntity.eastNeighbor != null) {
                GlStateManager.translatef(1.0F, 0.0F, 0.0F);
            }

            if (j == 5 && chestBlockEntity.southNeighbor != null) {
                GlStateManager.translatef(0.0F, 0.0F, -1.0F);
            }

            GlStateManager.rotatef(l, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
            float m = chestBlockEntity.lastAnimationProgress + (chestBlockEntity.animationProgress - chestBlockEntity.lastAnimationProgress) * g;
            if (chestBlockEntity.northNeighbor != null) {
                float n = chestBlockEntity.northNeighbor.lastAnimationProgress
                    + (chestBlockEntity.northNeighbor.animationProgress - chestBlockEntity.northNeighbor.lastAnimationProgress) * g;
                if (n > m) {
                    m = n;
                }
            }

            if (chestBlockEntity.westNeighbor != null) {
                float o = chestBlockEntity.westNeighbor.lastAnimationProgress
                    + (chestBlockEntity.westNeighbor.animationProgress - chestBlockEntity.westNeighbor.lastAnimationProgress) * g;
                if (o > m) {
                    m = o;
                }
            }

            m = 1.0F - m;
            m = 1.0F - m * m * m;
            chestModel2.lid.rotationX = -(m * (float) (Math.PI / 2));
            chestModel2.renderParts();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (i >= 0) {
                GlStateManager.matrixMode(5890);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
            }
        }
    }
}

