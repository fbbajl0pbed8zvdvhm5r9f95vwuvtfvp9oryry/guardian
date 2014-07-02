package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__FarmerHouse extends VillagePieces__VillagePiece {
    private boolean lowCeiling;
    private int tablePosition;

    public VillagePieces__FarmerHouse() {
    }

    public VillagePieces__FarmerHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.lowCeiling = var3.nextBoolean();
        this.tablePosition = var3.nextInt(3);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("T", this.tablePosition);
        var1.putBoolean("C", this.lowCeiling);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.tablePosition = var1.getInt("T");
        this.lowCeiling = var1.getBoolean("C");
    }

    public static VillagePieces__FarmerHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 4, 6, 5, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__FarmerHouse(var0, var7, var2, var8, var6)
            : null;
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

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 3, 0, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 2, 0, 3, Blocks.DIRT.defaultState(), Blocks.DIRT.defaultState(), false);
        if (this.lowCeiling) {
            this.fillWithOutline(var1, var3, 1, 4, 1, 2, 4, 3, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        } else {
            this.fillWithOutline(var1, var3, 1, 5, 1, 2, 5, 3, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        }

        this.setBlockState(var1, Blocks.LOG.defaultState(), 1, 4, 0, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 2, 4, 0, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 1, 4, 4, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 2, 4, 4, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 0, 4, 1, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 0, 4, 2, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 0, 4, 3, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 3, 4, 1, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 3, 4, 2, var3);
        this.setBlockState(var1, Blocks.LOG.defaultState(), 3, 4, 3, var3);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 3, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 3, 3, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 4, 0, 3, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 4, 3, 3, 4, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 1, 3, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 2, 3, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 3, 2, 2, var3);
        if (this.tablePosition > 0) {
            this.setBlockState(var1, Blocks.FENCE.defaultState(), this.tablePosition, 1, 3, var3);
            this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), this.tablePosition, 2, 3, var3);
        }

        this.setBlockState(var1, Blocks.AIR.defaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 1, 2, 0, var3);
        this.placeWoodenDoor(var1, var3, var2, 1, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
        if (this.getBlockState(var1, 1, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockState(var1, 1, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 0, -1, var3);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 4; var5++) {
                this.fillAirColumnUp(var1, var5, 6, var4, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE.defaultState(), var5, -1, var4, var3);
            }
        }

        this.spawnVillagers(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

