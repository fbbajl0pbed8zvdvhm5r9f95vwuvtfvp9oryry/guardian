package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1255 extends StructurePiece {
    private Direction field_10184;
    private boolean field_4916;

    public class_1255() {
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putBoolean("tf", this.field_4916);
        var1.putInt("D", this.field_10184.getHorizontal());
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_4916 = var1.getBoolean("tf");
        this.field_10184 = Direction.fromHorizontal(var1.getInt("D"));
    }

    public class_1255(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.field_10184 = var4;
        this.boundingBox = var3;
        this.field_4916 = var3.getBlockCountY() > 3;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static BlockBox method_9236(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        BlockBox var6 = new BlockBox(var2, var3, var4, var2, var3 + 2, var4);
        if (var1.nextInt(4) == 0) {
            var6.maxY += 4;
        }

        switch (var5) {
            case NORTH:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.minZ = var4 - 4;
                break;
            case SOUTH:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.maxZ = var4 + 4;
                break;
            case WEST:
                var6.minX = var2 - 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
                break;
            case EAST:
                var6.maxX = var2 + 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
        }

        return StructurePiece.getOverlappingPiece(var0, var6) != null ? null : var6;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        switch (this.field_10184) {
            case NORTH:
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, Direction.NORTH, var4
                );
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.WEST, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.EAST, var4);
                break;
            case SOUTH:
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, Direction.SOUTH, var4
                );
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.WEST, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.EAST, var4);
                break;
            case WEST:
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, Direction.NORTH, var4
                );
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, Direction.SOUTH, var4
                );
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.WEST, var4);
                break;
            case EAST:
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, Direction.NORTH, var4
                );
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, Direction.SOUTH, var4
                );
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, Direction.EAST, var4);
        }

        if (this.field_4916) {
            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, Direction.NORTH, var4
                );
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, Direction.WEST, var4
                );
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, Direction.EAST, var4
                );
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(
                    var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, Direction.SOUTH, var4
                );
            }
        }
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        if (this.field_4916) {
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.minY + 3 - 1,
                this.boundingBox.maxZ,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.minY,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.minY + 3 - 1,
                this.boundingBox.maxZ - 1,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.maxY - 2,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.maxY,
                this.boundingBox.maxZ,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.maxY - 2,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.maxY,
                this.boundingBox.maxZ - 1,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY + 3,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX - 1,
                this.boundingBox.minY + 3,
                this.boundingBox.maxZ - 1,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
        } else {
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.maxY,
                this.boundingBox.maxZ,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
            this.fillWithOutline(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.minY,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.maxY,
                this.boundingBox.maxZ - 1,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
        }

        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY,
            this.boundingBox.minZ + 1,
            Blocks.PLANKS.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.maxZ - 1,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.PLANKS.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.minZ + 1,
            Blocks.PLANKS.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            false
        );
        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY,
            this.boundingBox.maxZ - 1,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.PLANKS.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            false
        );

        for (int var4 = this.boundingBox.minX; var4 <= this.boundingBox.maxX; var4++) {
            for (int var5 = this.boundingBox.minZ; var5 <= this.boundingBox.maxZ; var5++) {
                if (this.getBlockAt(var1, var4, this.boundingBox.minY - 1, var5, var3).getBlock().getMaterial() == Material.AIR) {
                    this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), var4, this.boundingBox.minY - 1, var5, var3);
                }
            }
        }

        return true;
    }
}

