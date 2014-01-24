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
                        this.northFaceRotation = 3;
                        this.southFaceRotation = 3;
                        this.westFaceRotation = 3;
                        this.eastFaceRotation = 3;
                        this.prepare(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case UP:
                        this.prepare(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                        break;
                    case NORTH:
                        this.westFaceRotation = 1;
                        this.eastFaceRotation = 2;
                        this.prepare(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                        break;
                    case SOUTH:
                        this.westFaceRotation = 2;
                        this.eastFaceRotation = 1;
                        this.topFaceRotation = 3;
                        this.bottomFaceRotation = 3;
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                        break;
                    case WEST:
                        this.northFaceRotation = 1;
                        this.southFaceRotation = 2;
                        this.topFaceRotation = 2;
                        this.bottomFaceRotation = 1;
                        this.prepare(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case EAST:
                        this.northFaceRotation = 2;
                        this.southFaceRotation = 1;
                        this.topFaceRotation = 1;
                        this.bottomFaceRotation = 2;
                        this.prepare(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
                }
            }

            var1.setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
            this.tesselateBlock(var1, var2);
            this.northFaceRotation = 0;
            this.southFaceRotation = 0;
            this.westFaceRotation = 0;
            this.eastFaceRotation = 0;
            this.topFaceRotation = 0;
            this.bottomFaceRotation = 0;
            this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            var1.setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
        } else {
            if (var6 != null) {
                switch (var6) {
                    case DOWN:
                        this.northFaceRotation = 3;
                        this.southFaceRotation = 3;
                        this.westFaceRotation = 3;
                        this.eastFaceRotation = 3;
                    case UP:
                    default:
                        break;
                    case NORTH:
                        this.westFaceRotation = 1;
                        this.eastFaceRotation = 2;
                        break;
                    case SOUTH:
                        this.westFaceRotation = 2;
                        this.eastFaceRotation = 1;
                        this.topFaceRotation = 3;
                        this.bottomFaceRotation = 3;
                        break;
                    case WEST:
                        this.northFaceRotation = 1;
                        this.southFaceRotation = 2;
                        this.topFaceRotation = 2;
                        this.bottomFaceRotation = 1;
                        break;
                    case EAST:
                        this.northFaceRotation = 2;
                        this.southFaceRotation = 1;
                        this.topFaceRotation = 1;
                        this.bottomFaceRotation = 2;
                }
            }

            this.tesselateBlock(var1, var2);
            this.northFaceRotation = 0;
            this.southFaceRotation = 0;
            this.westFaceRotation = 0;
            this.eastFaceRotation = 0;
            this.topFaceRotation = 0;
            this.bottomFaceRotation = 0;
        }

        return true;
    }
}

