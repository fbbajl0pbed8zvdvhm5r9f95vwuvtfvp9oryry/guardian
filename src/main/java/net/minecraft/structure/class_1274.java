package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;

abstract class class_1274 extends StructurePiece {
    protected static final List field_10186 = Lists.newArrayList(
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 3, 5),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 5),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.GOLDEN_SWORD, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.GOLDEN_CHESTPLATE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.FLINT_AND_STEEL, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.NETHER_WART, 0, 3, 7, 5),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 8),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 3),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.OBSIDIAN), 0, 2, 4, 2)
    );

    public class_1274() {
    }

    protected class_1274(int var1) {
        super(var1);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
    }

    @Override
    protected void serialize(NbtCompound var1) {
    }

    private int method_4071(List var1) {
        boolean var2 = false;
        int var3 = 0;

        for (class_1275 var5 : var1) {
            if (var5.field_4926 > 0 && var5.field_4925 < var5.field_4926) {
                var2 = true;
            }

            var3 += var5.field_4924;
        }

        return var2 ? var3 : -1;
    }

    private class_1274 method_4073(class_1278 var1, List var2, List var3, Random var4, int var5, int var6, int var7, Direction var8, int var9) {
        int var10 = this.method_4071(var2);
        boolean var11 = var10 > 0 && var9 <= 30;
        int var12 = 0;

        while (var12 < 5 && var11) {
            var12++;
            int var13 = var4.nextInt(var10);

            for (class_1275 var15 : var2) {
                var13 -= var15.field_4924;
                if (var13 < 0) {
                    if (!var15.method_4079(var9) || var15 == var1.field_4928 && !var15.field_4927) {
                        break;
                    }

                    class_1274 var16 = NetherFortressPieces.method_4056(var15, var3, var4, var5, var6, var7, var8, var9);
                    if (var16 != null) {
                        var15.field_4925++;
                        var1.field_4928 = var15;
                        if (!var15.method_4078()) {
                            var2.remove(var15);
                        }

                        return var16;
                    }
                }
            }
        }

        return class_1263.method_4060(var3, var4, var5, var6, var7, var8, var9);
    }

    private StructurePiece method_4074(class_1278 var1, List var2, Random var3, int var4, int var5, int var6, Direction var7, int var8, boolean var9) {
        if (Math.abs(var4 - var1.getBoundingBox().minX) <= 112 && Math.abs(var6 - var1.getBoundingBox().minZ) <= 112) {
            List var10 = var1.field_4929;
            if (var9) {
                var10 = var1.field_4930;
            }

            class_1274 var11 = this.method_4073(var1, var10, var2, var3, var4, var5, var6, var7, var8 + 1);
            if (var11 != null) {
                var2.add(var11);
                var1.field_10187.add(var11);
            }

            return var11;
        } else {
            return class_1263.method_4060(var2, var3, var4, var5, var6, var7, var8);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_4075(class_1278 var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var4,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ - 1,
                        this.facing,
                        this.getChainLength(),
                        var6
                    );
                case SOUTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var4,
                        this.boundingBox.minY + var5,
                        this.boundingBox.maxZ + 1,
                        this.facing,
                        this.getChainLength(),
                        var6
                    );
                case WEST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ + var4,
                        this.facing,
                        this.getChainLength(),
                        var6
                    );
                case EAST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var5,
                        this.boundingBox.minZ + var4,
                        this.facing,
                        this.getChainLength(),
                        var6
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9238(class_1278 var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength(),
                        var6
                    );
                case SOUTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX - 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.WEST,
                        this.getChainLength(),
                        var6
                    );
                case WEST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength(),
                        var6
                    );
                case EAST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ - 1,
                        Direction.NORTH,
                        this.getChainLength(),
                        var6
                    );
            }
        }

        return null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected StructurePiece method_9239(class_1278 var1, List var2, Random var3, int var4, int var5, boolean var6) {
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength(),
                        var6
                    );
                case SOUTH:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.maxX + 1,
                        this.boundingBox.minY + var4,
                        this.boundingBox.minZ + var5,
                        Direction.EAST,
                        this.getChainLength(),
                        var6
                    );
                case WEST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength(),
                        var6
                    );
                case EAST:
                    return this.method_4074(
                        var1,
                        var2,
                        var3,
                        this.boundingBox.minX + var5,
                        this.boundingBox.minY + var4,
                        this.boundingBox.maxZ + 1,
                        Direction.SOUTH,
                        this.getChainLength(),
                        var6
                    );
            }
        }

        return null;
    }

    protected static boolean method_4072(BlockBox var0) {
        return var0 != null && var0.minY > 10;
    }
}

