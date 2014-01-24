package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class RepeaterRenderer extends DiodeRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateRepeater((RepeaterBlock)var1, var2);
    }

    private boolean tesselateRepeater(RepeaterBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Direction var4 = Direction.byIdHorizontal(var3 & 3);
        int var5 = (var3 & 12) >> 2;
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        double var7 = -0.1875;
        boolean var9 = var1.isLocked(this.world, var2, var3);
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        switch (var4) {
            case SOUTH:
                var16 = -0.3125;
                var12 = RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case NORTH:
                var16 = 0.3125;
                var12 = -RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case EAST:
                var14 = -0.3125;
                var10 = RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case WEST:
                var14 = 0.3125;
                var10 = -RepeaterBlock.RANDOM_DISPLAY[var5];
        }

        double var18 = var2.getX();
        double var20 = var2.getY();
        double var22 = var2.getZ();
        if (!var9) {
            this.tesselateTorch(var1, var18 + var10, var20 + var7, var22 + var12, 0.0, 0.0, 0);
        } else {
            Sprite var24 = this.getTopSprite(Blocks.BEDROCK);
            this.setForcedSprite(var24);
            float var25 = 2.0F;
            float var26 = 14.0F;
            float var27 = 7.0F;
            float var28 = 9.0F;
            switch (var4) {
                case EAST:
                case WEST:
                    var25 = 7.0F;
                    var26 = 9.0F;
                    var27 = 2.0F;
                    var28 = 14.0F;
                case SOUTH:
                case NORTH:
                default:
                    this.prepare(var25 / 16.0F + var10, 0.125, var27 / 16.0F + var12, var26 / 16.0F + var10, 0.25, var28 / 16.0F + var12);
                    double var29 = var24.getU(var25);
                    double var31 = var24.getV(var27);
                    double var33 = var24.getU(var26);
                    double var35 = var24.getV(var28);
                    var6.vertex(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var29, var31);
                    var6.vertex(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var29, var35);
                    var6.vertex(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var33, var35);
                    var6.vertex(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var33, var31);
                    this.tesselateBlock(var1, var2);
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.clearForcedSprite();
            }
        }

        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        this.tesselateTorch(var1, var18 + var14, var20 + var7, var22 + var16, 0.0, 0.0, 0);
        super.tesselateDiode(var1, var2);
        return true;
    }
}

