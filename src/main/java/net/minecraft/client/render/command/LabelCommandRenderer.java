package net.minecraft.client.render.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class LabelCommandRenderer {
    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, TextRenderer renderer) {
        LabelCommandRenderer.Commands commands = queue.getLabelCommands();
        commands.seethroughLabels.sort(Comparator.comparing(OrderedRenderCommandQueueImpl.LabelCommand::distanceToCameraSq).reversed());

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand : commands.seethroughLabels) {
            renderer.draw(
                labelCommand.text(),
                labelCommand.x(),
                labelCommand.y(),
                labelCommand.color(),
                false,
                labelCommand.matricesEntry(),
                vertexConsumers,
                TextRenderer.TextLayerType.SEE_THROUGH,
                labelCommand.backgroundColor(),
                labelCommand.lightCoords()
            );
        }

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand2 : commands.normalLabels) {
            renderer.draw(
                labelCommand2.text(),
                labelCommand2.x(),
                labelCommand2.y(),
                labelCommand2.color(),
                false,
                labelCommand2.matricesEntry(),
                vertexConsumers,
                TextRenderer.TextLayerType.NORMAL,
                labelCommand2.backgroundColor(),
                labelCommand2.lightCoords()
            );
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Commands {
        final List<OrderedRenderCommandQueueImpl.LabelCommand> seethroughLabels = new ArrayList<>();
        final List<OrderedRenderCommandQueueImpl.LabelCommand> normalLabels = new ArrayList<>();

        public void add(
            MatrixStack matrices, @Nullable Vec3d pos, Text label, boolean seethrough, int light, double distanceToCameraSq, CameraRenderState cameraState
        ) {
            if (pos != null) {
                int i = "deadmau5".equals(label.getString()) ? -10 : 0;
                MinecraftClient minecraftClient = MinecraftClient.getInstance();
                matrices.push();
                matrices.translate(pos.x, pos.y + 0.5, pos.z);
                matrices.multiply(cameraState.orientation);
                matrices.scale(0.025F, -0.025F, 0.025F);
                Matrix4f matrix4f = new Matrix4f(matrices.peek().getPositionMatrix());
                float f = -minecraftClient.textRenderer.getWidth(label) / 2.0F;
                int j = (int)(minecraftClient.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
                if (seethrough) {
                    this.normalLabels
                        .add(
                            new OrderedRenderCommandQueueImpl.LabelCommand(
                                matrix4f, f, i, label, LightmapTextureManager.applyEmission(light, 2), -1, 0, distanceToCameraSq
                            )
                        );
                    this.seethroughLabels.add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, distanceToCameraSq));
                } else {
                    this.normalLabels.add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, distanceToCameraSq));
                }

                matrices.pop();
            }
        }

        public void clear() {
            this.normalLabels.clear();
            this.seethroughLabels.clear();
        }
    }
}

