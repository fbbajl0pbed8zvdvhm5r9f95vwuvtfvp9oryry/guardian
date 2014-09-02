package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_43 extends class_53 {
    public class_43() {
    }

    public class_43(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
    }

    public static BlockBox method_97(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6) {
        BlockBox var7 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 3, 4, 2, var6);
        return StructurePiece.getOverlappingPiece(var1, var7) != null ? null : var7;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 4 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 0, 0, 2, 3, 1, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 0, 0, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 2, 0, var3);
        this.setBlockState(var1, Blocks.WOOL.stateFromData(DyeColor.WHITE.getSwappedId()), 1, 3, 0, var3);
        boolean var4 = this.facing == Direction.EAST || this.facing == Direction.NORTH;
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.rotateYClockwise()), var4 ? 2 : 0, 3, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing), 1, 3, 1, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.rotateYCounterclockwise()), var4 ? 0 : 2, 3, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.getOpposite()), 1, 3, -1, var3);
        return true;
    }
}

