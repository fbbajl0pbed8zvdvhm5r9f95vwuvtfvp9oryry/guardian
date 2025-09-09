package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class class_11689$class_12050 {
    final List<OrderedRenderCommandQueueImpl.LabelCommand> field_62987 = new ArrayList<>();
    final List<OrderedRenderCommandQueueImpl.LabelCommand> field_62988 = new ArrayList<>();

    public void method_74829(MatrixStack matrixStack, @Nullable Vec3d vec3d, Text text, boolean bl, int i, double d) {
        if (vec3d != null) {
            int j = "deadmau5".equals(text.getString()) ? -10 : 0;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            matrixStack.push();
            matrixStack.translate(vec3d.x, vec3d.y + 0.5, vec3d.z);
            matrixStack.multiply(minecraftClient.getEntityRenderDispatcher().getRotation());
            matrixStack.scale(0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = new Matrix4f(matrixStack.peek().getPositionMatrix());
            float f = -minecraftClient.textRenderer.getWidth(text) / 2.0F;
            int k = (int)(minecraftClient.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
            if (bl) {
                this.field_62988
                    .add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, j, text, LightmapTextureManager.applyEmission(i, 2), -1, 0, d));
                this.field_62987.add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, j, text, i, -2130706433, k, d));
            } else {
                this.field_62988.add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, j, text, i, -2130706433, k, d));
            }

            matrixStack.pop();
        }
    }

    public void method_74828() {
        this.field_62988.clear();
        this.field_62987.clear();
    }
}

