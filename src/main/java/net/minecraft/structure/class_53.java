package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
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

    protected Block method_6573(Block var1, int var2) {
        if (this.field_6248) {
            if (var1 == Blocks.LOG || var1 == Blocks.LOG2) {
                return Blocks.SANDSTONE;
            }

            if (var1 == Blocks.COBBLESTONE) {
                return Blocks.SANDSTONE;
            }

            if (var1 == Blocks.PLANKS) {
                return Blocks.SANDSTONE;
            }

            if (var1 == Blocks.WOODEN_STAIRS) {
                return Blocks.SANDSTONE_STAIRS;
            }

            if (var1 == Blocks.STONE_STAIRS) {
                return Blocks.SANDSTONE_STAIRS;
            }

            if (var1 == Blocks.GRAVEL) {
                return Blocks.SANDSTONE;
            }
        }

        return var1;
    }

    protected int method_6574(Block var1, int var2) {
        if (this.field_6248) {
            if (var1 == Blocks.LOG || var1 == Blocks.LOG2) {
                return 0;
            }

            if (var1 == Blocks.COBBLESTONE) {
                return 0;
            }

            if (var1 == Blocks.PLANKS) {
                return 2;
            }
        }

        return var2;
    }

    @Override
    protected void method_56(World var1, Block var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        Block var8 = this.method_6573(var2, var3);
        int var9 = this.method_6574(var2, var3);
        super.method_56(var1, var8, var9, var4, var5, var6, var7);
    }

    @Override
    protected void method_62(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, Block var10, boolean var11) {
        Block var12 = this.method_6573(var9, 0);
        int var13 = this.method_6574(var9, 0);
        Block var14 = this.method_6573(var10, 0);
        int var15 = this.method_6574(var10, 0);
        super.method_6568(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var14, var15, var11);
    }

    @Override
    protected void method_72(World var1, Block var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        Block var8 = this.method_6573(var2, var3);
        int var9 = this.method_6574(var2, var3);
        super.method_72(var1, var8, var9, var4, var5, var6, var7);
    }
}

