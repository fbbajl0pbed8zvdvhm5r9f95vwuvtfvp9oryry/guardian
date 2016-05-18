package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;

public class MineshaftStart extends StructureStart {
    private MineshaftStructure.Variant variant;

    public MineshaftStart() {
    }

    public MineshaftStart(World world, Random random, int i, int j, MineshaftStructure.Variant variant) {
        super(i, j);
        this.variant = variant;
        MineshaftPieces.Room room = new MineshaftPieces.Room(0, random, (i << 4) + 2, (j << 4) + 2, this.variant);
        this.pieces.add(room);
        room.addChildren(room, this.pieces, random);
        this.findBounds();
        if (variant == MineshaftStructure.Variant.MESA) {
            int k = -5;
            int l = world.getSeaLevel() - this.bounds.maxY + this.bounds.getSpanY() / 2 - -5;
            this.bounds.move(0, l, 0);

            for (StructurePiece structurePiece : this.pieces) {
                structurePiece.move(0, l, 0);
            }
        } else {
            this.moveBelowSeaLevel(world, random, 10);
        }
    }
}

