package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class PistonBaseRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselatePistonBase((PistonBaseBlock)var1, var2, false);
    }

    public void renderExtendedPistonBase(Block var1, BlockPos var2) {
        this.renderFaceAlways = true;
        this.tesselatePistonBase((PistonBaseBlock)var1, var2, true);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonBase(PistonBaseBlock var1, BlockPos var2, boolean var3) {
        int var4 = this.world.getBlockMetadata(var2);
        boolean var5 = var3 || (var4 & 8) != 0;
        Direction var6 = PistonBaseBlock.getFacing(var4);
        float var7 = 0.25F;
        if (var5) {
            if (var6 != null) {
                switch (var6) {
                    case DOWN:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.prepare(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case UP:
                        this.prepare(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                        break;
                    case NORTH:
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.prepare(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                        break;
                    case SOUTH:
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                        break;
                    case WEST:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.prepare(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case EAST:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.prepare(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
                }
            }

            var1.setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
            this.tesselateBlock(var1, var2);
            this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            var1.setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
        } else {
            if (var6 != null) {
                switch (var6) {
                    case DOWN:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_180;
                    case UP:
                    default:
                        break;
                    case NORTH:
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        break;
                    case SOUTH:
                        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_180;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_180;
                        break;
                    case WEST:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        break;
                    case EAST:
                        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
                        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                }
            }

            this.tesselateBlock(var1, var2);
            this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
            this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        }

        return true;
    }
}

