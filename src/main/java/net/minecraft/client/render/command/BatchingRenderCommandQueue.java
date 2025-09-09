package net.minecraft.client.render.command;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11682$class_12047;
import net.minecraft.class_11683$class_12048;
import net.minecraft.class_11689$class_12050;
import net.minecraft.class_11793$class_12049;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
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

@Environment(EnvType.CLIENT)
public class BatchingRenderCommandQueue implements RenderCommandQueue {
    private final List<OrderedRenderCommandQueueImpl.ShadowPiecesCommand> shadowPiecesCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.FireCommand> fireCommands = new ArrayList<>();
    private final class_11689$class_12050 field_62963 = new class_11689$class_12050();
    private final List<OrderedRenderCommandQueueImpl.TextCommand> textCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.DebugHitboxCommand> debugHitboxCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.LeashCommand> leashCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.BlockCommand> blockCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.MovingBlockCommand> movingBlockCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.BlockStateModelCommand> blockStateModelCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueueImpl.ItemCommand> itemCommands = new ArrayList<>();
    private final List<OrderedRenderCommandQueue.LayeredCustom> layeredCustomCommands = new ArrayList<>();
    private final class_11683$class_12048 field_62964 = new class_11683$class_12048();
    private final class_11793$class_12049 modelPartCommands = new class_11793$class_12049();
    private final class_11682$class_12047 customCommands = new class_11682$class_12047();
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
        this.field_62963.method_74829(matrices, nameLabelPos, label, notSneaking, light, squaredDistanceToCamera);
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
        this.field_62964.method_74820(renderLayer, modelCommand);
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
            .method_74825(
                renderLayer,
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
        this.customCommands.method_74813(matrices, renderLayer, customRenderer);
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

    public class_11689$class_12050 method_74770() {
        return this.field_62963;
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

    public class_11793$class_12049 getModelPartCommands() {
        return this.modelPartCommands;
    }

    public List<OrderedRenderCommandQueueImpl.ItemCommand> getItemCommands() {
        return this.itemCommands;
    }

    public List<OrderedRenderCommandQueue.LayeredCustom> getLayeredCustomCommands() {
        return this.layeredCustomCommands;
    }

    public class_11683$class_12048 method_74771() {
        return this.field_62964;
    }

    public class_11682$class_12047 getCustomCommands() {
        return this.customCommands;
    }

    public boolean hasCommands() {
        return this.hasCommands;
    }

    public void clear() {
        this.shadowPiecesCommands.clear();
        this.fireCommands.clear();
        this.field_62963.method_74828();
        this.textCommands.clear();
        this.debugHitboxCommands.clear();
        this.leashCommands.clear();
        this.blockCommands.clear();
        this.movingBlockCommands.clear();
        this.blockStateModelCommands.clear();
        this.itemCommands.clear();
        this.layeredCustomCommands.clear();
        this.field_62964.method_74818();
        this.customCommands.method_74812();
        this.modelPartCommands.method_74823();
    }

    public void onNextFrame() {
        this.field_62964.method_74821();
        this.modelPartCommands.method_74826();
        this.customCommands.method_74815();
        this.hasCommands = false;
    }
}

