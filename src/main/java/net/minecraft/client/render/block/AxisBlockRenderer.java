package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class AxisBlockRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        int var3 = this.world.getBlockMetadata(var2);
        int var4 = var3 & 12;
        if (var4 == 4) {
            this.northFaceRotation = 1;
            this.southFaceRotation = 1;
            this.topFaceRotation = 1;
            this.bottomFaceRotation = 1;
        } else if (var4 == 8) {
            this.westFaceRotation = 1;
            this.eastFaceRotation = 1;
        }

        boolean var5 = this.tesselateBlock(var1, var2);
        this.westFaceRotation = 0;
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return var5;
    }
}

