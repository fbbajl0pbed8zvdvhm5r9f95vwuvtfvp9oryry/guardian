package net.minecraft.client.renderer.debug;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class NeighborsUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
    @Override
    public void emitGizmos(double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum, float partialTick) {
        int i = DebugSubscriptions.NEIGHBOR_UPDATES.expireAfterTicks();
        double d = 1.0 / (i * 2);
        Map<BlockPos, NeighborsUpdateRenderer.LastUpdate> map = new HashMap<>();
        debugValueAccess.forEachEvent(DebugSubscriptions.NEIGHBOR_UPDATES, (blockPos, ix, j) -> {
            long l = j - ix;
            NeighborsUpdateRenderer.LastUpdate lastUpdate = map.getOrDefault(blockPos, NeighborsUpdateRenderer.LastUpdate.NONE);
            map.put(blockPos, lastUpdate.tryCount((int)l));
        });

        for (Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> entry : map.entrySet()) {
            BlockPos blockPos = entry.getKey();
            NeighborsUpdateRenderer.LastUpdate lastUpdate = entry.getValue();
            AABB aABB = new AABB(blockPos).inflate(0.002).deflate(d * lastUpdate.age);
            Gizmos.cuboid(aABB, GizmoStyle.stroke(-1));
        }

        for (Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> entry2 : map.entrySet()) {
            BlockPos blockPos2 = entry2.getKey();
            NeighborsUpdateRenderer.LastUpdate lastUpdate2 = entry2.getValue();
            Gizmos.billboardText(String.valueOf(lastUpdate2.count), Vec3.atCenterOf(blockPos2), TextGizmo.Style.whiteAndCentered());
        }
    }

    @Environment(EnvType.CLIENT)
    record LastUpdate(int count, int age) {
        static final NeighborsUpdateRenderer.LastUpdate NONE = new NeighborsUpdateRenderer.LastUpdate(0, Integer.MAX_VALUE);

        public NeighborsUpdateRenderer.LastUpdate tryCount(int age) {
            if (age == this.age) {
                return new NeighborsUpdateRenderer.LastUpdate(this.count + 1, age);
            } else {
                return age < this.age ? new NeighborsUpdateRenderer.LastUpdate(1, age) : this;
            }
        }
    }
}

