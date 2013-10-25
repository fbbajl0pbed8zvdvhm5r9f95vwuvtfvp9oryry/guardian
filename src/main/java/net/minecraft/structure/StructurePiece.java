package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.WoodenDoorItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public abstract class StructurePiece {
    protected BlockBox boundingBox;
    protected int field_65;
    protected int chainLength;

    public StructurePiece() {
    }

    protected StructurePiece(int var1) {
        this.chainLength = var1;
        this.field_65 = -1;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("id", StructurePieceManager.getId(this));
        var1.put("BB", this.boundingBox.toNbt());
        var1.putInt("O", this.field_65);
        var1.putInt("GD", this.chainLength);
        this.serialize(var1);
        return var1;
    }

    protected abstract void serialize(NbtCompound structureNbt);

    public void fromNbt(World var1, NbtCompound var2) {
        if (var2.contains("BB")) {
            this.boundingBox = new BlockBox(var2.getIntArray("BB"));
        }

        this.field_65 = var2.getInt("O");
        this.chainLength = var2.getInt("GD");
        this.deserialize(var2);
    }

    protected abstract void deserialize(NbtCompound structureNbt);

    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
    }

    public abstract boolean generate(World world, Random random, BlockBox boundingBox);

    public BlockBox getBoundingBox() {
        return this.boundingBox;
    }

    public int getChainLength() {
        return this.chainLength;
    }

    public static StructurePiece getOverlappingPiece(List var0, BlockBox var1) {
        for (StructurePiece var3 : var0) {
            if (var3.getBoundingBox() != null && var3.getBoundingBox().intersects(var1)) {
                return var3;
            }
        }

        return null;
    }

    public Vec3i method_51() {
        return new Vec3i(this.boundingBox.getCenterX(), this.boundingBox.getCenterY(), this.boundingBox.getCenterZ());
    }

    protected boolean isTouchingLiquid(World var1, BlockBox var2) {
        int var3 = Math.max(this.boundingBox.minX - 1, var2.minX);
        int var4 = Math.max(this.boundingBox.minY - 1, var2.minY);
        int var5 = Math.max(this.boundingBox.minZ - 1, var2.minZ);
        int var6 = Math.min(this.boundingBox.maxX + 1, var2.maxX);
        int var7 = Math.min(this.boundingBox.maxY + 1, var2.maxY);
        int var8 = Math.min(this.boundingBox.maxZ + 1, var2.maxZ);

        for (int var9 = var3; var9 <= var6; var9++) {
            for (int var10 = var5; var10 <= var8; var10++) {
                if (var1.getBlock(var9, var4, var10).getMaterial().isFluid()) {
                    return true;
                }

                if (var1.getBlock(var9, var7, var10).getMaterial().isFluid()) {
                    return true;
                }
            }
        }

        for (int var11 = var3; var11 <= var6; var11++) {
            for (int var13 = var4; var13 <= var7; var13++) {
                if (var1.getBlock(var11, var13, var5).getMaterial().isFluid()) {
                    return true;
                }

                if (var1.getBlock(var11, var13, var8).getMaterial().isFluid()) {
                    return true;
                }
            }
        }

        for (int var12 = var5; var12 <= var8; var12++) {
            for (int var14 = var4; var14 <= var7; var14++) {
                if (var1.getBlock(var3, var14, var12).getMaterial().isFluid()) {
                    return true;
                }

                if (var1.getBlock(var6, var14, var12).getMaterial().isFluid()) {
                    return true;
                }
            }
        }

        return false;
    }

    protected int applyXTransform(int var1, int var2) {
        switch (this.field_65) {
            case 0:
            case 2:
                return this.boundingBox.minX + var1;
            case 1:
                return this.boundingBox.maxX - var2;
            case 3:
                return this.boundingBox.minX + var2;
            default:
                return var1;
        }
    }

    protected int applyYTransform(int var1) {
        return this.field_65 == -1 ? var1 : var1 + this.boundingBox.minY;
    }

    protected int applyZTransform(int var1, int var2) {
        switch (this.field_65) {
            case 0:
                return this.boundingBox.minZ + var2;
            case 1:
            case 3:
                return this.boundingBox.minZ + var1;
            case 2:
                return this.boundingBox.maxZ - var2;
            default:
                return var2;
        }
    }

    protected int getData(Block var1, int var2) {
        if (var1 == Blocks.RAIL) {
            if (this.field_65 == 1 || this.field_65 == 3) {
                if (var2 == 1) {
                    return 0;
                }

                return 1;
            }
        } else if (var1 != Blocks.WOODEN_DOOR && var1 != Blocks.IRON_DOOR) {
            if (var1 != Blocks.STONE_STAIRS
                && var1 != Blocks.WOODEN_STAIRS
                && var1 != Blocks.NETHER_BRICK_STAIRS
                && var1 != Blocks.STONE_BRICK_STAIRS
                && var1 != Blocks.SANDSTONE_STAIRS) {
                if (var1 == Blocks.LADDER) {
                    if (this.field_65 == 0) {
                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 3) {
                            return 2;
                        }
                    } else if (this.field_65 == 1) {
                        if (var2 == 2) {
                            return 4;
                        }

                        if (var2 == 3) {
                            return 5;
                        }

                        if (var2 == 4) {
                            return 2;
                        }

                        if (var2 == 5) {
                            return 3;
                        }
                    } else if (this.field_65 == 3) {
                        if (var2 == 2) {
                            return 5;
                        }

                        if (var2 == 3) {
                            return 4;
                        }

                        if (var2 == 4) {
                            return 2;
                        }

                        if (var2 == 5) {
                            return 3;
                        }
                    }
                } else if (var1 == Blocks.STONE_BUTTON) {
                    if (this.field_65 == 0) {
                        if (var2 == 3) {
                            return 4;
                        }

                        if (var2 == 4) {
                            return 3;
                        }
                    } else if (this.field_65 == 1) {
                        if (var2 == 3) {
                            return 1;
                        }

                        if (var2 == 4) {
                            return 2;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    } else if (this.field_65 == 3) {
                        if (var2 == 3) {
                            return 2;
                        }

                        if (var2 == 4) {
                            return 1;
                        }

                        if (var2 == 2) {
                            return 3;
                        }

                        if (var2 == 1) {
                            return 4;
                        }
                    }
                } else if (var1 != Blocks.TRIPWIRE_HOOK && !(var1 instanceof FacingBlock)) {
                    if (var1 == Blocks.PISTON || var1 == Blocks.STICKY_PISTON || var1 == Blocks.LEVER || var1 == Blocks.DISPENSER) {
                        if (this.field_65 == 0) {
                            if (var2 == 2 || var2 == 3) {
                                return class_830.field_3061[var2];
                            }
                        } else if (this.field_65 == 1) {
                            if (var2 == 2) {
                                return 4;
                            }

                            if (var2 == 3) {
                                return 5;
                            }

                            if (var2 == 4) {
                                return 2;
                            }

                            if (var2 == 5) {
                                return 3;
                            }
                        } else if (this.field_65 == 3) {
                            if (var2 == 2) {
                                return 5;
                            }

                            if (var2 == 3) {
                                return 4;
                            }

                            if (var2 == 4) {
                                return 2;
                            }

                            if (var2 == 5) {
                                return 3;
                            }
                        }
                    }
                } else if (this.field_65 == 0) {
                    if (var2 == 0 || var2 == 2) {
                        return Axis.OPPOSITE[var2];
                    }
                } else if (this.field_65 == 1) {
                    if (var2 == 2) {
                        return 1;
                    }

                    if (var2 == 0) {
                        return 3;
                    }

                    if (var2 == 1) {
                        return 2;
                    }

                    if (var2 == 3) {
                        return 0;
                    }
                } else if (this.field_65 == 3) {
                    if (var2 == 2) {
                        return 3;
                    }

                    if (var2 == 0) {
                        return 1;
                    }

                    if (var2 == 1) {
                        return 2;
                    }

                    if (var2 == 3) {
                        return 0;
                    }
                }
            } else if (this.field_65 == 0) {
                if (var2 == 2) {
                    return 3;
                }

                if (var2 == 3) {
                    return 2;
                }
            } else if (this.field_65 == 1) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 0;
                }

                if (var2 == 3) {
                    return 1;
                }
            } else if (this.field_65 == 3) {
                if (var2 == 0) {
                    return 2;
                }

                if (var2 == 1) {
                    return 3;
                }

                if (var2 == 2) {
                    return 1;
                }

                if (var2 == 3) {
                    return 0;
                }
            }
        } else if (this.field_65 == 0) {
            if (var2 == 0) {
                return 2;
            }

            if (var2 == 2) {
                return 0;
            }
        } else {
            if (this.field_65 == 1) {
                return var2 + 1 & 3;
            }

            if (this.field_65 == 3) {
                return var2 + 3 & 3;
            }
        }

        return var2;
    }

    protected void method_56(World var1, Block var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        int var8 = this.applyXTransform(var4, var6);
        int var9 = this.applyYTransform(var5);
        int var10 = this.applyZTransform(var4, var6);
        if (var7.intersects(var8, var9, var10)) {
            var1.setBlock(var8, var9, var10, var2, var3, 2);
        }
    }

    protected Block method_6567(World var1, int var2, int var3, int var4, BlockBox var5) {
        int var6 = this.applyXTransform(var2, var4);
        int var7 = this.applyYTransform(var3);
        int var8 = this.applyZTransform(var2, var4);
        return !var5.intersects(var6, var7, var8) ? Blocks.AIR : var1.getBlock(var6, var7, var8);
    }

    protected void setAir(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        for (int var9 = var4; var9 <= var7; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
                for (int var11 = var5; var11 <= var8; var11++) {
                    this.method_56(var1, Blocks.AIR, 0, var10, var9, var11, var2);
                }
            }
        }
    }

    protected void method_62(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, Block var10, boolean var11) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var11 || this.method_6567(var1, var13, var12, var14, var2).getMaterial() != Material.AIR) {
                        if (var12 != var4 && var12 != var7 && var13 != var3 && var13 != var6 && var14 != var5 && var14 != var8) {
                            this.method_56(var1, var10, 0, var13, var12, var14, var2);
                        } else {
                            this.method_56(var1, var9, 0, var13, var12, var14, var2);
                        }
                    }
                }
            }
        }
    }

    protected void method_6568(
        World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, int var10, Block var11, int var12, boolean var13
    ) {
        for (int var14 = var4; var14 <= var7; var14++) {
            for (int var15 = var3; var15 <= var6; var15++) {
                for (int var16 = var5; var16 <= var8; var16++) {
                    if (!var13 || this.method_6567(var1, var15, var14, var16, var2).getMaterial() != Material.AIR) {
                        if (var14 != var4 && var14 != var7 && var15 != var3 && var15 != var6 && var16 != var5 && var16 != var8) {
                            this.method_56(var1, var11, var12, var15, var14, var16, var2);
                        } else {
                            this.method_56(var1, var9, var10, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void method_64(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, Random var10, class_35 var11) {
        for (int var12 = var4; var12 <= var7; var12++) {
            for (int var13 = var3; var13 <= var6; var13++) {
                for (int var14 = var5; var14 <= var8; var14++) {
                    if (!var9 || this.method_6567(var1, var13, var12, var14, var2).getMaterial() != Material.AIR) {
                        var11.method_77(
                            var10, var13, var12, var14, var12 == var4 || var12 == var7 || var13 == var3 || var13 == var6 || var14 == var5 || var14 == var8
                        );
                        this.method_56(var1, var11.method_76(), var11.method_78(), var13, var12, var14, var2);
                    }
                }
            }
        }
    }

    protected void method_6569(
        World var1,
        BlockBox var2,
        Random var3,
        float var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        Block var11,
        Block var12,
        boolean var13
    ) {
        for (int var14 = var6; var14 <= var9; var14++) {
            for (int var15 = var5; var15 <= var8; var15++) {
                for (int var16 = var7; var16 <= var10; var16++) {
                    if (!(var3.nextFloat() > var4) && (!var13 || this.method_6567(var1, var15, var14, var16, var2).getMaterial() != Material.AIR)) {
                        if (var14 != var6 && var14 != var9 && var15 != var5 && var15 != var8 && var16 != var7 && var16 != var10) {
                            this.method_56(var1, var12, 0, var15, var14, var16, var2);
                        } else {
                            this.method_56(var1, var11, 0, var15, var14, var16, var2);
                        }
                    }
                }
            }
        }
    }

    protected void method_65(World var1, BlockBox var2, Random var3, float var4, int var5, int var6, int var7, Block var8, int var9) {
        if (var3.nextFloat() < var4) {
            this.method_56(var1, var8, var9, var5, var6, var7, var2);
        }
    }

    protected void method_63(World var1, BlockBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, boolean var10) {
        float var11 = var6 - var3 + 1;
        float var12 = var7 - var4 + 1;
        float var13 = var8 - var5 + 1;
        float var14 = var3 + var11 / 2.0F;
        float var15 = var5 + var13 / 2.0F;

        for (int var16 = var4; var16 <= var7; var16++) {
            float var17 = (var16 - var4) / var12;

            for (int var18 = var3; var18 <= var6; var18++) {
                float var19 = (var18 - var14) / (var11 * 0.5F);

                for (int var20 = var5; var20 <= var8; var20++) {
                    float var21 = (var20 - var15) / (var13 * 0.5F);
                    if (!var10 || this.method_6567(var1, var18, var16, var20, var2).getMaterial() != Material.AIR) {
                        float var22 = var19 * var19 + var17 * var17 + var21 * var21;
                        if (var22 <= 1.05F) {
                            this.method_56(var1, var9, 0, var18, var16, var20, var2);
                        }
                    }
                }
            }
        }
    }

    protected void clearBlocksUpwards(World var1, int var2, int var3, int var4, BlockBox var5) {
        int var6 = this.applyXTransform(var2, var4);
        int var7 = this.applyYTransform(var3);
        int var8 = this.applyZTransform(var2, var4);
        if (var5.intersects(var6, var7, var8)) {
            while (!var1.isAir(var6, var7, var8) && var7 < 255) {
                var1.setBlock(var6, var7, var8, Blocks.AIR, 0, 2);
                var7++;
            }
        }
    }

    protected void method_72(World var1, Block var2, int var3, int var4, int var5, int var6, BlockBox var7) {
        int var8 = this.applyXTransform(var4, var6);
        int var9 = this.applyYTransform(var5);
        int var10 = this.applyZTransform(var4, var6);
        if (var7.intersects(var8, var9, var10)) {
            while ((var1.isAir(var8, var9, var10) || var1.getBlock(var8, var9, var10).getMaterial().isFluid()) && var9 > 1) {
                var1.setBlock(var8, var9, var10, var2, var3, 2);
                var9--;
            }
        }
    }

    protected boolean method_69(World var1, BlockBox var2, Random var3, int var4, int var5, int var6, WeightedRandomChestContent[] var7, int var8) {
        int var9 = this.applyXTransform(var4, var6);
        int var10 = this.applyYTransform(var5);
        int var11 = this.applyZTransform(var4, var6);
        if (var2.intersects(var9, var10, var11) && var1.getBlock(var9, var10, var11) != Blocks.CHEST) {
            var1.setBlock(var9, var10, var11, Blocks.CHEST, 0, 2);
            ChestBlockEntity var12 = (ChestBlockEntity)var1.getBlockEntity(var9, var10, var11);
            if (var12 != null) {
                WeightedRandomChestContent.generateLoot(var3, var7, var12, var8);
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean method_68(World var1, BlockBox var2, Random var3, int var4, int var5, int var6, int var7, WeightedRandomChestContent[] var8, int var9) {
        int var10 = this.applyXTransform(var4, var6);
        int var11 = this.applyYTransform(var5);
        int var12 = this.applyZTransform(var4, var6);
        if (var2.intersects(var10, var11, var12) && var1.getBlock(var10, var11, var12) != Blocks.DISPENSER) {
            var1.setBlock(var10, var11, var12, Blocks.DISPENSER, this.getData(Blocks.DISPENSER, var7), 2);
            DispenserBlockEntity var13 = (DispenserBlockEntity)var1.getBlockEntity(var10, var11, var12);
            if (var13 != null) {
                WeightedRandomChestContent.generateLoot(var3, var8, var13, var9);
            }

            return true;
        } else {
            return false;
        }
    }

    protected void method_67(World var1, BlockBox var2, Random var3, int var4, int var5, int var6, int var7) {
        int var8 = this.applyXTransform(var4, var6);
        int var9 = this.applyYTransform(var5);
        int var10 = this.applyZTransform(var4, var6);
        if (var2.intersects(var8, var9, var10)) {
            WoodenDoorItem.method_3330(var1, var8, var9, var10, var7, Blocks.WOODEN_DOOR);
        }
    }
}

