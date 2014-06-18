package net.minecraft.world.gen.structure;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public abstract class StructureStart {
    protected LinkedList pieces = new LinkedList();
    protected StructureBox bounds;
    private int chunkX;
    private int chunkZ;

    public StructureStart() {
    }

    public StructureStart(int var1, int var2) {
        this.chunkX = var1;
        this.chunkZ = var2;
    }

    public StructureBox getBounds() {
        return this.bounds;
    }

    public LinkedList getPieces() {
        return this.pieces;
    }

    public void postProcess(World var1, Random var2, StructureBox var3) {
        Iterator var4 = this.pieces.iterator();

        while (var4.hasNext()) {
            StructurePiece var5 = (StructurePiece)var4.next();
            if (var5.getBounds().intersects(var3) && !var5.postProcess(var1, var2, var3)) {
                var4.remove();
            }
        }
    }

    protected void findBounds() {
        this.bounds = StructureBox.infinite();

        for (StructurePiece var2 : this.pieces) {
            this.bounds.union(var2.getBounds());
        }
    }

    public NbtCompound toNbt(int var1, int var2) {
        NbtCompound var3 = new NbtCompound();
        var3.putString("id", StructureRegistry.getId(this));
        var3.putInt("ChunkX", var1);
        var3.putInt("ChunkZ", var2);
        var3.put("BB", this.bounds.toNbt());
        NbtList var4 = new NbtList();

        for (StructurePiece var6 : this.pieces) {
            var4.addElement(var6.toNbt());
        }

        var3.put("Children", var4);
        this.writeValidityNbt(var3);
        return var3;
    }

    public void writeValidityNbt(NbtCompound var1) {
    }

    public void readNbt(World var1, NbtCompound var2) {
        this.chunkX = var2.getInt("ChunkX");
        this.chunkZ = var2.getInt("ChunkZ");
        if (var2.contains("BB")) {
            this.bounds = new StructureBox(var2.getIntArray("BB"));
        }

        NbtList var3 = var2.getList("Children", 10);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            this.pieces.add(StructureRegistry.getPieceFromNbt(var3.getCompound(var4), var1));
        }

        this.readValidityNbt(var2);
    }

    public void readValidityNbt(NbtCompound var1) {
    }

    protected void moveBelowSeaLevel(World var1, Random var2, int var3) {
        int var4 = 63 - var3;
        int var5 = this.bounds.getSpanY() + 1;
        if (var5 < var4) {
            var5 += var2.nextInt(var4 - var5);
        }

        int var6 = var5 - this.bounds.maxY;
        this.bounds.move(0, var6, 0);

        for (StructurePiece var8 : this.pieces) {
            var8.getBounds().move(0, var6, 0);
        }
    }

    protected void moveBetweenYCoords(World var1, Random var2, int var3, int var4) {
        int var5 = var4 - var3 + 1 - this.bounds.getSpanY();
        int var6 = 1;
        if (var5 > 1) {
            var6 = var3 + var2.nextInt(var5);
        } else {
            var6 = var3;
        }

        int var7 = var6 - this.bounds.minY;
        this.bounds.move(0, var7, 0);

        for (StructurePiece var9 : this.pieces) {
            var9.getBounds().move(0, var7, 0);
        }
    }

    public boolean isValid() {
        return true;
    }

    public boolean isValid(ChunkPos var1) {
        return true;
    }

    public void postPlacement(ChunkPos var1) {
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }
}

