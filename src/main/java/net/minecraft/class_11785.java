package net.minecraft;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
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
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public interface class_11785 {
    void method_73487(MatrixStack matrixStack, EntityRenderState entityRenderState, EntityHitboxAndView entityHitboxAndView);

    void method_73479(MatrixStack matrixStack, float f, List<EntityRenderState.ShadowPiece> list);

    void method_73482(MatrixStack matrixStack, @Nullable Vec3d vec3d, Text text, boolean bl, int i, double d);

    void method_73478(
        MatrixStack matrixStack, float f, float g, OrderedText orderedText, boolean bl, TextRenderer.TextLayerType textLayerType, int i, int j, int k, int l
    );

    void method_73488(MatrixStack matrixStack, EntityRenderState entityRenderState, Quaternionf quaternionf);

    void method_73486(MatrixStack matrixStack, EntityRenderState.LeashData leashData);

    <S> void method_73490(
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
    );

    default <S> void method_73489(
        Model<? super S> model,
        S object,
        MatrixStack matrixStack,
        RenderLayer renderLayer,
        int i,
        int j,
        int k,
        @Nullable ModelCommandRenderer.class_11792 record
    ) {
        this.method_73490(model, object, matrixStack, renderLayer, i, j, -1, null, k, record);
    }

    default void method_73491(ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite) {
        this.method_73494(modelPart, matrixStack, renderLayer, i, j, sprite, false, false, -1);
    }

    default void method_73492(ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite, int k) {
        this.method_73494(modelPart, matrixStack, renderLayer, i, j, sprite, false, false, k);
    }

    default void method_73493(
        ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite, boolean bl, boolean bl2
    ) {
        this.method_73494(modelPart, matrixStack, renderLayer, i, j, sprite, bl, bl2, -1);
    }

    void method_73494(
        ModelPart modelPart, MatrixStack matrixStack, RenderLayer renderLayer, int i, int j, @Nullable Sprite sprite, boolean bl, boolean bl2, int k
    );

    void method_73481(MatrixStack matrixStack, BlockState blockState, int i, int j);

    void method_73485(MatrixStack matrixStack, class_11791 blockRenderView);

    void method_73484(MatrixStack matrixStack, RenderLayer renderLayer, BlockStateModel blockStateModel, float f, float g, float h, int i, int j);

    void method_73480(
        MatrixStack matrixStack,
        ItemDisplayContext itemDisplayContext,
        int i,
        int j,
        int[] is,
        List<BakedQuad> list,
        RenderLayer renderLayer,
        ItemRenderState.Glint glint
    );

    void method_73483(MatrixStack matrixStack, RenderLayer renderLayer, EntityRenderCommandQueue.Custom custom);
}

