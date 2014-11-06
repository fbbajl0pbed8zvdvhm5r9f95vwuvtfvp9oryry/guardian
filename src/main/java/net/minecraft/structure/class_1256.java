package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1256 extends StructurePiece {
    private List field_4917 = Lists.newLinkedList();

    public class_1256() {
    }

    public class_1256(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.boundingBox = new BlockBox(var3, 50, var4, var3 + 7 + var2.nextInt(6), 54 + var2.nextInt(6), var4 + 7 + var2.nextInt(6));
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getChainLength();
        int var6 = this.boundingBox.getBlockCountY() - 3 - 1;
        if (var6 <= 0) {
            var6 = 1;
        }

        int var5 = 0;

        while (var5 < this.boundingBox.getBlockCountX()) {
            var5 += var3.nextInt(this.boundingBox.getBlockCountX());
            if (var5 + 3 > this.boundingBox.getBlockCountX()) {
                break;
            }

            StructurePiece var7 = MineshaftPieces.method_4048(
                var1,
                var2,
                var3,
                this.boundingBox.minX + var5,
                this.boundingBox.minY + var3.nextInt(var6) + 1,
                this.boundingBox.minZ - 1,
                Direction.NORTH,
                var4
            );
            if (var7 != null) {
                BlockBox var8 = var7.getBoundingBox();
                this.field_4917.add(new BlockBox(var8.minX, var8.minY, this.boundingBox.minZ, var8.maxX, var8.maxY, this.boundingBox.minZ + 1));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.boundingBox.getBlockCountX()) {
            var5 += var3.nextInt(this.boundingBox.getBlockCountX());
            if (var5 + 3 > this.boundingBox.getBlockCountX()) {
                break;
            }

            StructurePiece var16 = MineshaftPieces.method_4048(
                var1,
                var2,
                var3,
                this.boundingBox.minX + var5,
                this.boundingBox.minY + var3.nextInt(var6) + 1,
                this.boundingBox.maxZ + 1,
                Direction.SOUTH,
                var4
            );
            if (var16 != null) {
                BlockBox var19 = var16.getBoundingBox();
                this.field_4917.add(new BlockBox(var19.minX, var19.minY, this.boundingBox.maxZ - 1, var19.maxX, var19.maxY, this.boundingBox.maxZ));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.boundingBox.getBlockCountZ()) {
            var5 += var3.nextInt(this.boundingBox.getBlockCountZ());
            if (var5 + 3 > this.boundingBox.getBlockCountZ()) {
                break;
            }

            StructurePiece var17 = MineshaftPieces.method_4048(
                var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.minZ + var5, Direction.WEST, var4
            );
            if (var17 != null) {
                BlockBox var20 = var17.getBoundingBox();
                this.field_4917.add(new BlockBox(this.boundingBox.minX, var20.minY, var20.minZ, this.boundingBox.minX + 1, var20.maxY, var20.maxZ));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.boundingBox.getBlockCountZ()) {
            var5 += var3.nextInt(this.boundingBox.getBlockCountZ());
            if (var5 + 3 > this.boundingBox.getBlockCountZ()) {
                break;
            }

            StructurePiece var18 = MineshaftPieces.method_4048(
                var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.minZ + var5, Direction.EAST, var4
            );
            if (var18 != null) {
                BlockBox var21 = var18.getBoundingBox();
                this.field_4917.add(new BlockBox(this.boundingBox.maxX - 1, var21.minY, var21.minZ, this.boundingBox.maxX, var21.maxY, var21.maxZ));
            }

            var5 += 4;
        }
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.minY,
            this.boundingBox.minZ,
            this.boundingBox.maxX,
            this.boundingBox.minY,
            this.boundingBox.maxZ,
            Blocks.DIRT.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            true
        );
        this.fillWithOutline(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.minY + 1,
            this.boundingBox.minZ,
            this.boundingBox.maxX,
            Math.min(this.boundingBox.minY + 3, this.boundingBox.maxY),
            this.boundingBox.maxZ,
            Blocks.AIR.getDefaultState(),
            Blocks.AIR.getDefaultState(),
            false
        );

        for (BlockBox var5 : this.field_4917) {
            this.fillWithOutline(
                var1,
                var3,
                var5.minX,
                var5.maxY - 2,
                var5.minZ,
                var5.maxX,
                var5.maxY,
                var5.maxZ,
                Blocks.AIR.getDefaultState(),
                Blocks.AIR.getDefaultState(),
                false
            );
        }

        this.fillHalfEllipsoid(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.minY + 4,
            this.boundingBox.minZ,
            this.boundingBox.maxX,
            this.boundingBox.maxY,
            this.boundingBox.maxZ,
            Blocks.AIR.getDefaultState(),
            false
        );
        return true;
    }

    @Override
    public void translate(int var1, int var2, int var3) {
        super.translate(var1, var2, var3);

        for (BlockBox var5 : this.field_4917) {
            var5.move(var1, var2, var3);
        }
    }

    @Override
    protected void serialize(NbtCompound var1) {
        NbtList var2 = new NbtList();

        for (BlockBox var4 : this.field_4917) {
            var2.add(var4.toNbt());
        }

        var1.put("Entrances", var2);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        NbtList var2 = var1.getList("Entrances", 11);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            this.field_4917.add(new BlockBox(var2.getIntArray(var3)));
        }
    }
}

