package net.minecraft.server;

import java.util.Comparator;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class class_1384 implements Comparator {
    private final BlockPos blockPos;

    public class_1384(BlockPos var1) {
        this.blockPos = var1;
    }

    public int compare(ServerPlayerEntity var1, ServerPlayerEntity var2) {
        double var3 = var1.squaredDistanceTo(this.blockPos.x, this.blockPos.y, this.blockPos.z);
        double var5 = var2.squaredDistanceTo(this.blockPos.x, this.blockPos.y, this.blockPos.z);
        if (var3 < var5) {
            return -1;
        } else {
            return var3 > var5 ? 1 : 0;
        }
    }
}

