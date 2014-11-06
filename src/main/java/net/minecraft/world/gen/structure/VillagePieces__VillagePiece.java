package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandstoneBlock__Type;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

abstract class VillagePieces__VillagePiece extends StructurePiece {
    protected int hpos = -1;
    private int villageCount;
    private boolean desert;

    public VillagePieces__VillagePiece() {
    }

    protected VillagePieces__VillagePiece(VillagePieces__Start var1, int var2) {
        super(var2);
        if (var1 != null) {
            this.desert = var1.isDesertVillage;
        }
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        var1.putInt("HPos", this.hpos);
        var1.putInt("VCount", this.villageCount);
        var1.putBoolean("Desert", this.desert);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        this.hpos = var1.getInt("HPos");
        this.villageCount = var1.getInt("VCount");
        this.desert = var1.getBoolean("Desert");
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceLeft(VillagePieces__Start var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.WEST, this.getGenerationDepth()
                    );
                case SOUTH:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.WEST, this.getGenerationDepth()
                    );
                case WEST:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                    );
                case EAST:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, Direction.NORTH, this.getGenerationDepth()
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece generatePieceRight(VillagePieces__Start var1, List var2, Random var3, int var4, int var5) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.EAST, this.getGenerationDepth()
                    );
                case SOUTH:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, Direction.EAST, this.getGenerationDepth()
                    );
                case WEST:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                    );
                case EAST:
                    return VillagePieces.m_79518593(
                        var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, Direction.SOUTH, this.getGenerationDepth()
                    );
            }
        }

        return null;
    }

    protected int updateHeight(World var1, StructureBox var2) {
        int var3 = 0;
        int var4 = 0;
        BlockPos__Mutable var5 = new BlockPos__Mutable();

        for (int var6 = this.bounds.minZ; var6 <= this.bounds.maxZ; var6++) {
            for (int var7 = this.bounds.minX; var7 <= this.bounds.maxX; var7++) {
                var5.set(var7, 64, var6);
                if (var2.contains(var5)) {
                    var3 += Math.max(var1.getSurfaceHeight(var5).getY(), var1.dimension.getMinSpawnY());
                    var4++;
                }
            }
        }

        return var4 == 0 ? -1 : var3 / var4;
    }

    protected static boolean isValidBounds(StructureBox var0) {
        return var0 != null && var0.minY > 10;
    }

    protected void spawnVillagers(World var1, StructureBox var2, int var3, int var4, int var5, int var6) {
        if (this.villageCount < var6) {
            for (int var7 = this.villageCount; var7 < var6; var7++) {
                int var8 = this.transformX(var3 + var7, var5);
                int var9 = this.transformY(var4);
                int var10 = this.transformZ(var3 + var7, var5);
                if (!var2.contains(new BlockPos(var8, var9, var10))) {
                    break;
                }

                this.villageCount++;
                VillagerEntity var11 = new VillagerEntity(var1);
                var11.setPositionAndAngles(var8 + 0.5, var9, var10 + 0.5, 0.0F, 0.0F);
                var11.initialize(var1.getLocalDifficulty(new BlockPos(var11)), null);
                var11.setProfession(this.getVillagerProfession(var7, var11.getProfession()));
                var1.addEntity(var11);
            }
        }
    }

    protected int getVillagerProfession(int var1, int var2) {
        return var2;
    }

    protected BlockState getBlockForVariant(BlockState var1) {
        if (this.desert) {
            if (var1.getBlock() == Blocks.LOG || var1.getBlock() == Blocks.LOG2) {
                return Blocks.SANDSTONE.defaultState();
            }

            if (var1.getBlock() == Blocks.COBBLESTONE) {
                return Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.DEFAULT.getId());
            }

            if (var1.getBlock() == Blocks.PLANKS) {
                return Blocks.SANDSTONE.getStateFromMetadata(SandstoneBlock__Type.SMOOTH.getId());
            }

            if (var1.getBlock() == Blocks.OAK_STAIRS) {
                return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, var1.get(StairsBlock.FACING));
            }

            if (var1.getBlock() == Blocks.STONE_STAIRS) {
                return Blocks.SANDSTONE_STAIRS.defaultState().set(StairsBlock.FACING, var1.get(StairsBlock.FACING));
            }

            if (var1.getBlock() == Blocks.GRAVEL) {
                return Blocks.SANDSTONE.defaultState();
            }
        }

        return var1;
    }

    @Override
    protected void setBlockState(World var1, BlockState var2, int var3, int var4, int var5, StructureBox var6) {
        BlockState var7 = this.getBlockForVariant(var2);
        super.setBlockState(var1, var7, var3, var4, var5, var6);
    }

    @Override
    protected void fillWithOutline(
        World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, BlockState var9, BlockState var10, boolean var11
    ) {
        BlockState var12 = this.getBlockForVariant(var9);
        BlockState var13 = this.getBlockForVariant(var10);
        super.fillWithOutline(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var11);
    }

    @Override
    protected void fillColumnDown(World var1, BlockState var2, int var3, int var4, int var5, StructureBox var6) {
        BlockState var7 = this.getBlockForVariant(var2);
        super.fillColumnDown(var1, var7, var3, var4, var5, var6);
    }

    protected void setDesert(boolean var1) {
        this.desert = var1;
    }
}

