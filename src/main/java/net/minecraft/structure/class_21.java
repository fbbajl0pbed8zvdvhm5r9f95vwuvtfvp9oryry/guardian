package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_21 extends class_31 {
    private boolean field_44;

    public class_21() {
    }

    public class_21(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Mob", this.field_44);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_44 = var1.getBoolean("Mob");
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        if (var1 != null) {
            ((class_27)var1).field_52 = this;
        }
    }

    public static class_21 method_32(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -4, -1, 0, 11, 8, 16, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_21(var6, var1, var7, var5) : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_64(var1, var3, 0, 0, 0, 10, 7, 15, false, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, class_32.GRATES, 4, 1, 0);
        int var4 = 6;
        this.method_64(var1, var3, 1, var4, 1, 1, var4, 14, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 9, var4, 1, 9, var4, 14, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 2, var4, 1, 8, var4, 2, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 2, var4, 14, 8, var4, 14, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 1, 1, 1, 2, 1, 4, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 8, 1, 1, 9, 1, 4, false, var2, StrongholdPieces.method_21());
        this.fillWithOutline(var1, var3, 1, 1, 1, 1, 1, 3, Blocks.FLOWING_LAVA.getDefaultState(), Blocks.FLOWING_LAVA.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 9, 1, 1, 9, 1, 3, Blocks.FLOWING_LAVA.getDefaultState(), Blocks.FLOWING_LAVA.getDefaultState(), false);
        this.method_64(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, StrongholdPieces.method_21());
        this.fillWithOutline(var1, var3, 4, 1, 9, 6, 1, 11, Blocks.FLOWING_LAVA.getDefaultState(), Blocks.FLOWING_LAVA.getDefaultState(), false);

        for (byte var5 = 3; var5 < 14; var5 += 2) {
            this.fillWithOutline(var1, var3, 0, 3, var5, 0, 4, var5, Blocks.IRON_BARS.getDefaultState(), Blocks.IRON_BARS.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 10, 3, var5, 10, 4, var5, Blocks.IRON_BARS.getDefaultState(), Blocks.IRON_BARS.getDefaultState(), false);
        }

        for (byte var13 = 2; var13 < 9; var13 += 2) {
            this.fillWithOutline(var1, var3, var13, 3, 15, var13, 4, 15, Blocks.IRON_BARS.getDefaultState(), Blocks.IRON_BARS.getDefaultState(), false);
        }

        int var14 = this.getData(Blocks.STONE_BRICK_STAIRS, 3);
        this.method_64(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, StrongholdPieces.method_21());

        for (int var6 = 4; var6 <= 6; var6++) {
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.stateFromData(var14), var6, 1, 4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.stateFromData(var14), var6, 2, 5, var3);
            this.setBlockState(var1, Blocks.STONE_BRICK_STAIRS.stateFromData(var14), var6, 3, 6, var3);
        }

        int var15 = Direction.NORTH.getHorizontal();
        int var7 = Direction.SOUTH.getHorizontal();
        int var8 = Direction.EAST.getHorizontal();
        int var9 = Direction.WEST.getHorizontal();
        if (this.facing != null) {
            switch (this.facing) {
                case SOUTH:
                    var15 = Direction.SOUTH.getHorizontal();
                    var7 = Direction.NORTH.getHorizontal();
                    break;
                case WEST:
                    var15 = Direction.WEST.getHorizontal();
                    var7 = Direction.EAST.getHorizontal();
                    var8 = Direction.SOUTH.getHorizontal();
                    var9 = Direction.NORTH.getHorizontal();
                    break;
                case EAST:
                    var15 = Direction.EAST.getHorizontal();
                    var7 = Direction.WEST.getHorizontal();
                    var8 = Direction.SOUTH.getHorizontal();
                    var9 = Direction.NORTH.getHorizontal();
            }
        }

        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var15).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 4, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var15).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 5, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var15).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 6, 3, 8, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var7).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 4, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var7).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 5, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var7).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 6, 3, 12, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var8).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 9, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var8).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 10, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var8).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 3, 3, 11, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var9).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 9, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var9).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 10, var3);
        this.setBlockState(var1, Blocks.END_PORTAL_FRAME.stateFromData(var9).with(EndPortalFrameBlock.EYE, var2.nextFloat() > 0.9F), 7, 3, 11, var3);
        if (!this.field_44) {
            var4 = this.applyYTransform(3);
            BlockPos var10 = new BlockPos(this.applyXTransform(5, 6), var4, this.applyZTransform(5, 6));
            if (var3.contains(var10)) {
                this.field_44 = true;
                var1.setBlockState(var10, Blocks.SPAWNER.getDefaultState(), 2);
                BlockEntity var11 = var1.getBlockEntity(var10);
                if (var11 instanceof MobSpawnerBlockEntity) {
                    ((MobSpawnerBlockEntity)var11).getLogic().setEntityId("Silverfish");
                }
            }
        }

        return true;
    }
}

