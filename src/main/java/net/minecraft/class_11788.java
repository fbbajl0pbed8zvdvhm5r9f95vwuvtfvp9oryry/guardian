package net.minecraft;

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
import net.minecraft.client.render.entity.command.BatchingEntityRenderCommandQueue;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.command.ModelCommandRenderer;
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
public class class_11788 implements class_11785 {
    private final List<BatchingEntityRenderCommandQueue.ShadowPiecesCommand> field_62224 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.FireCommand> field_62225 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LabelCommand> field_62226 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LabelCommand> field_62227 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.TextCommand> field_62228 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.DebugHitboxCommand> field_62229 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.LeashCommand> field_62230 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.BlockCommand> field_62231 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.class_11790> field_62232 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.BlockStateModelCommand> field_62233 = new ArrayList<>();
    private final List<BatchingEntityRenderCommandQueue.ItemCommand> field_62234 = new ArrayList<>();
    private final Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> field_62235 = new HashMap<>();
    private final List<BatchingEntityRenderCommandQueue.class_11744<?>> field_62236 = new ArrayList<>();
    private final Set<RenderLayer> field_62237 = new ObjectOpenHashSet<>();
    private final Map<RenderLayer, List<BatchingEntityRenderCommandQueue.class_11789>> field_62238 = new HashMap<>();
    private final Set<RenderLayer> field_62239 = new ObjectOpenHashSet<>();
    private final Map<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> field_62240 = new HashMap<>();
    private final Set<RenderLayer> field_62241 = new ObjectOpenHashSet<>();
    private final BatchingEntityRenderCommandQueue field_62242;
    private boolean field_62243 = false;

    public class_11788(BatchingEntityRenderCommandQueue batchingEntityRenderCommandQueue) {
        this.field_62242 = batchingEntityRenderCommandQueue;
    }

    @Override
    public void method_73487(MatrixStack matrixStack, EntityRenderState entityRenderState, EntityHitboxAndView entityHitboxAndView) {
        this.field_62243 = true;
        this.field_62229
            .add(
                new BatchingEntityRenderCommandQueue.DebugHitboxCommand(
                    new Matrix4f(matrixStack.peek().getPositionMatrix()), entityRenderState, entityHitboxAndView
                )
            );
    }

    @Override
    public void method_73479(MatrixStack matrixStack, float f, List<EntityRenderState.ShadowPiece> list) {
        this.field_62243 = true;
        MatrixStack.Entry entry = matrixStack.peek();
        this.field_62224.add(new BatchingEntityRenderCommandQueue.ShadowPiecesCommand(new Matrix4f(entry.getPositionMatrix()), f, list));
    }

    @Override
    public void method_73482(MatrixStack matrixStack, @Nullable Vec3d vec3d, Text text, boolean bl, int i, double d) {
        this.field_62243 = true;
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
                this.field_62227
                    .add(new BatchingEntityRenderCommandQueue.LabelCommand(matrix4f, f, j, text, LightmapTextureManager.applyEmission(i, 2), -1, 0, d));
                this.field_62226.add(new BatchingEntityRenderCommandQueue.LabelCommand(matrix4f, f, j, text, i, -2130706433, k, d));
            } else {
                this.field_62227.add(new BatchingEntityRenderCommandQueue.LabelCommand(matrix4f, f, j, text, i, -2130706433, k, d));
            }

