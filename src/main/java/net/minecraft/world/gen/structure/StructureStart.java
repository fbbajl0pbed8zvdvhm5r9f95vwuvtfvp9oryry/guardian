package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;

public abstract class StructureStart {
    public static final StructureStart f_36001486 = new StructureStart(Feature.MINESHAFT, 0, 0, Biomes.PLAINS, StructureBox.infinite(), 0, 0L) {
        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
        }
    };
    private final StructureFeature<?> f_26164508;
    protected final List<StructurePiece> pieces = Lists.newArrayList();
    protected StructureBox bounds;
    private final int chunkX;
    private final int chunkZ;
    private final Biome biome;
    private int references;
    protected final WorldGenRandom f_77382534;

    public StructureStart(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
        this.f_26164508 = structureFeature;
        this.chunkX = i;
        this.chunkZ = j;
        this.references = k;
        this.biome = biome;
        this.f_77382534 = new WorldGenRandom();
        this.f_77382534.setLargeFeatureSeed(l, i, j);
        this.bounds = structureBox;
    }

    public abstract void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome);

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

            this.findBounds();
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
        if (this.m_42672907()) {
            nbtCompound.putString("id", Registry.STRUCTURE_FEATURE.getKey(this.m_60520132()).toString());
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
            return nbtCompound;
        } else {
            nbtCompound.putString("id", "INVALID");
            return nbtCompound;
        }
    }

    protected void moveBelowSeaLevel(int i, Random random, int j) {
        int k = i - j;
        int l = this.bounds.getSpanY() + 1;
        if (l < k) {
            l += random.nextInt(k - l);
        }

        int m = l - this.bounds.maxY;
        this.bounds.move(0, m, 0);

        for (StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, m, 0);
        }
    }

    protected void moveBetweenYCoords(Random random, int i, int j) {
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

    public boolean m_42672907() {
        return !this.pieces.isEmpty();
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

    public StructureFeature<?> m_60520132() {
        return this.f_26164508;
    }
}

