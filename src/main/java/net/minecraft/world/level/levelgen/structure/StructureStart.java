package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.Lists;
import com.mojang.serialization.DataResult;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MineshaftConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class StructureStart<C extends FeatureConfiguration> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructureStart<?> INVALID_START;
    private final StructureFeature<C> feature;
    protected final List<StructurePiece> pieces = Lists.newArrayList();
    protected BoundingBox boundingBox;
    private final ChunkPos chunkPos;
    private int references;
    protected final WorldgenRandom random;

    public StructureStart(StructureFeature<C> structureFeature, ChunkPos chunkPos, BoundingBox boundingBox, int i, long l) {
        this.feature = structureFeature;
        this.chunkPos = chunkPos;
        this.references = i;
        this.random = new WorldgenRandom();
        this.random.setLargeFeatureSeed(l, chunkPos.x, chunkPos.z);
        this.boundingBox = boundingBox;
    }

    public abstract void generatePieces(RegistryAccess var1, ChunkGenerator var2, StructureManager var3, ChunkPos var4, Biome var5, C var6, LevelHeightAccessor var7);

    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public List<StructurePiece> getPieces() {
        return this.pieces;
    }

    public void placeInChunk(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos) {
        synchronized(this.pieces) {
            if (!this.pieces.isEmpty()) {
                BoundingBox boundingBox2 = ((StructurePiece)this.pieces.get(0)).boundingBox;
                BlockPos blockPos = boundingBox2.getCenter();
                BlockPos blockPos2 = new BlockPos(blockPos.getX(), boundingBox2.y0, blockPos.getZ());
                Iterator<StructurePiece> iterator = this.pieces.iterator();

                while(iterator.hasNext()) {
                    StructurePiece structurePiece = (StructurePiece)iterator.next();
                    if (structurePiece.getBoundingBox().intersects(boundingBox) && !structurePiece.postProcess(worldGenLevel, structureFeatureManager, chunkGenerator, random, boundingBox, chunkPos, blockPos2)) {
                        iterator.remove();
                    }
                }

                this.calculateBoundingBox();
            }
        }
    }

    protected void calculateBoundingBox() {
        this.boundingBox = BoundingBox.getUnknownBox();
        Iterator var1 = this.pieces.iterator();

        while(var1.hasNext()) {
            StructurePiece structurePiece = (StructurePiece)var1.next();
            this.boundingBox.expand(structurePiece.getBoundingBox());
        }

    }

    public CompoundTag createTag(ServerLevel serverLevel, ChunkPos chunkPos) {
        CompoundTag compoundTag = new CompoundTag();
        if (this.isValid()) {
            compoundTag.putString("id", Registry.STRUCTURE_FEATURE.getKey(this.getFeature()).toString());
            compoundTag.putInt("ChunkX", chunkPos.x);
            compoundTag.putInt("ChunkZ", chunkPos.z);
            compoundTag.putInt("references", this.references);
            DataResult var10000 = BoundingBox.CODEC.encodeStart(NbtOps.INSTANCE, this.boundingBox);
            Logger var10001 = LOGGER;
            var10001.getClass();
            var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
                compoundTag.put("BB", tag);
            });
            ListTag listTag = new ListTag();
            synchronized(this.pieces) {
                Iterator var6 = this.pieces.iterator();

                while(true) {
                    if (!var6.hasNext()) {
                        break;
                    }

                    StructurePiece structurePiece = (StructurePiece)var6.next();
                    listTag.add(structurePiece.createTag(serverLevel));
                }
            }

            compoundTag.put("Children", listTag);
            return compoundTag;
        } else {
            compoundTag.putString("id", "INVALID");
            return compoundTag;
        }
    }

    protected void moveBelowSeaLevel(int i, int j, Random random, int k) {
        int l = i - k;
        int m = this.boundingBox.getYSpan() + j + 1;
        if (m < l) {
            m += random.nextInt(l - m);
        }

        int n = m - this.boundingBox.y1;
        this.boundingBox.move(0, n, 0);
        Iterator var8 = this.pieces.iterator();

        while(var8.hasNext()) {
            StructurePiece structurePiece = (StructurePiece)var8.next();
            structurePiece.move(0, n, 0);
        }

    }

    protected void moveInsideHeights(Random random, int i, int j) {
        int k = j - i + 1 - this.boundingBox.getYSpan();
        int m;
        if (k > 1) {
            m = i + random.nextInt(k);
        } else {
            m = i;
        }

        int n = m - this.boundingBox.y0;
        this.boundingBox.move(0, n, 0);
        Iterator var7 = this.pieces.iterator();

        while(var7.hasNext()) {
            StructurePiece structurePiece = (StructurePiece)var7.next();
            structurePiece.move(0, n, 0);
        }

    }

    public boolean isValid() {
        return !this.pieces.isEmpty();
    }

    public ChunkPos getChunkPos() {
        return this.chunkPos;
    }

    public BlockPos getLocatePos() {
        return new BlockPos(this.chunkPos.getMinBlockX(), 0, this.chunkPos.getMinBlockZ());
    }

    public boolean canBeReferenced() {
        return this.references < this.getMaxReferences();
    }

    public void addReference() {
        ++this.references;
    }

    public int getReferences() {
        return this.references;
    }

    protected int getMaxReferences() {
        return 1;
    }

    public StructureFeature<?> getFeature() {
        return this.feature;
    }

    static {
        INVALID_START = new StructureStart<MineshaftConfiguration>(StructureFeature.MINESHAFT, new ChunkPos(0, 0), BoundingBox.getUnknownBox(), 0, 0L) {
            public void generatePieces(RegistryAccess registryAccess, ChunkGenerator chunkGenerator, StructureManager structureManager, ChunkPos chunkPos, Biome biome, MineshaftConfiguration mineshaftConfiguration, LevelHeightAccessor levelHeightAccessor) {
            }
        };
    }
}

