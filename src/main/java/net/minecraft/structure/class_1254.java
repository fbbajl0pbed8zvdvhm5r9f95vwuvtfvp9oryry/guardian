package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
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

    public class_1254(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
        this.field_4911 = var2.nextInt(3) == 0;
        this.field_4912 = !this.field_4911 && var2.nextInt(23) == 0;
        if (this.field_65 != 2 && this.field_65 != 0) {
            this.field_4914 = var3.getBlockCountX() / 5;
        } else {
            this.field_4914 = var3.getBlockCountZ() / 5;
        }
    }

    public static BlockBox method_4051(List var0, Random var1, int var2, int var3, int var4, int var5) {
        BlockBox var6 = new BlockBox(var2, var3, var4, var2, var3 + 2, var4);

        int var7;
        for (var7 = var1.nextInt(3) + 2; var7 > 0; var7--) {
            int var8 = var7 * 5;
            switch (var5) {
                case 0:
                    var6.maxX = var2 + 2;
                    var6.maxZ = var4 + (var8 - 1);
                    break;
                case 1:
                    var6.minX = var2 - (var8 - 1);
                    var6.maxZ = var4 + 2;
                    break;
                case 2:
                    var6.maxX = var2 + 2;
                    var6.minZ = var4 - (var8 - 1);
                    break;
                case 3:
                    var6.maxX = var2 + (var8 - 1);
                    var6.maxZ = var4 + 2;
            }

            if (StructurePiece.getOverlappingPiece(var0, var6) == null) {
                break;
            }
        }

        return var7 > 0 ? var6 : null;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        int var5 = var3.nextInt(4);
        switch (this.field_65) {
            case 0:
                if (var5 <= 1) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, this.field_65, var4
                    );
                } else if (var5 == 2) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ - 3, 1, var4
                    );
                } else {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ - 3, 3, var4
                    );
                }
                break;
            case 1:
                if (var5 <= 1) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.field_65, var4
                    );
                } else if (var5 == 2) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, 2, var4
                    );
                } else {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, 0, var4
                    );
                }
                break;
            case 2:
                if (var5 <= 1) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, this.field_65, var4
                    );
                } else if (var5 == 2) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, 1, var4
                    );
                } else {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, 3, var4
                    );
                }
                break;
            case 3:
                if (var5 <= 1) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.field_65, var4
                    );
                } else if (var5 == 2) {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, 2, var4
                    );
                } else {
                    MineshaftPieces.method_4048(
                        var1, var2, var3, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, 0, var4
                    );
                }
        }

        if (var4 < 8) {
            if (this.field_65 != 2 && this.field_65 != 0) {
                for (int var8 = this.boundingBox.minX + 3; var8 + 3 <= this.boundingBox.maxX; var8 += 5) {
                    int var9 = var3.nextInt(5);
                    if (var9 == 0) {
                        MineshaftPieces.method_4048(var1, var2, var3, var8, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4 + 1);
                    } else if (var9 == 1) {
                        MineshaftPieces.method_4048(var1, var2, var3, var8, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4 + 1);
                    }
                }
            } else {
                for (int var6 = this.boundingBox.minZ + 3; var6 + 3 <= this.boundingBox.maxZ; var6 += 5) {
                    int var7 = var3.nextInt(5);
                    if (var7 == 0) {
                        MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, var6, 1, var4 + 1);
                    } else if (var7 == 1) {
                        MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, var6, 3, var4 + 1);
                    }
                }
            }
        }
    }

    @Override
    protected boolean method_69(World var1, BlockBox var2, Random var3, int var4, int var5, int var6, WeightedRandomChestContent[] var7, int var8) {
        int var9 = this.applyXTransform(var4, var6);
        int var10 = this.applyYTransform(var5);
        int var11 = this.applyZTransform(var4, var6);
        if (var2.intersects(var9, var10, var11) && var1.getBlock(var9, var10, var11).getMaterial() == Material.AIR) {
            int var12 = var3.nextBoolean() ? 1 : 0;
            var1.setBlock(var9, var10, var11, Blocks.RAIL, this.getData(Blocks.RAIL, var12), 2);
            ChestMinecartEntity var13 = new ChestMinecartEntity(var1, var9 + 0.5F, var10 + 0.5F, var11 + 0.5F);
            WeightedRandomChestContent.generateLoot(var3, var7, var13, var8);
            var1.spawnEntity(var13);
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
        this.method_62(var1, var3, 0, 0, 0, 2, 1, var8, Blocks.AIR, Blocks.AIR, false);
        this.method_6569(var1, var3, var2, 0.8F, 0, 2, 0, 2, 2, var8, Blocks.AIR, Blocks.AIR, false);
        if (this.field_4912) {
            this.method_6569(var1, var3, var2, 0.6F, 0, 0, 0, 2, 1, var8, Blocks.COBWEB, Blocks.AIR, false);
        }

        for (int var9 = 0; var9 < this.field_4914; var9++) {
            int var10 = 2 + var9 * 5;
            this.method_62(var1, var3, 0, 0, var10, 0, 1, var10, Blocks.FENCE, Blocks.AIR, false);
            this.method_62(var1, var3, 2, 0, var10, 2, 1, var10, Blocks.FENCE, Blocks.AIR, false);
            if (var2.nextInt(4) == 0) {
                this.method_62(var1, var3, 0, 2, var10, 0, 2, var10, Blocks.PLANKS, Blocks.AIR, false);
                this.method_62(var1, var3, 2, 2, var10, 2, 2, var10, Blocks.PLANKS, Blocks.AIR, false);
            } else {
                this.method_62(var1, var3, 0, 2, var10, 2, 2, var10, Blocks.PLANKS, Blocks.AIR, false);
            }

            this.method_65(var1, var3, var2, 0.1F, 0, 2, var10 - 1, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.1F, 2, 2, var10 - 1, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.1F, 0, 2, var10 + 1, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.1F, 2, 2, var10 + 1, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.05F, 0, 2, var10 - 2, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.05F, 2, 2, var10 - 2, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.05F, 0, 2, var10 + 2, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.05F, 2, 2, var10 + 2, Blocks.COBWEB, 0);
            this.method_65(var1, var3, var2, 0.05F, 1, 2, var10 - 1, Blocks.TORCH, 0);
            this.method_65(var1, var3, var2, 0.05F, 1, 2, var10 + 1, Blocks.TORCH, 0);
            if (var2.nextInt(100) == 0) {
                this.method_69(
                    var1,
                    var3,
                    var2,
                    2,
                    0,
                    var10 - 1,
                    WeightedRandomChestContent.union(MineshaftPieces.method_4047(), Items.ENCHANTED_BOOK.getLootTable(var2)),
                    3 + var2.nextInt(4)
                );
            }

            if (var2.nextInt(100) == 0) {
                this.method_69(
                    var1,
                    var3,
                    var2,
                    0,
                    0,
                    var10 + 1,
                    WeightedRandomChestContent.union(MineshaftPieces.method_4047(), Items.ENCHANTED_BOOK.getLootTable(var2)),
                    3 + var2.nextInt(4)
                );
            }

            if (this.field_4912 && !this.field_4913) {
                int var11 = this.applyYTransform(0);
                int var12 = var10 - 1 + var2.nextInt(3);
                int var13 = this.applyXTransform(1, var12);
                var12 = this.applyZTransform(1, var12);
                if (var3.intersects(var13, var11, var12)) {
                    this.field_4913 = true;
                    var1.setBlock(var13, var11, var12, Blocks.SPAWNER, 0, 2);
                    MobSpawnerBlockEntity var14 = (MobSpawnerBlockEntity)var1.getBlockEntity(var13, var11, var12);
                    if (var14 != null) {
                        var14.getLogic().setEntityId("CaveSpider");
                    }
                }
            }
        }

        for (int var15 = 0; var15 <= 2; var15++) {
            for (int var17 = 0; var17 <= var8; var17++) {
                byte var19 = -1;
                Block var21 = this.method_6567(var1, var15, var19, var17, var3);
                if (var21.getMaterial() == Material.AIR) {
                    byte var22 = -1;
                    this.method_56(var1, Blocks.PLANKS, 0, var15, var22, var17, var3);
                }
            }
        }

        if (this.field_4911) {
            for (int var16 = 0; var16 <= var8; var16++) {
                Block var18 = this.method_6567(var1, 1, -1, var16, var3);
                if (var18.getMaterial() != Material.AIR && var18.isFullBlock()) {
                    this.method_65(var1, var3, var2, 0.7F, 1, 0, var16, Blocks.RAIL, this.getData(Blocks.RAIL, 0));
                }
            }
        }

        return true;
    }
}

