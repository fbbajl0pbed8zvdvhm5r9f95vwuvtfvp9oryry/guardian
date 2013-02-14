package net.minecraft.world.gen.structure;

class FortressPieces__FortressPieceWeight {
    public Class<? extends FortressPieces__FortressPiece> type;
    public final int weight;
    public int amountGenerated;
    public int maxAmount;
    public boolean isConnectorPiece;

    public FortressPieces__FortressPieceWeight(Class<? extends FortressPieces__FortressPiece> var1, int var2, int var3, boolean var4) {
        this.type = var1;
        this.weight = var2;
        this.maxAmount = var3;
        this.isConnectorPiece = var4;
    }

    public FortressPieces__FortressPieceWeight(Class<? extends FortressPieces__FortressPiece> var1, int var2, int var3) {
        this(var1, var2, var3, false);
    }

    public boolean isValid(int var1) {
        return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
    }

    public boolean isValid() {
        return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
    }
}

