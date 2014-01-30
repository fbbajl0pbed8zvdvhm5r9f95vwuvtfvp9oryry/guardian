package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CauldronRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateCauldron((CauldronBlock)var1, var2);
    }

    private boolean tesselateCauldron(CauldronBlock var1, BlockPos var2) {
        this.tesselateBlock(var1, var2);
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        double var19 = var2.getX();
        double var20 = var2.getY();
        double var12 = var2.getZ();
        Sprite var14 = var1.getSprite(Direction.NORTH);
        float var15 = 0.125F;
        this.tesselateFace(var19 - 1.0 + var15, var20, var12, var14, Direction.EAST);
        this.tesselateFace(var19 + 1.0 - var15, var20, var12, var14, Direction.WEST);
        this.tesselateFace(var19, var20, var12 - 1.0 + var15, var14, Direction.SOUTH);
        this.tesselateFace(var19, var20, var12 + 1.0 - var15, var14, Direction.NORTH);
        Sprite var16 = CauldronBlock.getHorizontalSprite("inner");
        this.tesselateFace(var19, var20 - 1.0 + 0.25, var12, var16, Direction.UP);
        this.tesselateFace(var19, var20 + 1.0 - 0.75, var12, var16, Direction.DOWN);
        int var17 = this.world.getBlockMetadata(var2);
        if (var17 > 0) {
            Sprite var18 = LiquidBlock.getSprite("water_still");
            this.tesselateFace(var19, var20 - 1.0 + CauldronBlock.getHeightOfLevel(var17), var12, var18, Direction.UP);
        }

        return true;
    }
}

