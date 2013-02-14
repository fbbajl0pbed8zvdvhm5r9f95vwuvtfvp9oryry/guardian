package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FortressPieces__Start extends FortressPieces__BridgeCrossing {
    public FortressPieces__FortressPieceWeight previous;
    public List<FortressPieces__FortressPieceWeight> bridgePieces;
    public List<FortressPieces__FortressPieceWeight> castlePieces;
    public ArrayList<StructurePiece> children = new ArrayList<>();

    public FortressPieces__Start(Random var1, int var2, int var3) {
        super(var1, var2, var3);
        this.bridgePieces = new ArrayList<>();

        for (FortressPieces__FortressPieceWeight var7 : FortressPieces.m_53584079()) {
            var7.amountGenerated = 0;
            this.bridgePieces.add(var7);
        }

        this.castlePieces = new ArrayList<>();

        for (FortressPieces__FortressPieceWeight var11 : FortressPieces.m_55661644()) {
            var11.amountGenerated = 0;
            this.castlePieces.add(var11);
        }
    }
}

