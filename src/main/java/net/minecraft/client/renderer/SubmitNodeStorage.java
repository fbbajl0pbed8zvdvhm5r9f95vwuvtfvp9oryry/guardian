package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.Minecraft;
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
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class SubmitNodeStorage implements SubmitNodeCollector {
    private final List<SubmitNodeStorage.ShadowSubmit> shadowSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.FlameSubmit> flameSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsSeethrough = new ArrayList<>();
    private final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsNormal = new ArrayList<>();
    private final List<SubmitNodeStorage.TextSubmit> textSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.HitboxSubmit> hitboxSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.LeashSubmit> leashSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.BlockSubmit> blockSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.FallingBlockSubmit> fallingBlockSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.BlockModelSubmit> blockModelSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.ItemSubmit> itemSubmits = new ArrayList<>();
    private final Int2ObjectAVLTreeMap<Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>>> opaqueModelSubmits = new Int2ObjectAVLTreeMap<>();
    private final List<SubmitNodeStorage.TranslucentModelSubmit<?>> translucentModelSubmits = new ArrayList<>();
    private final Set<SubmitNodeStorage.ModelSubmitBucket> usedModelSubmitBuckets = new ObjectOpenHashSet<>();
    private final Map<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> customGeometrySubmits = new HashMap<>();
    private final Set<RenderType> customGeometrySubmitsUsage = new ObjectOpenHashSet<>();

    @Override
    public void submitHitbox(PoseStack poseStack, EntityRenderState entityRenderState, HitboxesRenderState hitboxesRenderState) {
        this.hitboxSubmits.add(new SubmitNodeStorage.HitboxSubmit(new Matrix4f(poseStack.last().pose()), entityRenderState, hitboxesRenderState));
    }

    @Override
    public void submitShadow(PoseStack poseStack, float f, List<EntityRenderState.ShadowPiece> list) {
        PoseStack.Pose pose = poseStack.last();
        this.shadowSubmits.add(new SubmitNodeStorage.ShadowSubmit(new Matrix4f(pose.pose()), f, list));
    }

    @Override
    public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec3, Component component, boolean bl, int i, double d) {
        if (vec3 != null) {
            int j = "deadmau5".equals(component.getString()) ? -10 : 0;
            Minecraft minecraft = Minecraft.getInstance();
            poseStack.pushPose();
            poseStack.translate(vec3.x, vec3.y + 0.5, vec3.z);
            poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
            poseStack.scale(0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = new Matrix4f(poseStack.last().pose());
            float f = -minecraft.font.width(component) / 2.0F;
            int k = (int)(minecraft.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
            if (bl) {
                this.nameTagSubmitsNormal
                    .add(new SubmitNodeStorage.NameTagSubmit(matrix4f, f, j, component, LightTexture.lightCoordsWithEmission(i, 2), -1, 0, d));
                this.nameTagSubmitsSeethrough.add(new SubmitNodeStorage.NameTagSubmit(matrix4f, f, j, component, i, -2130706433, k, d));
            } else {
                this.nameTagSubmitsNormal.add(new SubmitNodeStorage.NameTagSubmit(matrix4f, f, j, component, i, -2130706433, k, d));
            }

            poseStack.popPose();
        }
    }

    @Override
    public void submitText(
        PoseStack poseStack, float f, float g, FormattedCharSequence formattedCharSequence, boolean bl, Font.DisplayMode displayMode, int i, int j, int k
    ) {
        this.textSubmits.add(new SubmitNodeStorage.TextSubmit(new Matrix4f(poseStack.last().pose()), f, g, formattedCharSequence, bl, displayMode, i, j, k));
    }

    @Override
    public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
        this.flameSubmits.add(new SubmitNodeStorage.FlameSubmit(poseStack.last().copy(), entityRenderState, quaternionf));
    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
        this.leashSubmits.add(new SubmitNodeStorage.LeashSubmit(new Matrix4f(poseStack.last().pose()), leashState));
    }

    @Override
    public <S> void submitModel(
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
    ) {
        SubmitNodeStorage.ModelSubmit<S> modelSubmit = new SubmitNodeStorage.ModelSubmit<>(
            poseStack.last().copy(), model, object, i, j, k, textureAtlasSprite, l
        );
        if (renderType.pipeline().getBlendFunction().isEmpty()) {
            this.opaqueModelSubmits.computeIfAbsent(m, ix -> new HashMap<>()).computeIfAbsent(renderType, renderTypex -> new ArrayList<>()).add(modelSubmit);
        } else {
            Vector3f vector3f = poseStack.last().pose().transformPosition(new Vector3f());
            this.translucentModelSubmits.add(new SubmitNodeStorage.TranslucentModelSubmit<>(modelSubmit, renderType, m, vector3f));
        }
    }

    @Override
    public void submitBlock(PoseStack poseStack, BlockState blockState, int i, int j) {
        this.blockSubmits.add(new SubmitNodeStorage.BlockSubmit(poseStack.last().copy(), blockState, i, j));
    }

    @Override
    public void submitFallingBlock(PoseStack poseStack, FallingBlockRenderState fallingBlockRenderState) {
        this.fallingBlockSubmits.add(new SubmitNodeStorage.FallingBlockSubmit(new Matrix4f(poseStack.last().pose()), fallingBlockRenderState));
    }

    @Override
    public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float g, float h, int i, int j) {
        this.blockModelSubmits.add(new SubmitNodeStorage.BlockModelSubmit(poseStack.last().copy(), renderType, blockStateModel, f, g, h, i, j));
    }

    @Override
    public void submitItem(PoseStack poseStack, ItemStackRenderState itemStackRenderState, int i, int j) {
        this.itemSubmits.add(new SubmitNodeStorage.ItemSubmit(poseStack.last().copy(), itemStackRenderState, i, j));
    }

    @Override
    public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        List<SubmitNodeStorage.CustomGeometrySubmit> list = this.customGeometrySubmits.computeIfAbsent(renderType, renderTypex -> new ArrayList<>());
        list.add(new SubmitNodeStorage.CustomGeometrySubmit(poseStack.last().copy(), customGeometryRenderer));
    }

    public List<SubmitNodeStorage.ShadowSubmit> getShadowSubmits() {
        return this.shadowSubmits;
    }

    public List<SubmitNodeStorage.FlameSubmit> getFlameSubmits() {
        return this.flameSubmits;
    }

    public List<SubmitNodeStorage.NameTagSubmit> getNameTagSubmitsSeethrough() {
        return this.nameTagSubmitsSeethrough;
    }

    public List<SubmitNodeStorage.NameTagSubmit> getNameTagSubmitsNormal() {
        return this.nameTagSubmitsNormal;
    }

    public List<SubmitNodeStorage.TextSubmit> getTextSubmits() {
        return this.textSubmits;
    }

    public List<SubmitNodeStorage.HitboxSubmit> getHitboxSubmits() {
        return this.hitboxSubmits;
    }

    public List<SubmitNodeStorage.LeashSubmit> getLeashSubmits() {
        return this.leashSubmits;
    }

    public List<SubmitNodeStorage.BlockSubmit> getBlockSubmits() {
        return this.blockSubmits;
    }

    public List<SubmitNodeStorage.FallingBlockSubmit> getFallingBlockSubmits() {
        return this.fallingBlockSubmits;
    }

    public List<SubmitNodeStorage.BlockModelSubmit> getBlockModelSubmits() {
        return this.blockModelSubmits;
    }

    public List<SubmitNodeStorage.ItemSubmit> getItemSubmits() {
        return this.itemSubmits;
    }

    public Int2ObjectAVLTreeMap<Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>>> getOpaqueModelSubmits() {
        return this.opaqueModelSubmits;
    }

    public List<SubmitNodeStorage.TranslucentModelSubmit<?>> getTranslucentModelSubmits() {
        return this.translucentModelSubmits;
    }

    public Map<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> getCustomGeometrySubmits() {
        return this.customGeometrySubmits;
    }

    public void clear() {
        this.shadowSubmits.clear();
        this.flameSubmits.clear();
        this.nameTagSubmitsNormal.clear();
        this.nameTagSubmitsSeethrough.clear();
        this.textSubmits.clear();
        this.hitboxSubmits.clear();
        this.leashSubmits.clear();
        this.blockSubmits.clear();
        this.fallingBlockSubmits.clear();
        this.blockModelSubmits.clear();
        this.itemSubmits.clear();
        this.translucentModelSubmits.clear();

        for (it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>>> entry : this.opaqueModelSubmits
            .int2ObjectEntrySet()) {
            int i = entry.getIntKey();

            for (Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> entry2 : entry.getValue().entrySet()) {
                List<SubmitNodeStorage.ModelSubmit<?>> list = entry2.getValue();
                if (!list.isEmpty()) {
                    this.usedModelSubmitBuckets.add(new SubmitNodeStorage.ModelSubmitBucket(entry2.getKey(), i));
                    list.clear();
                }
            }
        }

        for (Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> entry3 : this.customGeometrySubmits.entrySet()) {
            if (!entry3.getValue().isEmpty()) {
                this.customGeometrySubmitsUsage.add(entry3.getKey());
                entry3.getValue().clear();
            }
        }
    }

    public void endFrame() {
        this.opaqueModelSubmits.int2ObjectEntrySet().removeIf(entry -> {
            int i = entry.getIntKey();
            Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> map = entry.getValue();
            map.keySet().removeIf(renderType -> !this.usedModelSubmitBuckets.contains(new SubmitNodeStorage.ModelSubmitBucket(renderType, i)));
            return map.isEmpty();
        });
        this.usedModelSubmitBuckets.clear();
        this.customGeometrySubmits.keySet().removeIf(renderType -> !this.customGeometrySubmitsUsage.contains(renderType));
        this.customGeometrySubmitsUsage.clear();
    }

    @Environment(EnvType.CLIENT)
    public record BlockModelSubmit(
        PoseStack.Pose pose, RenderType renderType, BlockStateModel model, float r, float g, float b, int lightCoords, int overlayCoords
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record BlockSubmit(PoseStack.Pose pose, BlockState state, int lightCoords, int overlayCoords) {
    }

    @Environment(EnvType.CLIENT)
    public record CustomGeometrySubmit(PoseStack.Pose pose, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
    }

    @Environment(EnvType.CLIENT)
    public record FallingBlockSubmit(Matrix4f pose, FallingBlockRenderState fallingBlockRenderState) {
    }

    @Environment(EnvType.CLIENT)
    public record FlameSubmit(PoseStack.Pose pose, EntityRenderState entityRenderState, Quaternionf rotation) {
    }

    @Environment(EnvType.CLIENT)
    public record HitboxSubmit(Matrix4f pose, EntityRenderState entityRenderState, HitboxesRenderState hitboxesRenderState) {
    }

    @Environment(EnvType.CLIENT)
    public record ItemSubmit(PoseStack.Pose pose, ItemStackRenderState state, int lightCoords, int overlayCoords) {
    }

    @Environment(EnvType.CLIENT)
    public record LeashSubmit(Matrix4f pose, EntityRenderState.LeashState leashState) {
    }

    @Environment(EnvType.CLIENT)
    public record ModelSubmit<S>(
        PoseStack.Pose pose,
        Model<? super S> model,
        S state,
        int lightCoords,
        int overlayCoords,
        int tintedColor,
        @Nullable TextureAtlasSprite sprite,
        int outlineColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    record ModelSubmitBucket(RenderType renderType, int order) {
    }

    @Environment(EnvType.CLIENT)
    public record NameTagSubmit(Matrix4f pose, float x, float y, Component text, int lightCoords, int color, int backgroundColor, double distanceToCameraSq) {
    }

    @Environment(EnvType.CLIENT)
    public record ShadowSubmit(Matrix4f pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
    }

    @Environment(EnvType.CLIENT)
    public record TextSubmit(
        Matrix4f pose,
        float x,
        float y,
        FormattedCharSequence string,
        boolean dropShadow,
        Font.DisplayMode displayMode,
        int lightCoords,
        int color,
        int backgroundColor
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record TranslucentModelSubmit<S>(SubmitNodeStorage.ModelSubmit<S> modelSubmit, RenderType renderType, int order, Vector3f position) {
    }
}

