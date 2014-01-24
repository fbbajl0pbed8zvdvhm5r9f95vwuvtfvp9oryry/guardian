package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.client.render.block.DiodeRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ComparatorRenderer extends DiodeRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateComparator((ComparatorBlock)var1, var2);
    }

    private boolean tesselateComparator(ComparatorBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = Direction.byIdHorizontal(var4 & 3);
        double var6 = 0.0;
        double var8 = -0.1875;
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        Sprite var16;
        if (var1.isInCompareMode(var4)) {
            var16 = Blocks.REDSTONE_TORCH.getSprite(Direction.DOWN);
        } else {
            var8 -= 0.1875;
            var16 = Blocks.UNLIT_REDSTONE_TORCH.getSprite(Direction.DOWN);
        }

        switch (var5) {
            case SOUTH:
                var10 = -0.3125;
                var14 = 1.0;
                break;
            case NORTH:
                var10 = 0.3125;
                var14 = -1.0;
                break;
            case EAST:
                var6 = -0.3125;
                var12 = 1.0;
                break;
            case WEST:
                var6 = 0.3125;
                var12 = -1.0;
        }

        double var17 = var2.getX();
        double var19 = var2.getY();
        double var21 = var2.getZ();
        this.tesselateTorch(var1, var17 + 0.25 * var12 + 0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + 0.1875 * var12, 0.0, 0.0, var4);
        this.tesselateTorch(var1, var17 + 0.25 * var12 + -0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + -0.1875 * var12, 0.0, 0.0, var4);
        this.setForcedSprite(var16);
        this.tesselateTorch(var1, var17 + var6, var19 + var8, var21 + var10, 0.0, 0.0, var4);
        this.clearForcedSprite();
        super.tesselateDiodeBase(var1, var2, var5);
        return true;
    }
}

