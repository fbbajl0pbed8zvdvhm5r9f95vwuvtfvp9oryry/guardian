package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public interface SubmitNodeCollector {
    void submitHitbox(PoseStack poseStack, EntityRenderState entityRenderState, HitboxesRenderState hitboxesRenderState);

    void submitShadow(PoseStack poseStack, float f, List<EntityRenderState.ShadowPiece> list);

    void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec3, Component component, boolean bl, int i, double d);

    void submitText(
        PoseStack poseStack, float f, float g, FormattedCharSequence formattedCharSequence, boolean bl, Font.DisplayMode displayMode, int i, int j, int k
    );

    void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf);

    void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState);

    <S> void submitModel(
        Model<? super S> model,
        S object,
        PoseStack poseStack,
        RenderType renderType,
        int i,
        int j,
        int k,
        @Nullable TextureAtlasSprite textureAtlasSprite,
        int l,
        int m
    );

    default <S> void submitModel(Model<? super S> model, S object, PoseStack poseStack, RenderType renderType, int i, int j, int k) {
        this.submitModel(model, object, poseStack, renderType, i, j, -1, null, k, 0);
    }

    void submitBlock(PoseStack poseStack, BlockState blockState, int i, int j);

    void submitFallingBlock(PoseStack poseStack, FallingBlockRenderState fallingBlockRenderState);

    void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float g, float h, int i, int j);

    void submitItem(PoseStack poseStack, ItemStackRenderState itemStackRenderState, int i, int j);

    void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer);

    @Environment(EnvType.CLIENT)
    interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer vertexConsumer);
    }
}

