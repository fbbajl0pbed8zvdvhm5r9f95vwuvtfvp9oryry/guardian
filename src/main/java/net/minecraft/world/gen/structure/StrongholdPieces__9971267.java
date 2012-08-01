package net.minecraft.world.gen.structure;

final class StrongholdPieces__9971267 extends StrongholdPieces__StrongholdPieceWeight {
    StrongholdPieces__9971267(Class var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean isValid(int var1) {
        return super.isValid(var1) && var1 > 5;
    }
}

