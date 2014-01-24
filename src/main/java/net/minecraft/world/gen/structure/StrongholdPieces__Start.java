package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;

public class StrongholdPieces__Start extends StrongholdPieces__SpiralStaircase {
    public StrongholdPieces__StrongholdPieceWeight previous;
    public StrongholdPieces__EndPortalRoom endPortalRoom;
    public List children = Lists.newArrayList();

    public StrongholdPieces__Start() {
    }

    public StrongholdPieces__Start(int var1, Random var2, int var3, int var4) {
        super(0, var2, var3, var4);
    }

    @Override
    public BlockPos getCenterPos() {
        return this.endPortalRoom != null ? this.endPortalRoom.getCenterPos() : super.getCenterPos();
    }
}

