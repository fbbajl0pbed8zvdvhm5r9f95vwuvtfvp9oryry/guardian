package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class FlowerPotRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateFlowerPot((FlowerPotBlock)var1, var2);
    }

    private boolean tesselateFlowerPot(FlowerPotBlock var1, BlockPos var2) {
        this.tesselateBlock(var1, var2);
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        Sprite var5 = this.getSprite(var1, Direction.DOWN);
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var3.color(var6, var7, var8);
        double var29 = var2.getX();
        double var30 = var2.getY();
        double var13 = var2.getZ();
        float var15 = 0.1865F;
        this.tesselateFace(var29 - 0.5 + var15, var30, var13, var5, Direction.EAST);
        this.tesselateFace(var29 + 0.5 - var15, var30, var13, var5, Direction.WEST);
        this.tesselateFace(var29, var30, var13 - 0.5 + var15, var5, Direction.SOUTH);
        this.tesselateFace(var29, var30, var13 + 0.5 - var15, var5, Direction.NORTH);
        this.tesselateFace(var29, var30 - 0.5 + var15 + 0.1875, var13, this.getTopSprite(Blocks.DIRT), Direction.UP);
        BlockEntity var16 = this.world.getBlockEntity(var2);
        if (var16 != null && var16 instanceof FlowerPotBlockEntity) {
            Item var17 = ((FlowerPotBlockEntity)var16).getPlant();
            int var18 = ((FlowerPotBlockEntity)var16).getMetadata();
            if (var17 instanceof BlockItem) {
                Block var19 = Block.byItem(var17);
                int var20 = var19.getRenderType();
                float var21 = 0.0F;
                float var22 = 4.0F;
                float var23 = 0.0F;
                var3.addOffset(var21 / 16.0F, var22 / 16.0F, var23 / 16.0F);
                var4 = var19.getColor(this.world, var2);
                if (var4 != 16777215) {
                    var6 = (var4 >> 16 & 0xFF) / 255.0F;
                    var7 = (var4 >> 8 & 0xFF) / 255.0F;
                    var8 = (var4 & 0xFF) / 255.0F;
                    var3.color(var6, var7, var8);
                }

                if (var20 == 43) {
                    this.tesselateCross(this.getSprite(var19, Direction.DOWN, var18), var29, var30, var13, 0.75F);
                } else if (var20 == 43) {
                    this.renderFaceAlways = true;
                    float var24 = 0.125F;
                    this.prepare(0.5F - var24, 0.0, 0.5F - var24, 0.5F + var24, 0.25, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.prepare(0.5F - var24, 0.25, 0.5F - var24, 0.5F + var24, 0.5, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.prepare(0.5F - var24, 0.5, 0.5F - var24, 0.5F + var24, 0.75, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.renderFaceAlways = false;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                var3.addOffset(-var21 / 16.0F, -var22 / 16.0F, -var23 / 16.0F);
            }
        }

        return true;
    }
}

