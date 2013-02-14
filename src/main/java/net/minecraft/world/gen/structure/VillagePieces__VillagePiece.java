package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.mob.passive.VillagerEntity;
import net.minecraft.world.World;

abstract class VillagePieces__VillagePiece extends StructurePiece {
    private int villageCount;
    protected VillagePieces__Start start;

    protected VillagePieces__VillagePiece(VillagePieces__Start var1, int var2) {
        super(var2);
        this.start = var1;
    }

    protected StructurePiece generatePieceLeft(VillagePieces__Start var1, List<StructurePiece> var2, Random var3, int var4, int var5) {
        switch (this.facing) {
            case 0:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, 1, this.getGenerationDepth()
                );
            case 1:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                );
            case 2:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var4, this.bounds.minZ + var5, 1, this.getGenerationDepth()
                );
            case 3:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.minZ - 1, 2, this.getGenerationDepth()
                );
            default:
                return null;
        }
    }

    protected StructurePiece generatePieceRight(VillagePieces__Start var1, List<StructurePiece> var2, Random var3, int var4, int var5) {
        switch (this.facing) {
            case 0:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, 3, this.getGenerationDepth()
                );
            case 1:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                );
            case 2:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var4, this.bounds.minZ + var5, 3, this.getGenerationDepth()
                );
            case 3:
                return VillagePieces.m_79518593(
                    var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var4, this.bounds.maxZ + 1, 0, this.getGenerationDepth()
                );
            default:
                return null;
        }
    }

    protected int updateHeight(World var1, StructureBox var2) {
        int var3 = 0;
        int var4 = 0;

        for (int var5 = this.bounds.minZ; var5 <= this.bounds.maxZ; var5++) {
            for (int var6 = this.bounds.minX; var6 <= this.bounds.maxX; var6++) {
                if (var2.contains(var6, 64, var5)) {
                    var3 += Math.max(var1.getSurfaceHeight(var6, var5), var1.dimension.getMinSpawnY());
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
                if (!var2.contains(var8, var9, var10)) {
                    break;
                }

                this.villageCount++;
                VillagerEntity var11 = new VillagerEntity(var1, this.getVillagerProfession(var7));
                var11.setPositionAndAngles(var8 + 0.5, var9, var10 + 0.5, 0.0F, 0.0F);
                var1.addEntity(var11);
            }
        }
    }

    protected int getVillagerProfession(int var1) {
        return 0;
    }

    protected int getBlockForVariant(int var1, int var2) {
        if (this.start.isDesertVillage) {
            if (var1 == Block.LOG.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.COBBLESTONE.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.PLANKS.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.OAK_STAIRS.id) {
                return Block.SANDSTONE_STAIRS.id;
            }

            if (var1 == Block.STONE_STAIRS.id) {
                return Block.SANDSTONE_STAIRS.id;
            }

            if (var1 == Block.GRAVEL.id) {
                return Block.SANDSTONE.id;
            }
        }

        return var1;
    }

    protected int getBlockMetadataForVariant(int var1, int var2) {
        if (this.start.isDesertVillage) {
            if (var1 == Block.LOG.id) {
                return 0;
            }

            if (var1 == Block.COBBLESTONE.id) {
                return 0;
            }

            if (var1 == Block.PLANKS.id) {
                return 2;
            }
        }

        return var2;
    }

    @Override
    protected void setBlockWithMetadata(World var1, int var2, int var3, int var4, int var5, int var6, StructureBox var7) {
        int var8 = this.getBlockForVariant(var2, var3);
        int var9 = this.getBlockMetadataForVariant(var2, var3);
        super.setBlockWithMetadata(var1, var8, var9, var4, var5, var6, var7);
    }

    @Override
    protected void fillWithOutline(
        World var1, StructureBox var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, boolean var11
    ) {
        int var12 = this.getBlockForVariant(var9, 0);
        int var13 = this.getBlockMetadataForVariant(var9, 0);
        int var14 = this.getBlockForVariant(var10, 0);
        int var15 = this.getBlockMetadataForVariant(var10, 0);
        super.fillWithOutline(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var14, var15, var11);
    }

    @Override
    protected void fillColumnDown(World var1, int var2, int var3, int var4, int var5, int var6, StructureBox var7) {
        int var8 = this.getBlockForVariant(var2, var3);
        int var9 = this.getBlockMetadataForVariant(var2, var3);
        super.fillColumnDown(var1, var8, var9, var4, var5, var6, var7);
    }
}

