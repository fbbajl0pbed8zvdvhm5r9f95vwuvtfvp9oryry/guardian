package net.minecraft.client.render.entity.command;

import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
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
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BatchingEntityRenderCommandQueue implements EntityRenderCommandQueue {
    private final List<BatchingEntityRenderCommandQueue.ShadowPiecesCommand> shadowPiecesCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.FireCommand> fireCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LabelCommand> seeThroughLabelCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LabelCommand> labelCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.TextCommand> textCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.DebugHitboxCommand> debugHitboxCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LeashCommand> leashCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.BlockCommand> blockCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.FallingBlockCommand> fallingBlockCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.BlockStateModelCommand> blockStateModelCommands = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.ItemCommand> itemCommands = new ArrayList<>();
    private final Int2ObjectAVLTreeMap<Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>>> modelCommands = new Int2ObjectAVLTreeMap<>();
    private final List<BatchingEntityRenderCommandQueue.class_11744<?>> field_62045 = new ArrayList<>();
    private final Set<BatchingEntityRenderCommandQueue.RenderLayerAndOrder> renderLayerOrders = new ObjectOpenHashSet<>();
    private final Map<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> customCommands = new HashMap<>();
    private final Set<RenderLayer> renderLayers = new ObjectOpenHashSet<>();

    @Override
    public void pushDebugHitbox(MatrixStack matrices, EntityRenderState renderState, EntityHitboxAndView hitboxAndView) {
        this.debugHitboxCommands
            .add(new BatchingEntityRenderCommandQueue.DebugHitboxCommand(new Matrix4f(matrices.peek().getPositionMatrix()), renderState, hitboxAndView));
    }

    @Override
    public void pushShadowPieces(MatrixStack matrices, float shadowRadius, List<EntityRenderState.ShadowPiece> pieces) {
        MatrixStack.Entry entry = matrices.peek();
        this.shadowPiecesCommands.add(new BatchingEntityRenderCommandQueue.ShadowPiecesCommand(new Matrix4f(entry.getPositionMatrix()), shadowRadius, pieces));
    }

    @Override
    public void pushLabel(MatrixStack matrices, @Nullable Vec3d pos, Text label, boolean notSneaking, int light, double squaredDistanceToCamera) {
        if (pos != null) {
            int i = "deadmau5".equals(label.getString()) ? -10 : 0;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            matrices.push();
            matrices.translate(pos.x, pos.y + 0.5, pos.z);
            matrices.multiply(minecraftClient.getEntityRenderDispatcher().getRotation());
            matrices.scale(0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = new Matrix4f(matrices.peek().getPositionMatrix());
            float f = -minecraftClient.textRenderer.getWidth(label) / 2.0F;
            int j = (int)(minecraftClient.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
            if (notSneaking) {
                this.labelCommands
                    .add(
                        new BatchingEntityRenderCommandQueue.LabelCommand(
                            matrix4f, f, i, label, LightmapTextureManager.applyEmission(light, 2), -1, 0, squaredDistanceToCamera
                        )
                    );
                this.seeThroughLabelCommands
                    .add(new BatchingEntityRenderCommandQueue.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, squaredDistanceToCamera));
            } else {
                this.labelCommands
                    .add(new BatchingEntityRenderCommandQueue.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, squaredDistanceToCamera));
            }

            matrices.pop();
        }
    }

    @Override
    public void pushText(
        MatrixStack matrices,
        float x,
        float y,
        OrderedText text,
        boolean dropShadow,
        TextRenderer.TextLayerType layerType,
        int light,
        int color,
        int backgroundColor
    ) {
        this.textCommands
            .add(
                new BatchingEntityRenderCommandQueue.TextCommand(
                    new Matrix4f(matrices.peek().getPositionMatrix()), x, y, text, dropShadow, layerType, light, color, backgroundColor
                )
            );
    }

    @Override
    public void pushFire(MatrixStack matrices, EntityRenderState renderState, Quaternionf rotation) {
        this.fireCommands.add(new BatchingEntityRenderCommandQueue.FireCommand(matrices.peek().copy(), renderState, rotation));
    }

    @Override
    public void pushLeash(MatrixStack matrices, EntityRenderState.LeashData data) {
        this.leashCommands.add(new BatchingEntityRenderCommandQueue.LeashCommand(new Matrix4f(matrices.peek().getPositionMatrix()), data));
    }

    @Override
    public <S> void pushModel(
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
    ) {
        BatchingEntityRenderCommandQueue.ModelCommand<S> modelCommand = new BatchingEntityRenderCommandQueue.ModelCommand<>(
            matrices.peek().copy(), model, state, light, overlay, tintedColor, sprite, outlineColor
        );
        if (renderLayer.method_73243().getBlendFunction().isEmpty()) {
            this.modelCommands.computeIfAbsent(order, orderx -> new HashMap<>()).computeIfAbsent(renderLayer, layer -> new ArrayList<>()).add(modelCommand);
        } else {
            Vector3f vector3f = matrices.peek().getPositionMatrix().transformPosition(new Vector3f());
            this.field_62045.add(new BatchingEntityRenderCommandQueue.class_11744<>(modelCommand, renderLayer, order, vector3f));
        }
    }

    @Override
    public void pushBlock(MatrixStack matrices, BlockState state, int light, int overlay) {
        this.blockCommands.add(new BatchingEntityRenderCommandQueue.BlockCommand(matrices.peek().copy(), state, light, overlay));
    }

    @Override
    public void pushFallingBlock(MatrixStack matrices, FallingBlockEntityRenderState renderState) {
        this.fallingBlockCommands.add(new BatchingEntityRenderCommandQueue.FallingBlockCommand(new Matrix4f(matrices.peek().getPositionMatrix()), renderState));
    }

    @Override
    public void pushBlockStateModel(MatrixStack matrices, RenderLayer renderLayer, BlockStateModel model, float r, float g, float b, int light, int overlay) {
        this.blockStateModelCommands
            .add(new BatchingEntityRenderCommandQueue.BlockStateModelCommand(matrices.peek().copy(), renderLayer, model, r, g, b, light, overlay));
    }

    @Override
    public void pushItem(MatrixStack matrices, ItemRenderState renderState, int light, int overlay) {
        this.itemCommands.add(new BatchingEntityRenderCommandQueue.ItemCommand(matrices.peek().copy(), renderState, light, overlay));
    }

    @Override
    public void pushCustom(MatrixStack matrices, RenderLayer renderLayer, EntityRenderCommandQueue.Custom vertices) {
        List<BatchingEntityRenderCommandQueue.CustomCommand> list = this.customCommands.computeIfAbsent(renderLayer, layer -> new ArrayList<>());
        list.add(new BatchingEntityRenderCommandQueue.CustomCommand(matrices.peek().copy(), vertices));
    }

    public List<BatchingEntityRenderCommandQueue.ShadowPiecesCommand> shadowPiecesCommands() {
        return this.shadowPiecesCommands;
    }

    public List<BatchingEntityRenderCommandQueue.FireCommand> fireCommands() {
        return this.fireCommands;
    }

    public List<BatchingEntityRenderCommandQueue.LabelCommand> seeThroughLabelCommands() {
        return this.seeThroughLabelCommands;
    }

    public List<BatchingEntityRenderCommandQueue.LabelCommand> labelCommands() {
        return this.labelCommands;
    }

    public List<BatchingEntityRenderCommandQueue.TextCommand> textCommands() {
        return this.textCommands;
    }

    public List<BatchingEntityRenderCommandQueue.DebugHitboxCommand> debugHitboxCommands() {
        return this.debugHitboxCommands;
    }

    public List<BatchingEntityRenderCommandQueue.LeashCommand> leashCommands() {
        return this.leashCommands;
    }

    public List<BatchingEntityRenderCommandQueue.BlockCommand> blockCommands() {
        return this.blockCommands;
    }

    public List<BatchingEntityRenderCommandQueue.FallingBlockCommand> fallingBlockCommands() {
        return this.fallingBlockCommands;
    }

    public List<BatchingEntityRenderCommandQueue.BlockStateModelCommand> blockStateModelCommands() {
        return this.blockStateModelCommands;
    }

    public List<BatchingEntityRenderCommandQueue.ItemCommand> itemCommands() {
        return this.itemCommands;
    }

    public Int2ObjectAVLTreeMap<Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>>> modelCommands() {
        return this.modelCommands;
    }

    public List<BatchingEntityRenderCommandQueue.class_11744<?>> method_73245() {
        return this.field_62045;
    }

    public Map<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> customCommands() {
        return this.customCommands;
    }

    public void clear() {
        this.shadowPiecesCommands.clear();
        this.fireCommands.clear();
        this.labelCommands.clear();
        this.seeThroughLabelCommands.clear();
        this.textCommands.clear();
        this.debugHitboxCommands.clear();
        this.leashCommands.clear();
        this.blockCommands.clear();
        this.fallingBlockCommands.clear();
        this.blockStateModelCommands.clear();
        this.itemCommands.clear();
        this.field_62045.clear();

        for (it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>>> entry : this.modelCommands
            .int2ObjectEntrySet()) {
            int i = entry.getIntKey();

            for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> entry2 : entry.getValue().entrySet()) {
                List<BatchingEntityRenderCommandQueue.ModelCommand<?>> list = entry2.getValue();
                if (!list.isEmpty()) {
                    this.renderLayerOrders.add(new BatchingEntityRenderCommandQueue.RenderLayerAndOrder(entry2.getKey(), i));
                    list.clear();
                }
            }
        }

        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> entry3 : this.customCommands.entrySet()) {
            if (!entry3.getValue().isEmpty()) {
                this.renderLayers.add(entry3.getKey());
                entry3.getValue().clear();
            }
        }
    }

    public void onNextFrame() {
        this.modelCommands.int2ObjectEntrySet().removeIf(entry -> {
            int i = entry.getIntKey();
            Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> map = entry.getValue();
            map.keySet().removeIf(layer -> !this.renderLayerOrders.contains(new BatchingEntityRenderCommandQueue.RenderLayerAndOrder(layer, i)));
            return map.isEmpty();
        });
        this.renderLayerOrders.clear();
        this.customCommands.keySet().removeIf(layer -> !this.renderLayers.contains(layer));
        this.renderLayers.clear();
    }

    @Environment(EnvType.CLIENT)
    public record BlockCommand(MatrixStack.Entry pose, BlockState state, int lightCoords, int overlayCoords) {
    }

    @Environment(EnvType.CLIENT)
    public record BlockStateModelCommand(
        MatrixStack.Entry pose, RenderLayer renderType, BlockStateModel model, float r, float g, float b, int lightCoords, int overlayCoords
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record CustomCommand(MatrixStack.Entry pose, EntityRenderCommandQueue.Custom customGeometryRenderer) {
    }

    @Environment(EnvType.CLIENT)
    public record DebugHitboxCommand(Matrix4f pose, EntityRenderState renderState, EntityHitboxAndView hitboxAndView) {
    }

    @Environment(EnvType.CLIENT)
    public record FallingBlockCommand(Matrix4f pose, FallingBlockEntityRenderState renderState) {
    }

    @Environment(EnvType.CLIENT)
    public record FireCommand(MatrixStack.Entry pose, EntityRenderState renderState, Quaternionf rotation) {
    }

    @Environment(EnvType.CLIENT)
    public record ItemCommand(MatrixStack.Entry pose, ItemRenderState state, int lightCoords, int overlayCoords) {
    }

    @Environment(EnvType.CLIENT)
    public record LabelCommand(Matrix4f pose, float x, float y, Text text, int lightCoords, int color, int backgroundColor, double distanceToCameraSq) {
    }

    @Environment(EnvType.CLIENT)
    public record LeashCommand(Matrix4f pose, EntityRenderState.LeashData leashState) {
    }

    @Environment(EnvType.CLIENT)
    public record ModelCommand<S>(
        MatrixStack.Entry pose, Model<? super S> model, S state, int lightCoords, int overlayCoords, int tintedColor, @Nullable Sprite sprite, int outlineColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    record RenderLayerAndOrder(RenderLayer renderType, int order) {
    }

    @Environment(EnvType.CLIENT)
    public record ShadowPiecesCommand(Matrix4f pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
    }

    @Environment(EnvType.CLIENT)
    public record TextCommand(
        Matrix4f pose,
        float x,
        float y,
        OrderedText string,
        boolean dropShadow,
        TextRenderer.TextLayerType displayMode,
        int lightCoords,
        int color,
        int backgroundColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record class_11744<S>(BatchingEntityRenderCommandQueue.ModelCommand<S> modelSubmit, RenderLayer renderType, int order, Vector3f position) {
    }
}

