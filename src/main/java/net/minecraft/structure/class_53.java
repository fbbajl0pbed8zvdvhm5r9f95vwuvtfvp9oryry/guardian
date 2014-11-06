package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.class_2211;
import net.minecraft.class_2553;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

abstract class class_53 extends StructurePiece {
    protected int field_6249 = -1;
    private int field_101;
    private boolean field_6248;

    public class_53() {
    }

    protected class_53(class_50 var1, int var2) {
        super(var2);
        if (var1 != null) {
            this.field_6248 = var1.field_93;
        }
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putInt("HPos", this.field_6249);
        var1.putInt("VCount", this.field_101);
        var1.putBoolean("Desert", this.field_6248);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_6249 = var1.getInt("HPos");
        this.field_101 = var1.getInt("VCount");
        this.field_6248 = var1.getBoolean("Desert");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9280(class_50 var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength()
                    );
                case SOUTH:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength()
                    );
                case WEST:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
                case EAST:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9282(class_50 var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength()
                    );
                case SOUTH:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength()
                    );
                case WEST:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
                case EAST:
                    return VillagePieces.method_87(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength()
                    );
            }
        }

        return null;
    }

    protected int method_113(World var1, BlockBox var2) {
        int var3 = 0;
        int var4 = 0;
        class_2553 var5 = new class_2553();

        for (int var6 = this.boundingBox.minZ; var6 <= this.boundingBox.maxZ; var6++) {
            for (int var7 = this.boundingBox.minX; var7 <= this.boundingBox.maxX; var7++) {
                var5.method_10512(var7, 64, var6);
                if (var2.contains(var5)) {
                    var3 += Math.max(var1.getTopPosition(var5).getY(), var1.dimension.getAverageYLevel());
                    var4++;
                }
            }
        }

        return var4 == 0 ? -1 : var3 / var4;
    }

    protected static boolean method_110(BlockBox var0) {
        return var0 != null && var0.minY > 10;
    }

    protected void method_109(World var1, BlockBox var2, int var3, int var4, int var5, int var6) {
        if (this.field_101 < var6) {
            for (int var7 = this.field_101; var7 < var6; var7++) {
                int var8 = this.applyXTransform(var3 + var7, var5);
                int var9 = this.applyYTransform(var4);
                int var10 = this.applyZTransform(var3 + var7, var5);
                if (!var2.contains(new BlockPos(var8, var9, var10))) {
                    break;
                }

                this.field_101++;
                VillagerEntity var11 = new VillagerEntity(var1);
                var11.refreshPositionAndAngles(var8 + 0.5, var9, var10 + 0.5, 0.0F, 0.0F);
                var11.initialize(var1.getLocalDifficulty(new BlockPos(var11)), null);
                var11.setProfession(this.method_111(var7, var11.profession()));
                var1.spawnEntity(var11);
            }
        }
    }

    protected int method_111(int var1, int var2) {
        return var2;
    }

    protected BlockState method_9279(BlockState var1) {
        if (this.field_6248) {
            if (var1.getBlock() == Blocks.LOG || var1.getBlock() == Blocks.LOG2) {
                return Blocks.SANDSTONE.getDefaultState();
            }

            if (var1.getBlock() == Blocks.COBBLESTONE) {
                return Blocks.SANDSTONE.stateFromData(class_2211.DEFAULT.method_8892());
            }

            if (var1.getBlock() == Blocks.PLANKS) {
                return Blocks.SANDSTONE.stateFromData(class_2211.SMOOTH.method_8892());
            }

            if (var1.getBlock() == Blocks.WOODEN_STAIRS) {
                return Blocks.SANDSTONE_STAIRS.getDefaultState().with(StairsBlock.FACING, var1.get(StairsBlock.FACING));
            }

            if (var1.getBlock() == Blocks.STONE_STAIRS) {
                return Blocks.SANDSTONE_STAIRS.getDefaultState().with(StairsBlock.FACING, var1.get(StairsBlock.FACING));
            }

            if (var1.getBlock() == Blocks.GRAVEL) {
                return Blocks.SANDSTONE.getDefaultState();
            }
        }

        return var1;
    }

    @Override
    protected void setBlockState(World var1, BlockState var2, int var3, int var4, int var5, BlockBox var6) {
        BlockState var7 = this.method_9279(var2);
        super.setBlockState(var1, var7, var3, var4, var5, var6);
    }

    @Override
    protected void fillWithOutline(
        World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, BlockState var9, BlockState var10, boolean var11
    ) {
        BlockState var12 = this.method_9279(var9);
        BlockState var13 = this.method_9279(var10);
        super.fillWithOutline(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var11);
    }

    @Override
    protected void fillAirAndLiquidsDownwards(World var1, BlockState var2, int var3, int var4, int var5, BlockBox var6) {
        BlockState var7 = this.method_9279(var2);
        super.fillAirAndLiquidsDownwards(var1, var7, var3, var4, var5, var6);
    }

    protected void method_9281(boolean var1) {
        this.field_6248 = var1;
    }
}

