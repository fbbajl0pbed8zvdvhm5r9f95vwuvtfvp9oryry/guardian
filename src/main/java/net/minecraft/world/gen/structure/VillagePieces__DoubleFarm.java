package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VillagePieces__DoubleFarm extends VillagePieces__VillagePiece {
    private Block crop1;
    private Block crop2;
    private Block crop3;
    private Block crop4;

    public VillagePieces__DoubleFarm() {
    }

    public VillagePieces__DoubleFarm(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
        this.crop1 = this.pickCrop(var3);
        this.crop2 = this.pickCrop(var3);
        this.crop3 = this.pickCrop(var3);
        this.crop4 = this.pickCrop(var3);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("CA", Block.REGISTRY.getId(this.crop1));
        var1.putInt("CB", Block.REGISTRY.getId(this.crop2));
        var1.putInt("CC", Block.REGISTRY.getId(this.crop3));
        var1.putInt("CD", Block.REGISTRY.getId(this.crop4));
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.crop1 = Block.byId(var1.getInt("CA"));
        this.crop2 = Block.byId(var1.getInt("CB"));
        this.crop3 = Block.byId(var1.getInt("CC"));
        this.crop4 = Block.byId(var1.getInt("CD"));
    }

    private Block pickCrop(Random var1) {
        switch (var1.nextInt(5)) {
            case 0:
                return Blocks.CARROTS;
            case 1:
                return Blocks.POTATOES;
            default:
                return Blocks.WHEAT;
        }
    }

    public static VillagePieces__DoubleFarm of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 13, 4, 9, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__DoubleFarm(var0, var7, var2, var8, var6)
            : null;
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

        this.fillWithOutline(var1, var3, 0, 1, 0, 12, 4, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 7, 0, 1, 8, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 10, 0, 1, 11, 0, 7, Blocks.FARMLAND.defaultState(), Blocks.FARMLAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 0, 0, 6, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 12, 0, 0, 12, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 11, 0, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 8, 11, 0, 8, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 0, 1, 9, 0, 7, Blocks.WATER.defaultState(), Blocks.WATER.defaultState(), false);

        for (int var4 = 1; var4 <= 7; var4++) {
            this.setBlockState(var1, this.crop1.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 1, 1, var4, var3);
            this.setBlockState(var1, this.crop1.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 2, 1, var4, var3);
            this.setBlockState(var1, this.crop2.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 4, 1, var4, var3);
            this.setBlockState(var1, this.crop2.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 5, 1, var4, var3);
            this.setBlockState(var1, this.crop3.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 7, 1, var4, var3);
            this.setBlockState(var1, this.crop3.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 8, 1, var4, var3);
            this.setBlockState(var1, this.crop4.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 10, 1, var4, var3);
            this.setBlockState(var1, this.crop4.getStateFromMetadata(MathHelper.nextInt(var2, 2, 7)), 11, 1, var4, var3);
        }

        for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 13; var5++) {
                this.fillAirColumnUp(var1, var5, 4, var6, var3);
                this.fillColumnDown(var1, Blocks.DIRT.defaultState(), var5, -1, var6, var3);
            }
        }

        return true;
    }
}

