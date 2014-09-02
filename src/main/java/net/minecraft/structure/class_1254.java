package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1254 extends StructurePiece {
    private boolean field_4911;
    private boolean field_4912;
    private boolean field_4913;
    private int field_4914;

    public class_1254() {
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putBoolean("hr", this.field_4911);
        var1.putBoolean("sc", this.field_4912);
        var1.putBoolean("hps", this.field_4913);
        var1.putInt("Num", this.field_4914);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_4911 = var1.getBoolean("hr");
        this.field_4912 = var1.getBoolean("sc");
        this.field_4913 = var1.getBoolean("hps");
        this.field_4914 = var1.getInt("Num");
    }

    public class_1254(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
        this.field_4911 = var2.nextInt(3) == 0;
        this.field_4912 = !this.field_4911 && var2.nextInt(23) == 0;
        if (this.facing != Direction.NORTH && this.facing != Direction.SOUTH) {
            this.field_4914 = var3.getBlockCountX() / 5;
        } else {
            this.field_4914 = var3.getBlockCountZ() / 5;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static BlockBox method_9235(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        BlockBox var6 = new BlockBox(var2, var3, var4, var2, var3 + 2, var4);

        int var7;
        for (var7 = var1.nextInt(3) + 2; var7 > 0; var7--) {
            int var8 = var7 * 5;
            switch (var5) {
                case NORTH:
                    var6.maxX = var2 + 2;
                    var6.minZ = var4 - (var8 - 1);
                    break;
                case SOUTH:
                    var6.maxX = var2 + 2;
                    var6.maxZ = var4 + (var8 - 1);
                    break;
                case WEST:
                    var6.minX = var2 - (var8 - 1);
                    var6.maxZ = var4 + 2;
                    break;
                case EAST:
                    var6.maxX = var2 + (var8 - 1);
                    var6.maxZ = var4 + 2;
            }

            if (StructurePiece.getOverlappingPiece(var0, var6) == null) {
                break;
            }
        }

        return var7 > 0 ? var6 : null;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        int var5 = var3.nextInt(4);
        if (this.facing != null) {
            switch (this.facing) {
                case NORTH:
                    if (var5 <= 1) {
                        MineshaftPieces.method_4048(
                            var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, this.facing, var4
                        );
                    } else if (var5 == 2) {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.minX - 1,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.minZ,
                            Direction.WEST,
                            var4
                        );
                    } else {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.maxX + 1,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.minZ,
                            Direction.EAST,
                            var4
                        );
                    }
                    break;
                case SOUTH:
                    if (var5 <= 1) {
                        MineshaftPieces.method_4048(
                            var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, this.facing, var4
                        );
                    } else if (var5 == 2) {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.minX - 1,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.maxZ - 3,
                            Direction.WEST,
                            var4
                        );
                    } else {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.maxX + 1,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.maxZ - 3,
                            Direction.EAST,
                            var4
                        );
                    }
                    break;
                case WEST:
                    if (var5 <= 1) {
                        MineshaftPieces.method_4048(
                            var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.facing, var4
                        );
                    } else if (var5 == 2) {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.minX,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.minZ - 1,
                            Direction.NORTH,
                            var4
                        );
                    } else {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.minX,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.maxZ + 1,
                            Direction.SOUTH,
                            var4
                        );
                    }
                    break;
                case EAST:
                    if (var5 <= 1) {
                        MineshaftPieces.method_4048(
                            var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.facing, var4
                        );
                    } else if (var5 == 2) {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.maxX - 3,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.minZ - 1,
                            Direction.NORTH,
                            var4
                        );
                    } else {
                        MineshaftPieces.method_4048(
                            var1,
                            var2,
                            var3,
                            this.boundingBox.maxX - 3,
                            this.boundingBox.minY - 1 + var3.nextInt(3),
                            this.boundingBox.maxZ + 1,
                            Direction.SOUTH,
                            var4
                        );
                    }
            }
        }

        if (var4 < 8) {
            if (this.facing != Direction.NORTH && this.facing != Direction.SOUTH) {
                for (int var8 = this.boundingBox.minX + 3; var8 + 3 <= this.boundingBox.maxX; var8 += 5) {
                    int var9 = var3.nextInt(5);
                    if (var9 == 0) {
                        MineshaftPieces.method_4048(var1, var2, var3, var8, this.boundingBox.minY, this.boundingBox.minZ - 1, Direction.NORTH, var4 + 1);
                    } else if (var9 == 1) {
                        MineshaftPieces.method_4048(var1, var2, var3, var8, this.boundingBox.minY, this.boundingBox.maxZ + 1, Direction.SOUTH, var4 + 1);
                    }
                }
            } else {
                for (int var6 = this.boundingBox.minZ + 3; var6 + 3 <= this.boundingBox.maxZ; var6 += 5) {
                    int var7 = var3.nextInt(5);
                    if (var7 == 0) {
                        MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, var6, Direction.WEST, var4 + 1);
                    } else if (var7 == 1) {
                        MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, var6, Direction.EAST, var4 + 1);
                    }
                }
            }
        }
    }

    @Override
    protected boolean placeChest(World var1, BlockBox var2, Random var3, int var4, int var5, int var6, List var7, int var8) {
        BlockPos var9 = new BlockPos(this.applyXTransform(var4, var6), this.applyYTransform(var5), this.applyZTransform(var4, var6));
        if (var2.contains(var9) && var1.getBlockState(var9).getBlock().getMaterial() == Material.AIR) {
            int var10 = var3.nextBoolean() ? 1 : 0;
            var1.setBlockState(var9, Blocks.RAIL.stateFromData(this.getData(Blocks.RAIL, var10)), 2);
            ChestMinecartEntity var11 = new ChestMinecartEntity(var1, var9.getX() + 0.5F, var9.getY() + 0.5F, var9.getZ() + 0.5F);
            WeightedRandomChestContent.fillInventory(var3, var7, var11, var8);
            var1.spawnEntity(var11);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        boolean var4 = false;
        byte var5 = 2;
        boolean var6 = false;
        byte var7 = 2;
        int var8 = this.field_4914 * 5 - 1;
        this.fillWithOutline(var1, var3, 0, 0, 0, 2, 1, var8, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutlineUnderSeaLevel(var1, var3, var2, 0.8F, 0, 2, 0, 2, 2, var8, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        if (this.field_4912) {
            this.fillWithOutlineUnderSeaLevel(var1, var3, var2, 0.6F, 0, 0, 0, 2, 1, var8, Blocks.COBWEB.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        }

        for (int var9 = 0; var9 < this.field_4914; var9++) {
            int var10 = 2 + var9 * 5;
            this.fillWithOutline(var1, var3, 0, 0, var10, 0, 1, var10, Blocks.OAK_FENCE.getDefaultState(), Blocks.AIR.getDefaultState(), false);
            this.fillWithOutline(var1, var3, 2, 0, var10, 2, 1, var10, Blocks.OAK_FENCE.getDefaultState(), Blocks.AIR.getDefaultState(), false);
            if (var2.nextInt(4) == 0) {
                this.fillWithOutline(var1, var3, 0, 2, var10, 0, 2, var10, Blocks.PLANKS.getDefaultState(), Blocks.AIR.getDefaultState(), false);
                this.fillWithOutline(var1, var3, 2, 2, var10, 2, 2, var10, Blocks.PLANKS.getDefaultState(), Blocks.AIR.getDefaultState(), false);
            } else {
                this.fillWithOutline(var1, var3, 0, 2, var10, 2, 2, var10, Blocks.PLANKS.getDefaultState(), Blocks.AIR.getDefaultState(), false);
            }

            this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 0, 2, var10 - 1, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 2, 2, var10 - 1, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 0, 2, var10 + 1, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.1F, 2, 2, var10 + 1, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 0, 2, var10 - 2, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 2, 2, var10 - 2, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 0, 2, var10 + 2, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 2, 2, var10 + 2, Blocks.COBWEB.getDefaultState());
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 1, 2, var10 - 1, Blocks.TORCH.stateFromData(Direction.UP.getId()));
            this.addBlockWithRandomThreshold(var1, var3, var2, 0.05F, 1, 2, var10 + 1, Blocks.TORCH.stateFromData(Direction.UP.getId()));
            if (var2.nextInt(100) == 0) {
                this.placeChest(
                    var1,
                    var3,
                    var2,
                    2,
                    0,
                    var10 - 1,
                    WeightedRandomChestContent.combineLootTables(MineshaftPieces.method_4047(), Items.ENCHANTED_BOOK.getLootTable(var2)),
                    3 + var2.nextInt(4)
                );
            }

            if (var2.nextInt(100) == 0) {
                this.placeChest(
                    var1,
                    var3,
                    var2,
                    0,
                    0,
                    var10 + 1,
                    WeightedRandomChestContent.combineLootTables(MineshaftPieces.method_4047(), Items.ENCHANTED_BOOK.getLootTable(var2)),
                    3 + var2.nextInt(4)
                );
            }

            if (this.field_4912 && !this.field_4913) {
                int var11 = this.applyYTransform(0);
                int var12 = var10 - 1 + var2.nextInt(3);
                int var13 = this.applyXTransform(1, var12);
                var12 = this.applyZTransform(1, var12);
                BlockPos var14 = new BlockPos(var13, var11, var12);
                if (var3.contains(var14)) {
                    this.field_4913 = true;
                    var1.setBlockState(var14, Blocks.SPAWNER.getDefaultState(), 2);
                    BlockEntity var15 = var1.getBlockEntity(var14);
                    if (var15 instanceof MobSpawnerBlockEntity) {
                        ((MobSpawnerBlockEntity)var15).getLogic().setEntityId("CaveSpider");
                    }
                }
            }
        }

        for (int var16 = 0; var16 <= 2; var16++) {
            for (int var18 = 0; var18 <= var8; var18++) {
                byte var20 = -1;
                BlockState var22 = this.getBlockAt(var1, var16, var20, var18, var3);
                if (var22.getBlock().getMaterial() == Material.AIR) {
                    byte var23 = -1;
                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), var16, var23, var18, var3);
                }
            }
        }

        if (this.field_4911) {
            for (int var17 = 0; var17 <= var8; var17++) {
                BlockState var19 = this.getBlockAt(var1, 1, -1, var17, var3);
                if (var19.getBlock().getMaterial() != Material.AIR && var19.getBlock().isFullBlock()) {
                    this.addBlockWithRandomThreshold(var1, var3, var2, 0.7F, 1, 0, var17, Blocks.RAIL.stateFromData(this.getData(Blocks.RAIL, 0)));
                }
            }
        }

        return true;
    }
}

