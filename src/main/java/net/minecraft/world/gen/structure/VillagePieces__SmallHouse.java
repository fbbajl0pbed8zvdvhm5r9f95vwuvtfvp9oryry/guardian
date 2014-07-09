package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__SmallHouse extends VillagePieces__VillagePiece {
    private boolean terrace;

    public VillagePieces__SmallHouse() {
    }

    public VillagePieces__SmallHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.terrace = var3.nextBoolean();
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Terrace", this.terrace);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.terrace = var1.getBoolean("Terrace");
    }

    public static VillagePieces__SmallHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return StructurePiece.getIntersectingPiece(var1, var8) != null ? null : new VillagePieces__SmallHouse(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 0, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 4, 4, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 1, 3, 4, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 1, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 2, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 3, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 1, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 2, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 3, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 1, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 2, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 0, 3, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 1, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 2, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 4, 3, 4, var3);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 3, 3, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 2, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 1, 2, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 1, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 2, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 3, 3, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 3, 2, 0, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 3, 1, 0, var3);
        if (this.getBlockState(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockState(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        if (this.terrace) {
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 0, 5, 0, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 5, 0, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 2, 5, 0, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 3, 5, 0, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 5, 0, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 0, 5, 4, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 1, 5, 4, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 2, 5, 4, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 3, 5, 4, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 5, 4, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 5, 1, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 5, 2, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 5, 3, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 0, 5, 1, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 0, 5, 2, var3);
            this.setBlockState(var1, Blocks.FENCE.defaultState(), 0, 5, 3, var3);
        }

        if (this.terrace) {
            int var4 = this.postProcessBlockMetadata(Blocks.LADDER, 3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var4), 3, 1, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var4), 3, 2, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var4), 3, 3, 3, var3);
            this.setBlockState(var1, Blocks.LADDER.getStateFromMetadata(var4), 3, 4, 3, var3);
        }

        this.setBlockState(var1, Blocks.TORCH.defaultState().set(TorchBlock.FACING, this.facing), 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.fillAirColumnUp(var1, var5, 6, var6, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE.defaultState(), var5, -1, var6, var3);
            }
        }

        this.spawnVillagers(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

