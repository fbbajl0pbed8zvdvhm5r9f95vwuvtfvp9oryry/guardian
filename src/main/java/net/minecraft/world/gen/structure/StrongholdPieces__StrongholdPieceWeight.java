package net.minecraft.world.gen.structure;

class StrongholdPieces__StrongholdPieceWeight {
    public Class<? extends StrongholdPieces__StrongholdPiece> type;
    public final int weight;
    public int amountGenerated;
    public int maxAmount;

    public StrongholdPieces__StrongholdPieceWeight(Class<? extends StrongholdPieces__StrongholdPiece> var1, int var2, int var3) {
        this.type = var1;
        this.weight = var2;
        this.maxAmount = var3;
    }

    public boolean isValid(int var1) {
        return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
    }

    public boolean isValid() {
        return this.maxAmount == 0 || this.amountGenerated < this.maxAmount;
    }
}

