package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.debug.DebugDataStore;

@Environment(EnvType.CLIENT)
public class GameTestDebugRenderer implements DebugRenderer.Renderer {
    private static final int field_62972 = 10000;
    private static final float MARKER_BOX_SIZE = 0.02F;
    private final Map<BlockPos, GameTestDebugRenderer.Marker> markers = Maps.newHashMap();

    public void method_74792(BlockPos blockPos, BlockPos blockPos2) {
        String string = blockPos2.toShortString();
        this.markers.put(blockPos, new GameTestDebugRenderer.Marker(-2147418368, string, Util.getMeasuringTimeMs() + 10000L));
    }

    @Override
    public void clear() {
        this.markers.clear();
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store) {
        long l = Util.getMeasuringTimeMs();
        this.markers.entrySet().removeIf(entry -> l > entry.getValue().removalTime);
        this.markers.forEach((pos, marker) -> this.renderMarker(matrices, vertexConsumers, pos, marker));
    }

    private void renderMarker(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, GameTestDebugRenderer.Marker marker) {
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.02F, marker.getRed(), marker.getBlue(), marker.getGreen(), marker.getAlpha() * 0.75F);
        if (!marker.message.isEmpty()) {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 1.2;
            double f = pos.getZ() + 0.5;
            DebugRenderer.drawString(matrices, vertexConsumers, marker.message, d, e, f, Colors.WHITE, 0.01F, true, 0.0F, true);
        }
    }

    @Environment(EnvType.CLIENT)
    static class Marker {
        public int color;
        public String message;
        public long removalTime;

        public Marker(int color, String message, long removalTime) {
            this.color = color;
            this.message = message;
            this.removalTime = removalTime;
        }

        public float getRed() {
            return ColorHelper.getRedFloat(this.color);
        }

        public float getBlue() {
            return ColorHelper.getGreenFloat(this.color);
        }

        public float getGreen() {
            return ColorHelper.getBlueFloat(this.color);
        }

        public float getAlpha() {
            return ColorHelper.getAlphaFloat(this.color);
        }
    }
}

