package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.world.World;

class StrongholdStructure__Start extends StructureStart {
    public StrongholdStructure__Start(World var1, Random var2, int var3, int var4) {
        StrongholdPieces.resetWeights();
        StrongholdPieces__Start var5 = new StrongholdPieces__Start(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.pieces.add(var5);
        var5.addChildren(var5, this.pieces, var2);
        ArrayList var6 = var5.children;

        while (!var6.isEmpty()) {
            int var7 = var2.nextInt(var6.size());
            StructurePiece var8 = (StructurePiece)var6.remove(var7);
            var8.addChildren(var5, this.pieces, var2);
        }

        this.findBounds();
        this.moveBelowSeaLevel(var1, var2, 10);
    }
}

