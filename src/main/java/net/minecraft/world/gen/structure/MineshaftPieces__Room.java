package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MineshaftPieces__Room extends StructurePiece {
    private List entrances = Lists.newLinkedList();

    public MineshaftPieces__Room() {
    }

    public MineshaftPieces__Room(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.bounds = new StructureBox(var3, 50, var4, var3 + 7 + var2.nextInt(6), 54 + var2.nextInt(6), var4 + 7 + var2.nextInt(6));
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        int var4 = this.getGenerationDepth();
        int var6 = this.bounds.getSpanY() - 3 - 1;
        if (var6 <= 0) {
            var6 = 1;
        }

        int var5 = 0;

        while (var5 < this.bounds.getSpanX()) {
            var5 += var3.nextInt(this.bounds.getSpanX());
            if (var5 + 3 > this.bounds.getSpanX()) {
                break;
            }

            StructurePiece var7 = MineshaftPieces.m_93053676(
                var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var3.nextInt(var6) + 1, this.bounds.minZ - 1, Direction.NORTH, var4
            );
            if (var7 != null) {
                StructureBox var8 = var7.getBounds();
                this.entrances.add(new StructureBox(var8.minX, var8.minY, this.bounds.minZ, var8.maxX, var8.maxY, this.bounds.minZ + 1));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.bounds.getSpanX()) {
            var5 += var3.nextInt(this.bounds.getSpanX());
            if (var5 + 3 > this.bounds.getSpanX()) {
                break;
            }

            StructurePiece var16 = MineshaftPieces.m_93053676(
                var1, var2, var3, this.bounds.minX + var5, this.bounds.minY + var3.nextInt(var6) + 1, this.bounds.maxZ + 1, Direction.SOUTH, var4
            );
            if (var16 != null) {
                StructureBox var19 = var16.getBounds();
                this.entrances.add(new StructureBox(var19.minX, var19.minY, this.bounds.maxZ - 1, var19.maxX, var19.maxY, this.bounds.maxZ));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.bounds.getSpanZ()) {
            var5 += var3.nextInt(this.bounds.getSpanZ());
            if (var5 + 3 > this.bounds.getSpanZ()) {
                break;
            }

            StructurePiece var17 = MineshaftPieces.m_93053676(
                var1, var2, var3, this.bounds.minX - 1, this.bounds.minY + var3.nextInt(var6) + 1, this.bounds.minZ + var5, Direction.WEST, var4
            );
            if (var17 != null) {
                StructureBox var20 = var17.getBounds();
                this.entrances.add(new StructureBox(this.bounds.minX, var20.minY, var20.minZ, this.bounds.minX + 1, var20.maxY, var20.maxZ));
            }

            var5 += 4;
        }

        var5 = 0;

        while (var5 < this.bounds.getSpanZ()) {
            var5 += var3.nextInt(this.bounds.getSpanZ());
            if (var5 + 3 > this.bounds.getSpanZ()) {
                break;
            }

            StructurePiece var18 = MineshaftPieces.m_93053676(
                var1, var2, var3, this.bounds.maxX + 1, this.bounds.minY + var3.nextInt(var6) + 1, this.bounds.minZ + var5, Direction.EAST, var4
            );
            if (var18 != null) {
                StructureBox var21 = var18.getBounds();
                this.entrances.add(new StructureBox(this.bounds.maxX - 1, var21.minY, var21.minZ, this.bounds.maxX, var21.maxY, var21.maxZ));
            }

            var5 += 4;
        }
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fillWithOutline(
            var1,
            var3,
            this.bounds.minX,
            this.bounds.minY,
            this.bounds.minZ,
            this.bounds.maxX,
            this.bounds.minY,
            this.bounds.maxZ,
            Blocks.DIRT.defaultState(),
            Blocks.AIR.defaultState(),
            true
        );
        this.fillWithOutline(
            var1,
            var3,
            this.bounds.minX,
            this.bounds.minY + 1,
            this.bounds.minZ,
            this.bounds.maxX,
            Math.min(this.bounds.minY + 3, this.bounds.maxY),
            this.bounds.maxZ,
            Blocks.AIR.defaultState(),
            Blocks.AIR.defaultState(),
            false
        );

        for (StructureBox var5 : this.entrances) {
            this.fillWithOutline(
                var1, var3, var5.minX, var5.maxY - 2, var5.minZ, var5.maxX, var5.maxY, var5.maxZ, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false
            );
        }

        this.placeUpperHemisphere(
            var1,
            var3,
            this.bounds.minX,
            this.bounds.minY + 4,
            this.bounds.minZ,
            this.bounds.maxX,
            this.bounds.maxY,
            this.bounds.maxZ,
            Blocks.AIR.defaultState(),
            false
        );
        return true;
    }

    @Override
    public void move(int var1, int var2, int var3) {
        super.move(var1, var2, var3);

        for (StructureBox var5 : this.entrances) {
            var5.move(var1, var2, var3);
        }
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        NbtList var2 = new NbtList();

        for (StructureBox var4 : this.entrances) {
            var2.addElement(var4.toNbt());
        }

        var1.put("Entrances", var2);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        NbtList var2 = var1.getList("Entrances", 11);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            this.entrances.add(new StructureBox(var2.getIntArray(var3)));
        }
    }
}

