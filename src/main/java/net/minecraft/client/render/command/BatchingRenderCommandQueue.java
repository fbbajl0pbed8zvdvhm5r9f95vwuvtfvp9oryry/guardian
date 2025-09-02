package net.minecraft.client.render.command;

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
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.MovingBlockRenderState;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BatchingRenderCommandQueue implements RenderCommandQueue {
    private final List<OrderedRenderCommandQueueImpl.ShadowPiecesCommand> shadowPiecesCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.FireCommand> fireCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.LabelCommand> seeThroughLabelCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.LabelCommand> labelCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.TextCommand> textCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.DebugHitboxCommand> debugHitboxCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.LeashCommand> leashCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.BlockCommand> blockCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.MovingBlockCommand> movingBlockCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.BlockStateModelCommand> blockStateModelCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.ItemCommand> itemCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueue.LayeredCustom> layeredCustomCommands = new ArrayList<>();
    private final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> modelCommands = new HashMap<>();
    private final List<OrderedRenderCommandQueueImpl.BlendedModelCommand<?>> blendedModelCommands = new ArrayList<>();
    private final Set<RenderLayer> modelRenderLayers = new ObjectOpenHashSet<>();
    private final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> modelPartCommands = new HashMap<>();
    private final Set<RenderLayer> modelPartRenderLayers = new ObjectOpenHashSet<>();
    private final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> customCommands = new HashMap<>();
    private final Set<RenderLayer> customRenderLayers = new ObjectOpenHashSet<>();
    private final OrderedRenderCommandQueueImpl orderedQueueImpl;
    private boolean hasCommands = false;

    public BatchingRenderCommandQueue(OrderedRenderCommandQueueImpl orderedQueueImpl) {
        this.orderedQueueImpl = orderedQueueImpl;
    }

    @Override
    public void submitDebugHitbox(MatrixStack matrices, EntityRenderState renderState, EntityHitboxAndView debugHitbox) {
        this.hasCommands = true;
        this.debugHitboxCommands
            .add(new OrderedRenderCommandQueueImpl.DebugHitboxCommand(new Matrix4f(matrices.peek().getPositionMatrix()), renderState, debugHitbox));
    }

    @Override
    public void submitShadowPieces(MatrixStack matrices, float shadowRadius, List<EntityRenderState.ShadowPiece> shadowPieces) {
        this.hasCommands = true;
        MatrixStack.Entry entry = matrices.peek();
        this.shadowPiecesCommands
            .add(new OrderedRenderCommandQueueImpl.ShadowPiecesCommand(new Matrix4f(entry.getPositionMatrix()), shadowRadius, shadowPieces));
    }

    @Override
    public void submitLabel(MatrixStack matrices, @Nullable Vec3d nameLabelPos, Text label, boolean notSneaking, int light, double squaredDistanceToCamera) {
        this.hasCommands = true;
        if (nameLabelPos != null) {
            int i = "deadmau5".equals(label.getString()) ? -10 : 0;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            matrices.push();
            matrices.translate(nameLabelPos.x, nameLabelPos.y + 0.5, nameLabelPos.z);
            matrices.multiply(minecraftClient.getEntityRenderDispatcher().getRotation());
            matrices.scale(0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = new Matrix4f(matrices.peek().getPositionMatrix());
            float f = -minecraftClient.textRenderer.getWidth(label) / 2.0F;
            int j = (int)(minecraftClient.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
            if (notSneaking) {
                this.labelCommands
                    .add(
                        new OrderedRenderCommandQueueImpl.LabelCommand(
                            matrix4f, f, i, label, LightmapTextureManager.applyEmission(light, 2), -1, 0, squaredDistanceToCamera
                        )
                    );
                this.seeThroughLabelCommands
                    .add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, squaredDistanceToCamera));
            } else {
                this.labelCommands.add(new OrderedRenderCommandQueueImpl.LabelCommand(matrix4f, f, i, label, light, -2130706433, j, squaredDistanceToCamera));
            }

            matrices.pop();
        }
    }

    @Override
    public void submitText(
        MatrixStack matrices,
        float x,
        float y,
        OrderedText text,
        boolean dropShadow,
        TextRenderer.TextLayerType layerType,
        int light,
        int color,
        int backgroundColor,
        int outlineColor
    ) {
        this.hasCommands = true;
        this.textCommands
            .add(
                new OrderedRenderCommandQueueImpl.TextCommand(
                    new Matrix4f(matrices.peek().getPositionMatrix()), x, y, text, dropShadow, layerType, light, color, backgroundColor, outlineColor
                )
            );
    }

    @Override
    public void submitFire(MatrixStack matrices, EntityRenderState renderState, Quaternionf rotation) {
        this.hasCommands = true;
        this.fireCommands.add(new OrderedRenderCommandQueueImpl.FireCommand(matrices.peek().copy(), renderState, rotation));
    }

    @Override
    public void submitLeash(MatrixStack matrices, EntityRenderState.LeashData leashData) {
        this.hasCommands = true;
        this.leashCommands.add(new OrderedRenderCommandQueueImpl.LeashCommand(new Matrix4f(matrices.peek().getPositionMatrix()), leashData));
    }

    @Override
    public <S> void submitModel(
        Model<? super S> model,
        S state,
        MatrixStack matrices,
        RenderLayer renderLayer,
        int light,
        int overlay,
        int tintedColor,
        @Nullable Sprite sprite,
        int outlineColor,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        this.hasCommands = true;
        OrderedRenderCommandQueueImpl.ModelCommand<S> modelCommand = new OrderedRenderCommandQueueImpl.ModelCommand<>(
            matrices.peek().copy(), model, state, light, overlay, tintedColor, sprite, outlineColor, crumblingOverlay
        );
        if (renderLayer.getRenderPipeline().getBlendFunction().isEmpty()) {
            this.modelCommands.computeIfAbsent(renderLayer, layerx -> new ArrayList<>()).add(modelCommand);
        } else {
            Vector3f vector3f = matrices.peek().getPositionMatrix().transformPosition(new Vector3f());
            this.blendedModelCommands.add(new OrderedRenderCommandQueueImpl.BlendedModelCommand<>(modelCommand, renderLayer, vector3f));
        }
    }

    @Override
    public void submitModelPart(
        ModelPart part,
        MatrixStack matrices,
        RenderLayer renderLayer,
        int light,
        int overlay,
        @Nullable Sprite sprite,
        boolean sheeted,
        boolean hasGlint,
        int tintedColor,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        this.hasCommands = true;
        this.modelPartCommands
            .computeIfAbsent(renderLayer, layerx -> new ArrayList<>())
            .add(
                new OrderedRenderCommandQueueImpl.ModelPartCommand(
                    matrices.peek().copy(), part, light, overlay, sprite, sheeted, hasGlint, tintedColor, crumblingOverlayCommand
                )
            );
    }

    @Override
    public void submitBlock(MatrixStack matrices, BlockState state, int light, int overlay, int outlineColor) {
        this.hasCommands = true;
        this.blockCommands.add(new OrderedRenderCommandQueueImpl.BlockCommand(matrices.peek().copy(), state, light, overlay, outlineColor));
        MinecraftClient.getInstance()
            .getBakedModelManager()
            .getBlockEntityModelsSupplier()
            .get()
            .render(state.getBlock(), ItemDisplayContext.NONE, matrices, this.orderedQueueImpl, light, overlay);
    }

    @Override
    public void submitMovingBlock(MatrixStack matrices, MovingBlockRenderState state) {
        this.hasCommands = true;
        this.movingBlockCommands.add(new OrderedRenderCommandQueueImpl.MovingBlockCommand(new Matrix4f(matrices.peek().getPositionMatrix()), state));
    }

    @Override
    public void submitBlockStateModel(
        MatrixStack matrices, RenderLayer renderLayer, BlockStateModel model, float r, float g, float b, int light, int overlay, int outlineColor
    ) {
        this.hasCommands = true;
        this.blockStateModelCommands
            .add(new OrderedRenderCommandQueueImpl.BlockStateModelCommand(matrices.peek().copy(), renderLayer, model, r, g, b, light, overlay, outlineColor));
    }

    @Override
    public void submitItem(
        MatrixStack matrices,
        ItemDisplayContext displayContext,
        int light,
        int overlay,
        int outlineColors,
        int[] tintLayers,
        List<BakedQuad> quads,
        RenderLayer renderLayer,
        ItemRenderState.Glint glintType
    ) {
        this.hasCommands = true;
        this.itemCommands
            .add(
                new OrderedRenderCommandQueueImpl.ItemCommand(
                    matrices.peek().copy(), displayContext, light, overlay, outlineColors, tintLayers, quads, renderLayer, glintType
                )
            );
    }

    @Override
    public void submitCustom(MatrixStack matrices, RenderLayer renderLayer, OrderedRenderCommandQueue.Custom customRenderer) {
        this.hasCommands = true;
        List<OrderedRenderCommandQueueImpl.CustomCommand> list = this.customCommands.computeIfAbsent(renderLayer, layerx -> new ArrayList<>());
        list.add(new OrderedRenderCommandQueueImpl.CustomCommand(matrices.peek().copy(), customRenderer));
    }

    @Override
    public void submitCustom(OrderedRenderCommandQueue.LayeredCustom customRenderer) {
        this.hasCommands = true;
        this.layeredCustomCommands.add(customRenderer);
    }

    public List<OrderedRenderCommandQueueImpl.ShadowPiecesCommand> getShadowPiecesCommands() {
        return this.shadowPiecesCommands;
    }

    public List<OrderedRenderCommandQueueImpl.FireCommand> getFireCommands() {
        return this.fireCommands;
    }

    public List<OrderedRenderCommandQueueImpl.LabelCommand> getSeeThroughLabelCommands() {
        return this.seeThroughLabelCommands;
    }

    public List<OrderedRenderCommandQueueImpl.LabelCommand> getLabelCommands() {
        return this.labelCommands;
    }

    public List<OrderedRenderCommandQueueImpl.TextCommand> getTextCommands() {
        return this.textCommands;
    }

    public List<OrderedRenderCommandQueueImpl.DebugHitboxCommand> getDebugHitboxCommands() {
        return this.debugHitboxCommands;
    }

    public List<OrderedRenderCommandQueueImpl.LeashCommand> getLeashCommands() {
        return this.leashCommands;
    }

    public List<OrderedRenderCommandQueueImpl.BlockCommand> getBlockCommands() {
        return this.blockCommands;
    }

    public List<OrderedRenderCommandQueueImpl.MovingBlockCommand> getMovingBlockCommands() {
        return this.movingBlockCommands;
    }

    public List<OrderedRenderCommandQueueImpl.BlockStateModelCommand> getBlockStateModelCommands() {
        return this.blockStateModelCommands;
    }

    public Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> getModelPartCommands() {
        return this.modelPartCommands;
    }

    public List<OrderedRenderCommandQueueImpl.ItemCommand> getItemCommands() {
        return this.itemCommands;
    }

    public List<OrderedRenderCommandQueue.LayeredCustom> getLayeredCustomCommands() {
        return this.layeredCustomCommands;
    }

    public Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> getModelCommands() {
        return this.modelCommands;
    }

    public List<OrderedRenderCommandQueueImpl.BlendedModelCommand<?>> getBlendedModelCommands() {
        return this.blendedModelCommands;
    }

    public Map<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> getCustomCommands() {
        return this.customCommands;
    }

    public boolean hasCommands() {
        return this.hasCommands;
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
        this.movingBlockCommands.clear();
        this.blockStateModelCommands.clear();
        this.itemCommands.clear();
        this.blendedModelCommands.clear();
        this.layeredCustomCommands.clear();

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> entry : this.modelCommands.entrySet()) {
            List<OrderedRenderCommandQueueImpl.ModelCommand<?>> list = entry.getValue();
            if (!list.isEmpty()) {
                this.modelRenderLayers.add(entry.getKey());
                list.clear();
            }
        }

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> entry2 : this.customCommands.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                this.customRenderLayers.add(entry2.getKey());
                entry2.getValue().clear();
            }
        }

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> entry3 : this.modelPartCommands.entrySet()) {
            if (!entry3.getValue().isEmpty()) {
                this.modelPartRenderLayers.add(entry3.getKey());
                entry3.getValue().clear();
            }
        }
    }

    public void onNextFrame() {
        this.modelCommands.keySet().removeIf(layer -> !this.modelRenderLayers.contains(layer));
        this.modelRenderLayers.clear();
        this.modelPartCommands.keySet().removeIf(layer -> !this.modelPartRenderLayers.contains(layer));
        this.modelPartRenderLayers.clear();
        this.customCommands.keySet().removeIf(layer -> !this.customRenderLayers.contains(layer));
        this.customRenderLayers.clear();
        this.hasCommands = false;
    }
}

