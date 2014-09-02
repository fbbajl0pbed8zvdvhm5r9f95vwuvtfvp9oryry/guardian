package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_46 extends class_53 {
    private boolean field_84;

    public class_46() {
    }

    public class_46(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
        this.field_84 = var3.nextBoolean();
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Terrace", this.field_84);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_84 = var1.getBoolean("Terrace");
    }

    public static class_46 method_101(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return StructurePiece.getOverlappingPiece(var1, var8) != null ? null : new class_46(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 0, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 4, 4, 4, Blocks.LOG.getDefaultState(), Blocks.LOG.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 1, 3, 4, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 1, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 2, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 3, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 1, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 2, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 3, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 1, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 2, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 3, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 1, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 2, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 3, 4, var3);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 3, 3, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 2, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 1, 2, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 1, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 2, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 3, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 3, 2, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 3, 1, 0, var3);
        if (this.getBlockAt(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 3, 3, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        if (this.field_84) {
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 0, 5, 0, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 5, 0, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 2, 5, 0, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 3, 5, 0, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 5, 0, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 0, 5, 4, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 1, 5, 4, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 2, 5, 4, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 3, 5, 4, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 5, 4, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 5, 1, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 5, 2, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 5, 3, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 0, 5, 1, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 0, 5, 2, var3);
            this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 0, 5, 3, var3);
        }

        if (this.field_84) {
            int var4 = this.getData(Blocks.LADDER, 3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var4), 3, 1, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var4), 3, 2, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var4), 3, 3, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var4), 3, 4, 3, var3);
        }

        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing), 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.clearBlocksUpwards(var1, var5, 6, var6, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var5, -1, var6, var3);
            }
        }

        this.method_109(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

