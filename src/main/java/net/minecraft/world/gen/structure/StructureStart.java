package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.WorldGenRandom;

public abstract class StructureStart {
    protected final List<StructurePiece> pieces = Lists.newArrayList();
    protected StructureBox bounds;
    protected int chunkX;
    protected int chunkZ;
    private Biome biome;
    private int references;

    public StructureStart() {
    }

    public StructureStart(int i, int j, Biome biome, WorldGenRandom worldGenRandom, long l) {
        this.chunkX = i;
        this.chunkZ = j;
        this.biome = biome;
        worldGenRandom.setLargeFeatureSeed(l, this.chunkX, this.chunkZ);
    }

    public StructureBox getBounds() {
        return this.bounds;
    }

    public List<StructurePiece> getPieces() {
        return this.pieces;
    }

    public void postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        synchronized (this.pieces) {
            Iterator<StructurePiece> iterator = this.pieces.iterator();

            while (iterator.hasNext()) {
                StructurePiece structurePiece = iterator.next();
                if (structurePiece.getBounds().intersects(structureBox) && !structurePiece.postProcess(worldAccess, random, structureBox, chunkPos)) {
                    iterator.remove();
                }
            }

            this.findBounds(worldAccess);
        }
    }

    protected void findBounds(BlockView blockView) {
        this.bounds = StructureBox.infinite();

        for (StructurePiece structurePiece : this.pieces) {
            this.bounds.union(structurePiece.getBounds());
        }
    }

    public NbtCompound toNbt(int i, int j) {
        NbtCompound nbtCompound = new NbtCompound();
        if (this.isValid()) {
            nbtCompound.putString("id", StructureRegistry.getId(this));
            nbtCompound.putString("biome", Registry.BIOME.getKey(this.biome).toString());
            nbtCompound.putInt("ChunkX", i);
            nbtCompound.putInt("ChunkZ", j);
            nbtCompound.putInt("references", this.references);
            nbtCompound.put("BB", this.bounds.toNbt());
            NbtList nbtList = new NbtList();
            synchronized (this.pieces) {
                for (StructurePiece structurePiece : this.pieces) {
                    nbtList.add(structurePiece.toNbt());
                }
            }

            nbtCompound.put("Children", nbtList);
            this.writeValidityNbt(nbtCompound);
            return nbtCompound;
        } else {
            nbtCompound.putString("id", "INVALID");
            return nbtCompound;
        }
    }

    public void writeValidityNbt(NbtCompound nbtCompound) {
    }

    public void readNbt(WorldAccess worldAccess, NbtCompound nbtCompound) {
        this.chunkX = nbtCompound.getInt("ChunkX");
        this.chunkZ = nbtCompound.getInt("ChunkZ");
        this.references = nbtCompound.getInt("references");
        this.biome = nbtCompound.contains("biome")
            ? Registry.BIOME.getOrDefault(new Identifier(nbtCompound.getString("biome")))
            : worldAccess.getChunkSource()
                .getGenerator()
                .getBiomeSource()
                .getBiome(new BlockPos((this.chunkX << 4) + 9, 0, (this.chunkZ << 4) + 9), Biomes.PLAINS);
        if (nbtCompound.contains("BB")) {
            this.bounds = new StructureBox(nbtCompound.getIntArray("BB"));
        }

        NbtList nbtList = nbtCompound.getList("Children", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            this.pieces.add(StructureRegistry.getPieceFromNbt(nbtList.getCompound(i), worldAccess));
        }

        this.readValidityNbt(nbtCompound);
    }

    public void readValidityNbt(NbtCompound nbtCompound) {
    }

    protected void moveBelowSeaLevel(WorldView worldView, Random random, int i) {
        int j = worldView.getSeaLevel() - i;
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

    protected void moveBetweenYCoords(BlockView blockView, Random random, int i, int j) {
        int k = j - i + 1 - this.bounds.getSpanY();
        int l;
        if (k > 1) {
            l = i + random.nextInt(k);
        } else {
            l = i;
        }

        int n = l - this.bounds.minY;
        this.bounds.move(0, n, 0);

        for (StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, n, 0);
        }
    }

    public boolean isValid() {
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

    public BlockPos getLocatePos() {
        return new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);
    }

    public boolean canBeReferenced() {
        return this.references < this.getMaxReferences();
    }

    public void addReference() {
        this.references++;
    }

    protected int getMaxReferences() {
        return 1;
    }
}

