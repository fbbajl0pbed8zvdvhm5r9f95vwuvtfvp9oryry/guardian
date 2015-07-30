package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public abstract class StructureStart {
    protected List<StructurePiece> pieces = Lists.newLinkedList();
    protected StructureBox bounds;
    private int chunkX;
    private int chunkZ;

    public StructureStart() {
    }

    public StructureStart(int i, int j) {
        this.chunkX = i;
        this.chunkZ = j;
    }

    public StructureBox getBounds() {
        return this.bounds;
    }

    public List<StructurePiece> getPieces() {
        return this.pieces;
    }

    public void postProcess(World world, Random random, StructureBox structureBox) {
        Iterator<StructurePiece> iterator = this.pieces.iterator();

        while (iterator.hasNext()) {
            StructurePiece structurePiece = iterator.next();
            if (structurePiece.getBounds().intersects(structureBox) && !structurePiece.postProcess(world, random, structureBox)) {
                iterator.remove();
            }
        }
    }

    protected void findBounds() {
        this.bounds = StructureBox.infinite();

        for (StructurePiece structurePiece : this.pieces) {
            this.bounds.union(structurePiece.getBounds());
        }
    }

    public NbtCompound toNbt(int i, int j) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("id", StructureRegistry.getId(this));
        nbtCompound.putInt("ChunkX", i);
        nbtCompound.putInt("ChunkZ", j);
        nbtCompound.put("BB", this.bounds.toNbt());
        NbtList nbtList = new NbtList();

        for (StructurePiece structurePiece : this.pieces) {
            nbtList.addElement(structurePiece.toNbt());
        }

        nbtCompound.put("Children", nbtList);
        this.writeValidityNbt(nbtCompound);
        return nbtCompound;
    }

    public void writeValidityNbt(NbtCompound nbtCompound) {
    }

    public void readNbt(World world, NbtCompound nbtCompound) {
        this.chunkX = nbtCompound.getInt("ChunkX");
        this.chunkZ = nbtCompound.getInt("ChunkZ");
        if (nbtCompound.contains("BB")) {
            this.bounds = new StructureBox(nbtCompound.getIntArray("BB"));
        }

        NbtList nbtList = nbtCompound.getList("Children", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            this.pieces.add(StructureRegistry.getPieceFromNbt(nbtList.getCompound(i), world));
        }

        this.readValidityNbt(nbtCompound);
    }

    public void readValidityNbt(NbtCompound nbtCompound) {
    }

    protected void moveBelowSeaLevel(World world, Random random, int i) {
        int j = world.getSeaLevel() - i;
        int k = this.bounds.getSpanY() + 1;
        if (k < j) {
            k += random.nextInt(j - k);
        }

        int l = k - this.bounds.maxY;
        this.bounds.move(0, l, 0);

        for (StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, l, 0);
        }
    }

    protected void moveBetweenYCoords(World world, Random random, int i, int j) {
        int k = j - i + 1 - this.bounds.getSpanY();
        int l = 1;
        if (k > 1) {
            l = i + random.nextInt(k);
        } else {
            l = i;
        }

        int m = l - this.bounds.minY;
        this.bounds.move(0, m, 0);

        for (StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, m, 0);
        }
    }

    public boolean isValid() {
        return true;
    }

    public boolean isValid(ChunkPos chunkPos) {
        return true;
    }

    public void postPlacement(ChunkPos chunkPos) {
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }
}

