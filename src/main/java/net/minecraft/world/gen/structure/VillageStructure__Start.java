package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.world.World;

class VillageStructure__Start extends StructureStart {
    private boolean valid = false;

    public VillageStructure__Start(World var1, Random var2, int var3, int var4, int var5) {
        ArrayList var6 = VillagePieces.getPieceWeights(var2, var5);
        VillagePieces__Start var7 = new VillagePieces__Start(var1.getBiomeSource(), 0, var2, (var3 << 4) + 2, (var4 << 4) + 2, var6, var5);
        this.pieces.add(var7);
        var7.addChildren(var7, this.pieces, var2);
        ArrayList var8 = var7.roadPieces;
        ArrayList var9 = var7.buildingPieces;

        while (!var8.isEmpty() || !var9.isEmpty()) {
            if (var8.isEmpty()) {
                int var10 = var2.nextInt(var9.size());
                StructurePiece var11 = (StructurePiece)var9.remove(var10);
                var11.addChildren(var7, this.pieces, var2);
            } else {
                int var13 = var2.nextInt(var8.size());
                StructurePiece var15 = (StructurePiece)var8.remove(var13);
                var15.addChildren(var7, this.pieces, var2);
            }
        }

        this.findBounds();
        int var14 = 0;

        for (StructurePiece var12 : this.pieces) {
            if (!(var12 instanceof VillagePieces__RoadPiece)) {
                var14++;
            }
        }

        this.valid = var14 > 2;
    }

    @Override
    public boolean isValid() {
        return this.valid;
    }
}

