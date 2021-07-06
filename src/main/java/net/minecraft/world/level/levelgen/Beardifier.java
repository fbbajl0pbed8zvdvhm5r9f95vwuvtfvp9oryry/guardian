package net.minecraft.world.level.levelgen;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.Util;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.feature.NoiseEffect;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.JigsawJunction;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/**
 * Modifies terrain noise to be flatter near structures such as villages.
 */
public class Beardifier {
    public static final Beardifier NO_BEARDS = new Beardifier();
    public static final int BEARD_KERNEL_RADIUS = 12;
    private static final int BEARD_KERNEL_SIZE = 24;
    private static final float[] BEARD_KERNEL = Util.make(new float[13824], array -> {
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                for (int k = 0; k < 24; k++) {
                    array[i * 24 * 24 + j * 24 + k] = (float)computeBeardContribution(j - 12, k - 12, i - 12);
                }
            }
        }
    });
    private final ObjectList<StructurePiece> rigids;
    private final ObjectList<JigsawJunction> junctions;
    private final ObjectListIterator<StructurePiece> pieceIterator;
    private final ObjectListIterator<JigsawJunction> junctionIterator;

    protected Beardifier(StructureFeatureManager structureFeatureManager, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        this.junctions = new ObjectArrayList<>(32);
        this.rigids = new ObjectArrayList<>(10);

        for (StructureFeature<?> structureFeature : StructureFeature.NOISE_AFFECTING_FEATURES) {
            structureFeatureManager.startsForFeature(SectionPos.bottomOf(chunk), structureFeature).forEach(structureStart -> {
                for (StructurePiece structurePiece : structureStart.getPieces()) {
                    if (structurePiece.isCloseToChunk(chunkPos, 12)) {
                        if (structurePiece instanceof PoolElementStructurePiece poolElementStructurePiece) {
                            StructureTemplatePool.Projection projection = poolElementStructurePiece.getElement().getProjection();
                            if (projection == StructureTemplatePool.Projection.RIGID) {
                                this.rigids.add(poolElementStructurePiece);
                            }

                            for (JigsawJunction jigsawJunction : poolElementStructurePiece.getJunctions()) {
                                int k = jigsawJunction.getSourceX();
                                int l = jigsawJunction.getSourceZ();
                                if (k > i - 12 && l > j - 12 && k < i + 15 + 12 && l < j + 15 + 12) {
                                    this.junctions.add(jigsawJunction);
                                }
                            }
                        } else {
                            this.rigids.add(structurePiece);
                        }
                    }
                }
            });
        }

        this.pieceIterator = this.rigids.iterator();
        this.junctionIterator = this.junctions.iterator();
    }

    private Beardifier() {
        this.junctions = new ObjectArrayList<>();
        this.rigids = new ObjectArrayList<>();
        this.pieceIterator = this.rigids.iterator();
        this.junctionIterator = this.junctions.iterator();
    }

    protected double beardifyOrBury(int x, int y, int z) {
        double d = 0.0;

        while (this.pieceIterator.hasNext()) {
            StructurePiece structurePiece = this.pieceIterator.next();
            BoundingBox boundingBox = structurePiece.getBoundingBox();
            int i = Math.max(0, Math.max(boundingBox.minX() - x, x - boundingBox.maxX()));
            int j = y
                - (
                    boundingBox.minY()
                        + (structurePiece instanceof PoolElementStructurePiece ? ((PoolElementStructurePiece)structurePiece).getGroundLevelDelta() : 0)
                );
            int k = Math.max(0, Math.max(boundingBox.minZ() - z, z - boundingBox.maxZ()));
            NoiseEffect noiseEffect = structurePiece.getNoiseEffect();
            if (noiseEffect == NoiseEffect.BURY) {
                d += getBuryContribution(i, j, k);
            } else if (noiseEffect == NoiseEffect.BEARD) {
                d += getBeardContribution(i, j, k) * 0.8;
            }
        }

        this.pieceIterator.back(this.rigids.size());

        while (this.junctionIterator.hasNext()) {
            JigsawJunction jigsawJunction = this.junctionIterator.next();
            int l = x - jigsawJunction.getSourceX();
            int m = y - jigsawJunction.getSourceGroundY();
            int n = z - jigsawJunction.getSourceZ();
            d += getBeardContribution(l, m, n) * 0.4;
        }

        this.junctionIterator.back(this.junctions.size());
        return d;
    }

    private static double getBuryContribution(int x, int y, int z) {
        double d = Mth.length(x, y / 2.0, z);
        return Mth.clampedMap(d, 0.0, 6.0, 1.0, 0.0);
    }

    private static double getBeardContribution(int x, int y, int z) {
        int i = x + 12;
        int j = y + 12;
        int k = z + 12;
        if (i < 0 || i >= 24) {
            return 0.0;
        } else if (j < 0 || j >= 24) {
            return 0.0;
        } else {
            return k >= 0 && k < 24 ? BEARD_KERNEL[k * 24 * 24 + i * 24 + j] : 0.0;
        }
    }

    private static double computeBeardContribution(int x, int y, int z) {
        double d = x * x + z * z;
        double e = y + 0.5;
        double f = e * e;
        double g = Math.pow(Math.E, -(f / 16.0 + d / 16.0));
        double h = -e * Mth.fastInvSqrt(f / 2.0 + d / 2.0) / 2.0;
        return h * g;
    }
}

