package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

@Environment(EnvType.CLIENT)
public class RedstoneUpdateOrderDebugRenderer implements DebugRenderer.Renderer {
    @Override
    public void render(double d, double cameraX, double cameraY, DebugDataStore store, Frustum frustum, float tickDelta) {
        store.forEachBlockData(DebugSubscriptionTypes.REDSTONE_WIRE_ORIENTATIONS, (blockPos, wireOrientation) -> {
            Vec3d vec3d = blockPos.toBottomCenterPos().subtract(0.0, 0.1, 0.0);
            GizmoDrawing.arrow(vec3d, vec3d.add(wireOrientation.getFront().getDoubleVector().multiply(0.5)), -16776961);
            GizmoDrawing.arrow(vec3d, vec3d.add(wireOrientation.getUp().getDoubleVector().multiply(0.4)), -65536);
            GizmoDrawing.arrow(vec3d, vec3d.add(wireOrientation.getRight().getDoubleVector().multiply(0.3)), -256);
        });
    }
}

