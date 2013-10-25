package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1255 extends StructurePiece {
    private int field_4915;
    private boolean field_4916;

    public class_1255() {
    }

    @Override
    protected void serialize(NbtCompound var1) {
        var1.putBoolean("tf", this.field_4916);
        var1.putInt("D", this.field_4915);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        this.field_4916 = var1.getBoolean("tf");
        this.field_4915 = var1.getInt("D");
    }

    public class_1255(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_4915 = var4;
        this.boundingBox = var3;
        this.field_4916 = var3.getBlockCountY() > 3;
    }

    public static BlockBox method_4052(List var0, Random var1, int var2, int var3, int var4, int var5) {
        BlockBox var6 = new BlockBox(var2, var3, var4, var2, var3 + 2, var4);
        if (var1.nextInt(4) == 0) {
            var6.maxY += 4;
        }

        switch (var5) {
            case 0:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.maxZ = var4 + 4;
                break;
            case 1:
                var6.minX = var2 - 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
                break;
            case 2:
                var6.minX = var2 - 1;
                var6.maxX = var2 + 3;
                var6.minZ = var4 - 4;
                break;
            case 3:
                var6.maxX = var2 + 4;
                var6.minZ = var4 - 1;
                var6.maxZ = var4 + 3;
        }

        return StructurePiece.getOverlappingPiece(var0, var6) != null ? null : var6;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        switch (this.field_4915) {
            case 0:
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4);
                break;
            case 1:
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4);
                break;
            case 2:
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4);
                break;
            case 3:
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4);
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4);
        }

        if (this.field_4916) {
            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, 2, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, 1, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, 3, var4);
            }

            if (var3.nextBoolean()) {
                MineshaftPieces.method_4048(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, 0, var4);
            }
        }
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        if (this.field_4916) {
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.minY + 3 - 1,
                this.boundingBox.maxZ,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.minY,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.minY + 3 - 1,
                this.boundingBox.maxZ - 1,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.maxY - 2,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.maxY,
                this.boundingBox.maxZ,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.maxY - 2,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.maxY,
                this.boundingBox.maxZ - 1,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY + 3,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX - 1,
                this.boundingBox.minY + 3,
                this.boundingBox.maxZ - 1,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
        } else {
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX + 1,
                this.boundingBox.minY,
                this.boundingBox.minZ,
                this.boundingBox.maxX - 1,
                this.boundingBox.maxY,
                this.boundingBox.maxZ,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
            this.method_62(
                var1,
                var3,
                this.boundingBox.minX,
                this.boundingBox.minY,
                this.boundingBox.minZ + 1,
                this.boundingBox.maxX,
                this.boundingBox.maxY,
                this.boundingBox.maxZ - 1,
                Blocks.AIR,
                Blocks.AIR,
                false
            );
        }

        this.method_62(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY,
            this.boundingBox.minZ + 1,
            Blocks.PLANKS,
            Blocks.AIR,
            false
        );
        this.method_62(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.maxZ - 1,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.PLANKS,
            Blocks.AIR,
            false
        );
        this.method_62(
            var1,
            var3,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.minZ + 1,
            Blocks.PLANKS,
            Blocks.AIR,
            false
        );
        this.method_62(
            var1,
            var3,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY,
            this.boundingBox.maxZ - 1,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.PLANKS,
            Blocks.AIR,
            false
        );

        for (int var4 = this.boundingBox.minX; var4 <= this.boundingBox.maxX; var4++) {
            for (int var5 = this.boundingBox.minZ; var5 <= this.boundingBox.maxZ; var5++) {
                if (this.method_6567(var1, var4, this.boundingBox.minY - 1, var5, var3).getMaterial() == Material.AIR) {
                    this.method_56(var1, Blocks.PLANKS, 0, var4, this.boundingBox.minY - 1, var5, var3);
                }
            }
        }

        return true;
    }
}

