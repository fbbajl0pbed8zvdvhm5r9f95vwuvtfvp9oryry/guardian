package net.minecraft.server;

import java.util.Comparator;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.util.math.Vec3i;

public class DistancePlayerSorter implements Comparator<ServerPlayerEntity> {
    private final Vec3i pos;

    public DistancePlayerSorter(Vec3i var1) {
        this.pos = var1;
    }

    public int compare(ServerPlayerEntity var1, ServerPlayerEntity var2) {
        double var3 = var1.squaredDistanceTo(this.pos.x, this.pos.y, this.pos.z);
        double var5 = var2.squaredDistanceTo(this.pos.x, this.pos.y, this.pos.z);
        if (var3 < var5) {
            return -1;
        } else {
            return var3 > var5 ? 1 : 0;
        }
    }
}

