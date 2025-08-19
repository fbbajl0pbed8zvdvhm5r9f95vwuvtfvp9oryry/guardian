package net.minecraft.client.render.entity.command;

import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.class_11791;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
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
public class BatchingEntityRenderCommandQueue implements EntityRenderCommandQueue {
    private final Int2ObjectAVLTreeMap<class_11788> field_62244 = new Int2ObjectAVLTreeMap<>();

    public class_11788 method_73529(int i) {
        return this.field_62244.computeIfAbsent(i, ix -> new class_11788(this));
    }

    @Override
    public void method_73487(MatrixStack matrixStack, EntityRenderState entityRenderState, EntityHitboxAndView entityHitboxAndView) {
        this.method_73529(0).method_73487(matrixStack, entityRenderState, entityHitboxAndView);
    }

    @Override
    public void method_73479(MatrixStack matrixStack, float f, List<EntityRenderState.ShadowPiece> list) {
        this.method_73529(0).method_73479(matrixStack, f, list);
    }

    @Override
    public void method_73482(MatrixStack matrixStack, @Nullable Vec3d vec3d, Text text, boolean bl, int i, double d) {
        this.method_73529(0).method_73482(matrixStack, vec3d, text, bl, i, d);
    }

    @Override
    public void method_73478(
        MatrixStack matrixStack, float f, float g, OrderedText orderedText, boolean bl, TextRenderer.TextLayerType textLayerType, int i, int j, int k, int l
    ) {
        this.method_73529(0).method_73478(matrixStack, f, g, orderedText, bl, textLayerType, i, j, k, l);
    }

    @Override
    public void method_73488(MatrixStack matrixStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
        this.method_73529(0).method_73488(matrixStack, entityRenderState, quaternionf);
    }

    @Override
    public void method_73486(MatrixStack matrixStack, EntityRenderState.LeashData leashData) {
        this.method_73529(0).method_73486(matrixStack, leashData);
    }

    @Override
    public <S> void method_73490(
        Model<? super S> model,
        S object,
        MatrixStack matrixStack,
        RenderLayer renderLayer,
        int i,
        int j,
        int k,
        @Nullable Sprite sprite,
        int l,
        @Nullable ModelCommandRenderer.class_11792 record
    ) {
        this.method_73529(0).method_73490(model, object, matrixStack, renderLayer, i, j, k, sprite, l, record);
    }

    @Override
    public void method_73494(
        ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite, boolean bl, boolean bl2, int k
    ) {
        this.method_73529(0).method_73494(modelPart, matrixStack, renderLayer, i, j, sprite, bl, bl2, k);
    }

    @Override
    public void method_73481(MatrixStack matrixStack, BlockState blockState, int i, int j) {
        this.method_73529(0).method_73481(matrixStack, blockState, i, j);
    }

    @Override
    public void method_73485(MatrixStack matrixStack, class_11791 blockRenderView) {
        this.method_73529(0).method_73485(matrixStack, blockRenderView);
    }

    @Override
    public void method_73484(MatrixStack matrixStack, RenderLayer renderLayer, BlockStateModel blockStateModel, float f, float g, float h, int i, int j) {
        this.method_73529(0).method_73484(matrixStack, renderLayer, blockStateModel, f, g, h, i, j);
    }

    @Override
    public void method_73480(
        MatrixStack matrixStack,
        ItemDisplayContext itemDisplayContext,
        int i,
        int j,
        int[] is,
        List<BakedQuad> list,
        RenderLayer renderLayer,
        ItemRenderState.Glint glint
    ) {
        this.method_73529(0).method_73480(matrixStack, itemDisplayContext, i, j, is, list, renderLayer, glint);
    }

    @Override
    public void method_73483(MatrixStack matrixStack, RenderLayer renderLayer, EntityRenderCommandQueue.Custom custom) {
        this.method_73529(0).method_73483(matrixStack, renderLayer, custom);
    }

    public void clear() {
        this.field_62244.values().forEach(class_11788::method_73527);
    }

    public void onNextFrame() {
        this.field_62244.values().removeIf(lvt0 -> !lvt0.method_73526());
        this.field_62244.values().forEach(class_11788::method_73528);
    }

    public Int2ObjectAVLTreeMap<class_11788> method_73532() {
        return this.field_62244;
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
    public record FireCommand(MatrixStack.Entry pose, EntityRenderState renderState, Quaternionf rotation) {
    }

    @Environment(EnvType.CLIENT)
    public record ItemCommand(
        MatrixStack.Entry pose,
        ItemDisplayContext displayContext,
        int lightCoords,
        int overlayCoords,
        int[] tintLayers,
        List<BakedQuad> quads,
        RenderLayer renderType,
        ItemRenderState.Glint foilType
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record LabelCommand(Matrix4f pose, float x, float y, Text text, int lightCoords, int color, int backgroundColor, double distanceToCameraSq) {
    }

    @Environment(EnvType.CLIENT)
    public record LeashCommand(Matrix4f pose, EntityRenderState.LeashData leashState) {
    }

    @Environment(EnvType.CLIENT)
    public record ModelCommand<S>(
        MatrixStack.Entry pose,
        Model<? super S> model,
        S state,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        @Nullable Sprite sprite,
        int outlineColor,
        @Nullable ModelCommandRenderer.class_11792 crumblingOverlay
    ) {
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
        int backgroundColor,
        int outlineColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record class_11744<S>(BatchingEntityRenderCommandQueue.ModelCommand<S> modelSubmit, RenderLayer renderType, Vector3f position) {
    }

    @Environment(EnvType.CLIENT)
    public record class_11789(
        MatrixStack.Entry pose,
        ModelPart modelPart,
        int lightCoords,
        int overlayCoords,
        @Nullable Sprite sprite,
        boolean sheeted,
        boolean hasFoil,
        int tintedColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record class_11790(Matrix4f pose, class_11791 movingBlockRenderState) {
    }
}

