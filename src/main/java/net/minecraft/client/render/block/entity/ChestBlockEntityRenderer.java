package net.minecraft.client.render.block.entity;

import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.render.entity.model.ChestBlockEntityModel;
import net.minecraft.client.render.entity.model.LargeChestBlockEntityModel;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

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

    public void render(ChestBlockEntity var1, double var2, double var4, double var6, float var8) {
        int var9;
        if (!var1.hasWorld()) {
            var9 = 0;
        } else {
            Block var10 = var1.getBlock();
            var9 = var1.getDataValue();
            if (var10 instanceof ChestBlock && var9 == 0) {
                ((ChestBlock)var10).method_287(var1.getEntityWorld(), var1.x, var1.y, var1.z);
                var9 = var1.getDataValue();
            }

            var1.checkNeighborChests();
        }

        if (var1.neighborChestNorth == null && var1.neighborChestWest == null) {
            ChestBlockEntityModel var14;
            if (var1.neighborChestEast == null && var1.neighborChestSouth == null) {
                var14 = this.model;
                if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_TEXTURE);
                } else if (this.christmas) {
                    this.bindTexture(CHRISTMAS_TEXTURE);
                } else {
                    this.bindTexture(NORMAL_TEXTURE);
                }
            } else {
                var14 = this.largeModel;
                if (var1.getChestType() == 1) {
                    this.bindTexture(TRAPPED_DOUBLE_TEXTURE);
                } else if (this.christmas) {
                    this.bindTexture(CHRISTMAS_DOUBLE_TEXTURE);
                } else {
                    this.bindTexture(NORMAL_DOUBLE_TEXTURE);
                }
            }

            GL11.glPushMatrix();
            GL11.glEnable(32826);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glTranslatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
            GL11.glScalef(1.0F, -1.0F, -1.0F);
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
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

            if (var9 == 2 && var1.neighborChestEast != null) {
                GL11.glTranslatef(1.0F, 0.0F, 0.0F);
            }

            if (var9 == 5 && var1.neighborChestSouth != null) {
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
            }

            GL11.glRotatef(var11, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            float var12 = var1.animationAnglePrev + (var1.animationAngle - var1.animationAnglePrev) * var8;
            if (var1.neighborChestNorth != null) {
                float var13 = var1.neighborChestNorth.animationAnglePrev
                    + (var1.neighborChestNorth.animationAngle - var1.neighborChestNorth.animationAnglePrev) * var8;
                if (var13 > var12) {
                    var12 = var13;
                }
            }

            if (var1.neighborChestWest != null) {
                float var17 = var1.neighborChestWest.animationAnglePrev
                    + (var1.neighborChestWest.animationAngle - var1.neighborChestWest.animationAnglePrev) * var8;
                if (var17 > var12) {
                    var12 = var17;
                }
            }

            var12 = 1.0F - var12;
            var12 = 1.0F - var12 * var12 * var12;
            var14.lid.posX = -(var12 * (float) Math.PI / 2.0F);
            var14.renderParts();
            GL11.glDisable(32826);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}

