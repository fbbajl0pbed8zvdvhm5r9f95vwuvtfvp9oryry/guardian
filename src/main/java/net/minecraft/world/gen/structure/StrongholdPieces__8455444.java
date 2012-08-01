package net.minecraft.world.gen.structure;

final class StrongholdPieces__8455444 extends StrongholdPieces__StrongholdPieceWeight {
    StrongholdPieces__8455444(Class var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean isValid(int var1) {
        return super.isValid(var1) && var1 > 4;
    }
}

