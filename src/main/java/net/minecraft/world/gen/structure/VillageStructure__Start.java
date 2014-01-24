package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class VillageStructure__Start extends StructureStart {
    private boolean valid;

    public VillageStructure__Start() {
    }

    public VillageStructure__Start(World var1, Random var2, int var3, int var4, int var5) {
        super(var3, var4);
        List var6 = VillagePieces.getPieceWeights(var2, var5);
        VillagePieces__Start var7 = new VillagePieces__Start(var1.getBiomeSource(), 0, var2, (var3 << 4) + 2, (var4 << 4) + 2, var6, var5);
        this.pieces.add(var7);
        var7.addChildren(var7, this.pieces, var2);
        List var8 = var7.roadPieces;
        List var9 = var7.buildingPieces;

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

    @Override
    public void writeValidityNbt(NbtCompound var1) {
        super.writeValidityNbt(var1);
        var1.putBoolean("Valid", this.valid);
    }

    @Override
    public void readValidityNbt(NbtCompound var1) {
        super.readValidityNbt(var1);
        this.valid = var1.getBoolean("Valid");
    }
}

