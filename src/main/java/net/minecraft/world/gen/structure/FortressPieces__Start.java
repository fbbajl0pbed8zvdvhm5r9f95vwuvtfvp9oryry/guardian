package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;

public class FortressPieces__Start extends FortressPieces__BridgeCrossing {
    public FortressPieces__FortressPieceWeight previous;
    public List bridgePieces;
    public List castlePieces;
    public List children = Lists.newArrayList();

    public FortressPieces__Start() {
    }

    public FortressPieces__Start(Random var1, int var2, int var3) {
        super(var1, var2, var3);
        this.bridgePieces = Lists.newArrayList();

        for (FortressPieces__FortressPieceWeight var7 : FortressPieces.m_53584079()) {
            var7.amountGenerated = 0;
            this.bridgePieces.add(var7);
        }

        this.castlePieces = Lists.newArrayList();

        for (FortressPieces__FortressPieceWeight var11 : FortressPieces.m_55661644()) {
            var11.amountGenerated = 0;
            this.castlePieces.add(var11);
        }
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
    }
}

