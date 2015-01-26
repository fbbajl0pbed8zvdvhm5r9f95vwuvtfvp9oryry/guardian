package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;

public class MineshaftStart extends StructureStart {
    public MineshaftStart() {
    }

    public MineshaftStart(World world, Random random, int i, int j) {
        super(i, j);
        MineshaftPieces.Room room = new MineshaftPieces.Room(0, random, (i << 4) + 2, (j << 4) + 2);
        this.pieces.add(room);
        room.addChildren(room, this.pieces, random);
        this.findBounds();
        this.moveBelowSeaLevel(world, random, 10);
    }
}

