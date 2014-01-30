package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class AxisBlockRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        int var3 = this.world.getBlockMetadata(var2);
        int var4 = var3 & 12;
        if (var4 == 4) {
            this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
            this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
            this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CW;
        } else if (var4 == 8) {
            this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CW;
            this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CW;
        }

        boolean var5 = this.tesselateBlock(var1, var2);
        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        return var5;
    }
}

