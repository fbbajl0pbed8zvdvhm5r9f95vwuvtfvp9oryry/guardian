package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__PriestHouse extends VillagePieces__VillagePiece {
    public VillagePieces__PriestHouse() {
    }

    public VillagePieces__PriestHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__PriestHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 5, 12, 9, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__PriestHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 12 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 3, 7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 1, 3, 9, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 3, 0, 8, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 3, 10, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 10, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 10, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 0, 4, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 4, 4, 4, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 8, 3, 4, 8, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 4, 3, 10, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 5, 3, 5, 7, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 9, 0, 4, 9, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 4, 4, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 11, 2, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 11, 2, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 2, 11, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 2, 11, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 1, 1, 6, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 1, 1, 7, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 2, 1, 7, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 3, 1, 6, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 3, 1, 7, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 1, 6, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 3, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 1)), 1, 2, 7, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 0)), 3, 2, 7, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 6, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 7, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 6, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 7, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 6, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 7, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 6, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 7, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 3, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 3, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 3, 8, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.getOpposite()), 2, 4, 7, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.clockwiseY()), 1, 4, 6, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing.counterClockwiseY()), 3, 4, 6, var3);
        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 4, 5, var3);
        int var4 = this.postProcessBlockMetadata(Blocks.LADDER, 4);

        for (int var5 = 1; var5 <= 9; var5++) {
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var4), 3, var5, 3, var3);
        }

        this.setBlockState(var1, Blocks.AIR.defaultState(), 2, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 2, 2, 0, var3);
        this.placeWoodenDoor(var1, var3, var2, 2, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
        if (this.getBlockState(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockState(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        for (int var7 = 0; var7 < 9; var7++) {
            for (int var6 = 0; var6 < 5; var6++) {
                this.fillAirColumnUp(var1, var6, 12, var7, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE.defaultState(), var6, -1, var7, var3);
            }
        }

        this.spawnVillagers(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int getVillagerProfession(int var1, int var2) {
        return 2;
    }
}

