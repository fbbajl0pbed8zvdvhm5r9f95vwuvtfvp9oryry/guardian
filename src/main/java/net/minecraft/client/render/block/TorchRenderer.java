package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.TorchBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class TorchRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.renderTorch((TorchBlock)var1, var2);
    }

    public boolean renderTorch(TorchBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        var4.color(1.0F, 1.0F, 1.0F);
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        double var11 = 0.4F;
        double var13 = 0.5 - var11;
        double var15 = 0.2F;
        if (var3 == 1) {
            this.tesselateTorch(var1, var5 - var13, var7 + var15, var9, -var11, 0.0, 0);
        } else if (var3 == 2) {
            this.tesselateTorch(var1, var5 + var13, var7 + var15, var9, var11, 0.0, 0);
        } else if (var3 == 3) {
            this.tesselateTorch(var1, var5, var7 + var15, var9 - var13, 0.0, -var11, 0);
        } else if (var3 == 4) {
            this.tesselateTorch(var1, var5, var7 + var15, var9 + var13, 0.0, var11, 0);
        } else {
            this.tesselateTorch(var1, var5, var7, var9, 0.0, 0.0, 0);
        }

        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        this.tesselateTorch(var1, -0.5, -0.5, -0.5, 0.0, 0.0, 0);
        var4.end();
    }
}

