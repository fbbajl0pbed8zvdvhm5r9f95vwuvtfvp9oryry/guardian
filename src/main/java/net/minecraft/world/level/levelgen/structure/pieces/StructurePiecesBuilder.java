package net.minecraft.world.level.levelgen.structure.pieces;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

public class StructurePiecesBuilder implements StructurePieceAccessor {
    private final List<StructurePiece> pieces = Lists.newArrayList();

    @Override
    public void addPiece(StructurePiece piece) {
        this.pieces.add(piece);
    }

    @Nullable
    @Override
    public StructurePiece findCollisionPiece(BoundingBox box) {
        return StructurePiece.findCollisionPiece(this.pieces, box);
    }

    @Deprecated
    public void offsetPiecesVertically(int offset) {
        for (StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, offset, 0);
        }
    }

    @Deprecated
    public int moveBelowSeaLevel(int seaLevel, int minY, RandomSource random, int i) {
        int j = seaLevel - i;
        BoundingBox boundingBox = this.getBoundingBox();
        int k = boundingBox.getYSpan() + minY + 1;
        if (k < j) {
            k += random.nextInt(j - k);
        }

        int l = k - boundingBox.maxY();
        this.offsetPiecesVertically(l);
        return l;
    }

    /** @deprecated */
    public void moveInsideHeights(RandomSource random, int i, int j) {
        BoundingBox boundingBox = this.getBoundingBox();
        int k = j - i + 1 - boundingBox.getYSpan();
        int l;
        if (k > 1) {
            l = i + random.nextInt(k);
        } else {
            l = i;
        }

        int n = l - boundingBox.minY();
        this.offsetPiecesVertically(n);
    }

    public PiecesContainer build() {
        return new PiecesContainer(this.pieces);
    }

    public void clear() {
        this.pieces.clear();
    }

    public boolean isEmpty() {
        return this.pieces.isEmpty();
    }

    public BoundingBox getBoundingBox() {
        return StructurePiece.createBoundingBox(this.pieces.stream());
    }
}

