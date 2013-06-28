package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

abstract class class_53 extends StructurePiece {
    private int field_101;
    protected class_50 field_6248;

    protected class_53(class_50 var1, int var2) {
        super(var2);
        this.field_6248 = var1;
    }

    protected StructurePiece method_108(class_50 var1, List var2, Random var3, int var4, int var5) {
        switch (this.field_65) {
            case 0:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + var4, this.boundingBox.minZ + var5, 1, this.getChainLength()
                );
            case 1:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX + var5, this.boundingBox.minY + var4, this.boundingBox.minZ - 1, 2, this.getChainLength()
                );
            case 2:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + var4, this.boundingBox.minZ + var5, 1, this.getChainLength()
                );
            case 3:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX + var5, this.boundingBox.minY + var4, this.boundingBox.minZ - 1, 2, this.getChainLength()
                );
            default:
                return null;
        }
    }

    protected StructurePiece method_112(class_50 var1, List var2, Random var3, int var4, int var5) {
        switch (this.field_65) {
            case 0:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + var4, this.boundingBox.minZ + var5, 3, this.getChainLength()
                );
            case 1:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX + var5, this.boundingBox.minY + var4, this.boundingBox.maxZ + 1, 0, this.getChainLength()
                );
            case 2:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + var4, this.boundingBox.minZ + var5, 3, this.getChainLength()
                );
            case 3:
                return VillagePieces.method_87(
                    var1, var2, var3, this.boundingBox.minX + var5, this.boundingBox.minY + var4, this.boundingBox.maxZ + 1, 0, this.getChainLength()
                );
            default:
                return null;
        }
    }

    protected int method_113(World var1, BlockBox var2) {
        int var3 = 0;
        int var4 = 0;

        for (int var5 = this.boundingBox.minZ; var5 <= this.boundingBox.maxZ; var5++) {
            for (int var6 = this.boundingBox.minX; var6 <= this.boundingBox.maxX; var6++) {
                if (var2.intersects(var6, 64, var5)) {
                    var3 += Math.max(var1.method_3708(var6, var5), var1.dimension.getAverageYLevel());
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
                if (!var2.intersects(var8, var9, var10)) {
                    break;
                }

                this.field_101++;
                VillagerEntity var11 = new VillagerEntity(var1, this.method_111(var7));
                var11.refreshPositionAndAngles(var8 + 0.5, var9, var10 + 0.5, 0.0F, 0.0F);
                var1.spawnEntity(var11);
            }
        }
    }

    protected int method_111(int var1) {
        return 0;
    }

    protected int method_114(int var1, int var2) {
        if (this.field_6248.field_93) {
            if (var1 == Block.LOG.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.STONE_BRICKS.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.PLANKS.id) {
                return Block.SANDSTONE.id;
            }

            if (var1 == Block.WOODEN_STAIRS.id) {
                return Block.SANDSTONE_STAIRS.id;
            }

            if (var1 == Block.STONE_STAIRS.id) {
                return Block.SANDSTONE_STAIRS.id;
            }

            if (var1 == Block.GRAVEL_BLOCK.id) {
                return Block.SANDSTONE.id;
            }
        }

        return var1;
    }

    protected int method_115(int var1, int var2) {
        if (this.field_6248.field_93) {
            if (var1 == Block.LOG.id) {
                return 0;
            }

            if (var1 == Block.STONE_BRICKS.id) {
                return 0;
            }

            if (var1 == Block.PLANKS.id) {
                return 2;
            }
        }

        return var2;
    }

    @Override
    protected void method_56(World var1, int var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        int var8 = this.method_114(var2, var3);
        int var9 = this.method_115(var2, var3);
        super.method_56(var1, var8, var9, var4, var5, var6, var7);
    }

    @Override
    protected void method_62(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, boolean var11) {
        int var12 = this.method_114(var9, 0);
        int var13 = this.method_115(var9, 0);
        int var14 = this.method_114(var10, 0);
        int var15 = this.method_115(var10, 0);
        super.method_61(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var14, var15, var11);
    }

    @Override
    protected void method_72(World var1, int var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        int var8 = this.method_114(var2, var3);
        int var9 = this.method_115(var2, var3);
        super.method_72(var1, var8, var9, var4, var5, var6, var7);
    }
}

