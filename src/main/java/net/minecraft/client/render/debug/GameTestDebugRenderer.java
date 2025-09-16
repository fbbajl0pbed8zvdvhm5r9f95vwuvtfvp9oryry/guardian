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

@Environment(EnvType.CLIENT)
public class GameTestDebugRenderer {
    private static final int field_62972 = 10000;
    private static final float MARKER_BOX_SIZE = 0.02F;
    private final Map<BlockPos, GameTestDebugRenderer.Marker> markers = Maps.newHashMap();

    public void addMarker(BlockPos absolutePos, BlockPos relativePos) {
        String string = relativePos.toShortString();
        this.markers.put(absolutePos, new GameTestDebugRenderer.Marker(-2147418368, string, Util.getMeasuringTimeMs() + 10000L));
    }

    public void clear() {
        this.markers.clear();
    }

    public void renderMarkers(MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        long l = Util.getMeasuringTimeMs();
        this.markers.entrySet().removeIf(entry -> l > entry.getValue().removalTime);
        this.markers.forEach((pos, marker) -> this.renderMarker(matrices, vertexConsumers, pos, marker));
    }

    private void renderMarker(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, GameTestDebugRenderer.Marker marker) {
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.02F, marker.getRed(), marker.getGreen(), marker.getBlue(), marker.getAlpha() * 0.75F);
        if (!marker.message.isEmpty()) {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 1.2;
            double f = pos.getZ() + 0.5;
            DebugRenderer.drawString(matrices, vertexConsumers, marker.message, d, e, f, Colors.WHITE, 0.01F, true, 0.0F, true);
        }
    }

    @Environment(EnvType.CLIENT)
    record Marker(int color, String message, long removalTime) {
        public float getRed() {
            return ColorHelper.getRedFloat(this.color);
        }

        public float getGreen() {
            return ColorHelper.getGreenFloat(this.color);
        }

        public float getBlue() {
            return ColorHelper.getBlueFloat(this.color);
        }

        public float getAlpha() {
            return ColorHelper.getAlphaFloat(this.color);
        }
    }
}