            matrixStack.pop();
        }
    }

    @Override
    public void method_73478(
        MatrixStack matrixStack, float f, float g, OrderedText orderedText, boolean bl, TextRenderer.TextLayerType textLayerType, int i, int j, int k, int l
    ) {
        this.field_62243 = true;
        this.field_62228
            .add(
                new BatchingEntityRenderCommandQueue.TextCommand(
                    new Matrix4f(matrixStack.peek().getPositionMatrix()), f, g, orderedText, bl, textLayerType, i, j, k, l
                )
            );
    }

    @Override
    public void method_73488(MatrixStack matrixStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
        this.field_62243 = true;
        this.field_62225.add(new BatchingEntityRenderCommandQueue.FireCommand(matrixStack.peek().copy(), entityRenderState, quaternionf));
    }

    @Override
    public void method_73486(MatrixStack matrixStack, EntityRenderState.LeashData leashData) {
        this.field_62243 = true;
        this.field_62230.add(new BatchingEntityRenderCommandQueue.LeashCommand(new Matrix4f(matrixStack.peek().getPositionMatrix()), leashData));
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
        this.field_62243 = true;
        BatchingEntityRenderCommandQueue.ModelCommand<S> modelCommand = new BatchingEntityRenderCommandQueue.ModelCommand<>(
            matrixStack.peek().copy(), model, object, i, j, k, sprite, l, record
        );
        if (renderLayer.method_73243().getBlendFunction().isEmpty()) {
            this.field_62235.computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>()).add(modelCommand);
        } else {
            Vector3f vector3f = matrixStack.peek().getPositionMatrix().transformPosition(new Vector3f());
            this.field_62236.add(new BatchingEntityRenderCommandQueue.class_11744<>(modelCommand, renderLayer, vector3f));
        }
    }

    @Override
    public void method_73494(
        ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite, boolean bl, boolean bl2, int k
    ) {
        this.field_62243 = true;
        this.field_62238
            .computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>())
            .add(new BatchingEntityRenderCommandQueue.class_11789(matrixStack.peek().copy(), modelPart, i, j, sprite, bl, bl2, k));
    }

    @Override
    public void method_73481(MatrixStack matrixStack, BlockState blockState, int i, int j) {
        this.field_62243 = true;
        this.field_62231.add(new BatchingEntityRenderCommandQueue.BlockCommand(matrixStack.peek().copy(), blockState, i, j));
        MinecraftClient.getInstance()
            .getBakedModelManager()
            .getBlockEntityModelsSupplier()
            .get()
            .render(blockState.getBlock(), ItemDisplayContext.NONE, matrixStack, this.field_62242, i, j);
    }

    @Override
    public void method_73485(MatrixStack matrixStack, class_11791 blockRenderView) {
        this.field_62243 = true;
        this.field_62232.add(new BatchingEntityRenderCommandQueue.class_11790(new Matrix4f(matrixStack.peek().getPositionMatrix()), blockRenderView));
    }

    @Override
    public void method_73484(MatrixStack matrixStack, RenderLayer renderLayer, BlockStateModel blockStateModel, float f, float g, float h, int i, int j) {
        this.field_62243 = true;
        this.field_62233
            .add(new BatchingEntityRenderCommandQueue.BlockStateModelCommand(matrixStack.peek().copy(), renderLayer, blockStateModel, f, g, h, i, j));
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
        this.field_62243 = true;
        this.field_62234
            .add(new BatchingEntityRenderCommandQueue.ItemCommand(matrixStack.peek().copy(), itemDisplayContext, i, j, is, list, renderLayer, glint));
    }

    @Override
    public void method_73483(MatrixStack matrixStack, RenderLayer renderLayer, EntityRenderCommandQueue.Custom custom) {
        this.field_62243 = true;
        List<BatchingEntityRenderCommandQueue.CustomCommand> list = this.field_62240.computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>());
        list.add(new BatchingEntityRenderCommandQueue.CustomCommand(matrixStack.peek().copy(), custom));
    }

    public List<BatchingEntityRenderCommandQueue.ShadowPiecesCommand> method_73505() {
        return this.field_62224;
    }

    public List<BatchingEntityRenderCommandQueue.FireCommand> method_73507() {
        return this.field_62225;
    }

    public List<BatchingEntityRenderCommandQueue.LabelCommand> method_73509() {
        return this.field_62226;
    }

    public List<BatchingEntityRenderCommandQueue.LabelCommand> method_73511() {
        return this.field_62227;
    }

    public List<BatchingEntityRenderCommandQueue.TextCommand> method_73513() {
        return this.field_62228;
    }

    public List<BatchingEntityRenderCommandQueue.DebugHitboxCommand> method_73515() {
        return this.field_62229;
    }

    public List<BatchingEntityRenderCommandQueue.LeashCommand> method_73517() {
        return this.field_62230;
    }

    public List<BatchingEntityRenderCommandQueue.BlockCommand> method_73518() {
        return this.field_62231;
    }

    public List<BatchingEntityRenderCommandQueue.class_11790> method_73519() {
        return this.field_62232;
    }

    public List<BatchingEntityRenderCommandQueue.BlockStateModelCommand> method_73520() {
        return this.field_62233;
    }

    public Map<RenderLayer, List<BatchingEntityRenderCommandQueue.class_11789>> method_73521() {
        return this.field_62238;
    }

    public List<BatchingEntityRenderCommandQueue.ItemCommand> method_73522() {
        return this.field_62234;
    }

    public Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> method_73523() {
        return this.field_62235;
    }

    public List<BatchingEntityRenderCommandQueue.class_11744<?>> method_73524() {
        return this.field_62236;
    }

    public Map<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> method_73525() {
        return this.field_62240;
    }

    public boolean method_73526() {
        return this.field_62243;
    }

    public void method_73527() {
        this.field_62224.clear();
        this.field_62225.clear();
        this.field_62227.clear();
        this.field_62226.clear();
        this.field_62228.clear();
        this.field_62229.clear();
        this.field_62230.clear();
        this.field_62231.clear();
        this.field_62232.clear();
        this.field_62233.clear();
        this.field_62234.clear();
        this.field_62236.clear();

        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> entry : this.field_62235.entrySet()) {
            List<BatchingEntityRenderCommandQueue.ModelCommand<?>> list = entry.getValue();
            if (!list.isEmpty()) {
                this.field_62237.add(entry.getKey());
                list.clear();
            }
        }

        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> entry2 : this.field_62240.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                this.field_62241.add(entry2.getKey());
                entry2.getValue().clear();
            }
        }

        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.class_11789>> entry3 : this.field_62238.entrySet()) {
            if (!entry3.getValue().isEmpty()) {
                this.field_62239.add(entry3.getKey());
                entry3.getValue().clear();
            }
        }
    }

    public void method_73528() {
        this.field_62235.keySet().removeIf(renderLayer -> !this.field_62237.contains(renderLayer));
        this.field_62237.clear();
        this.field_62238.keySet().removeIf(renderLayer -> !this.field_62239.contains(renderLayer));
        this.field_62239.clear();
        this.field_62240.keySet().removeIf(renderLayer -> !this.field_62241.contains(renderLayer));
        this.field_62241.clear();
        this.field_62243 = false;
    }
}

