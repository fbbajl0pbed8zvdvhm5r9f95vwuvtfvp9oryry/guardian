package net.minecraft.client.render.entity.command;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.FallingBlockEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public interface EntityRenderCommandQueue {
    void pushDebugHitbox(MatrixStack matrices, EntityRenderState renderState, EntityHitboxAndView hitboxAndView);

    void pushShadowPieces(MatrixStack matrices, float shadowRadius, List<EntityRenderState.ShadowPiece> pieces);

    void pushLabel(MatrixStack matrices, @Nullable Vec3d pos, Text label, boolean notSneaking, int light, double squaredDistanceToCamera);

    void pushText(
        MatrixStack matrices,
        float x,
        float y,
        OrderedText text,
        boolean dropShadow,
        TextRenderer.TextLayerType layerType,
        int light,
        int color,
        int backgroundColor
    );

    void pushFire(MatrixStack matrices, EntityRenderState renderState, Quaternionf rotation);

    void pushLeash(MatrixStack matrices, EntityRenderState.LeashData data);

    <S> void pushModel(
        Model<? super S> model,
        S state,
        MatrixStack matrices,
        RenderLayer renderLayer,
        int light,
        int overlay,
        int tintedColor,
        @Nullable Sprite sprite,
        int outlineColor,
        int order
    );

    default <S> void pushModel(Model<? super S> model, S state, MatrixStack matrices, RenderLayer renderLayer, int light, int overlay, int outlineColor) {
        this.pushModel(model, state, matrices, renderLayer, light, overlay, -1, null, outlineColor, 0);
    }

    void pushBlock(MatrixStack matrices, BlockState state, int light, int overlay);

    void pushFallingBlock(MatrixStack matrices, FallingBlockEntityRenderState renderState);

    void pushBlockStateModel(MatrixStack matrices, RenderLayer renderLayer, BlockStateModel model, float r, float g, float b, int light, int overlay);

    void pushItem(MatrixStack matrices, ItemRenderState renderState, int light, int overlay);

    void pushCustom(MatrixStack matrices, RenderLayer renderLayer, EntityRenderCommandQueue.Custom vertices);

    @Environment(EnvType.CLIENT)
    interface Custom {
        void render(MatrixStack.Entry matricesEntry, VertexConsumer vertexConsumer);
    }
}

