package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;

public class MineshaftStart extends StructureStart {
    public MineshaftStart() {
    }

    public MineshaftStart(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        MineshaftPieces__Room var5 = new MineshaftPieces__Room(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.pieces.add(var5);
        var5.addChildren(var5, this.pieces, var2);
        this.findBounds();
        this.moveBelowSeaLevel(var1, var2, 10);
    }
}

