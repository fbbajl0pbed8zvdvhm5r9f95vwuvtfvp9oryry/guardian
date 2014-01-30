package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class EndPortalFrameRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateEndPortalFrame((EndPortalFrameBlock)var1, var2);
    }

    private boolean tesselateEndPortalFrame(EndPortalFrameBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Direction var4 = Direction.byIdHorizontal(var3 & 3);
        if (var4 == Direction.SOUTH) {
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_180;
        } else if (var4 == Direction.EAST) {
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
        } else if (var4 == Direction.WEST) {
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CCW;
        }

        if (!EndPortalFrameBlock.hasEye(var3)) {
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2);
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            return true;
        } else {
            this.renderFaceAlways = true;
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2);
            this.setForcedSprite(var1.getEye());
            this.prepare(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2);
            this.renderFaceAlways = false;
            this.clearForcedSprite();
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            return true;
        }
    }
}

