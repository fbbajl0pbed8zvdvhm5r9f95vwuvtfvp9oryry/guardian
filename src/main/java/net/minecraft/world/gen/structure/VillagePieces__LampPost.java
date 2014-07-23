package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__LampPost extends VillagePieces__VillagePiece {
    public VillagePieces__LampPost() {
    }

    public VillagePieces__LampPost(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static StructureBox findSize(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6) {
        StructureBox var7 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 3, 4, 2, var6);
        return StructurePiece.getIntersectingPiece(var1, var7) != null ? null : var7;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 4 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 0, 0, 2, 3, 1, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 0, 0, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 2, 0, var3);
        this.setBlockState(var1, Blocks.WOOL.getStateFromMetadata(DyeColor.WHITE.getMetadata()), 1, 3, 0, var3);
        boolean var4 = this.facing == Direction.EAST || this.facing == Direction.NORTH;
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.clockwiseY()), var4 ? 2 : 0, 3, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 1, 3, 1, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.counterClockwiseY()), var4 ? 0 : 2, 3, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.getOpposite()), 1, 3, -1, var3);
        return true;
    }
}

