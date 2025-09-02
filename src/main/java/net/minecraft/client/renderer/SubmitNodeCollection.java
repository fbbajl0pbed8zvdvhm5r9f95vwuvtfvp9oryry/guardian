package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class SubmitNodeCollection implements OrderedSubmitNodeCollector {
    private final List<SubmitNodeStorage.ShadowSubmit> shadowSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.FlameSubmit> flameSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsSeethrough = new ArrayList<>();
    private final List<SubmitNodeStorage.NameTagSubmit> nameTagSubmitsNormal = new ArrayList<>();
    private final List<SubmitNodeStorage.TextSubmit> textSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.HitboxSubmit> hitboxSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.LeashSubmit> leashSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.BlockSubmit> blockSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.MovingBlockSubmit> movingBlockSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.BlockModelSubmit> blockModelSubmits = new ArrayList<>();
    private final List<SubmitNodeStorage.ItemSubmit> itemSubmits = new ArrayList<>();
    private final List<SubmitNodeCollector.ParticleGroupRenderer> particleGroupRenderers = new ArrayList<>();
    private final Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> opaqueModelSubmits = new HashMap<>();
    private final List<SubmitNodeStorage.TranslucentModelSubmit<?>> translucentModelSubmits = new ArrayList<>();
    private final Set<RenderType> usedModelSubmitBuckets = new ObjectOpenHashSet<>();
    private final Map<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> modelPartSubmits = new HashMap<>();
    private final Set<RenderType> modelPartSubmitsUsage = new ObjectOpenHashSet<>();
    private final Map<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> customGeometrySubmits = new HashMap<>();
    private final Set<RenderType> customGeometrySubmitsUsage = new ObjectOpenHashSet<>();
    private final SubmitNodeStorage submitNodeStorage;
    private boolean wasUsed = false;

    public SubmitNodeCollection(SubmitNodeStorage submitNodeStorage) {
        this.submitNodeStorage = submitNodeStorage;
    }

    @Override
    public void submitHitbox(PoseStack poseStack, EntityRenderState entityRenderState, HitboxesRenderState hitboxesRenderState) {
        this.wasUsed = true;
        this.hitboxSubmits.add(new SubmitNodeStorage.HitboxSubmit(new Matrix4f(poseStack.last().pose()), entityRenderState, hitboxesRenderState));
    }

    @Override
    public void submitShadow(PoseStack poseStack, float f, List<EntityRenderState.ShadowPiece> list) {
        this.wasUsed = true;
        PoseStack.Pose pose = poseStack.last();
        this.shadowSubmits.add(new SubmitNodeStorage.ShadowSubmit(new Matrix4f(pose.pose()), f, list));
    }

    @Override
    public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec3, Component component, boolean bl, int i, double d) {
        this.wasUsed = true;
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
        PoseStack poseStack,
        float f,
        float g,
        FormattedCharSequence formattedCharSequence,
        boolean bl,
        Font.DisplayMode displayMode,
        int i,
        int j,
        int k,
        int l
    ) {
        this.wasUsed = true;
        this.textSubmits.add(new SubmitNodeStorage.TextSubmit(new Matrix4f(poseStack.last().pose()), f, g, formattedCharSequence, bl, displayMode, i, j, k, l));
    }

    @Override
    public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
        this.wasUsed = true;
        this.flameSubmits.add(new SubmitNodeStorage.FlameSubmit(poseStack.last().copy(), entityRenderState, quaternionf));
    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
        this.wasUsed = true;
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
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 00: aload 0
        // 01: bipush 1
        // 02: putfield net/minecraft/client/renderer/SubmitNodeCollection.wasUsed Z
        // 05: new net/minecraft/client/renderer/SubmitNodeStorage$ModelSubmit
        // 08: dup
        // 09: aload 3
        // 0a: invokevirtual com/mojang/blaze3d/vertex/PoseStack.last ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose;
        // 0d: invokevirtual com/mojang/blaze3d/vertex/PoseStack$Pose.copy ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose;
        // 10: aload 1
        // 11: aload 2
        // 12: iload 5
        // 14: iload 6
        // 16: iload 7
        // 18: aload 8
        // 1a: iload 9
        // 1c: aload 10
        // 1e: invokespecial net/minecraft/client/renderer/SubmitNodeStorage$ModelSubmit.<init> (Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/model/Model;Ljava/lang/Object;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V
        // 21: astore 11
        // 23: aload 4
        // 25: invokevirtual net/minecraft/client/renderer/RenderType.pipeline ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 28: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getBlendFunction ()Ljava/util/Optional;
        // 2b: invokevirtual java/util/Optional.isEmpty ()Z
        // 2e: ifeq 4f
        // 31: aload 0
        // 32: getfield net/minecraft/client/renderer/SubmitNodeCollection.opaqueModelSubmits Ljava/util/Map;
        // 35: aload 4
        // 37: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/renderer/SubmitNodeCollection.lambda$submitModel$0 (Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;, (Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List; ]
        // 3c: invokeinterface java/util/Map.computeIfAbsent (Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object; 3
        // 41: checkcast java/util/List
        // 44: aload 11
        // 46: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 4b: pop
        // 4c: goto 79
        // 4f: aload 3
        // 50: invokevirtual com/mojang/blaze3d/vertex/PoseStack.last ()Lcom/mojang/blaze3d/vertex/PoseStack$Pose;
        // 53: invokevirtual com/mojang/blaze3d/vertex/PoseStack$Pose.pose ()Lorg/joml/Matrix4f;
        // 56: new org/joml/Vector3f
        // 59: dup
        // 5a: invokespecial org/joml/Vector3f.<init> ()V
        // 5d: invokevirtual org/joml/Matrix4f.transformPosition (Lorg/joml/Vector3f;)Lorg/joml/Vector3f;
        // 60: astore 12
        // 62: aload 0
        // 63: getfield net/minecraft/client/renderer/SubmitNodeCollection.translucentModelSubmits Ljava/util/List;
        // 66: new net/minecraft/client/renderer/SubmitNodeStorage$TranslucentModelSubmit
        // 69: dup
        // 6a: aload 11
        // 6c: aload 4
        // 6e: aload 12
        // 70: invokespecial net/minecraft/client/renderer/SubmitNodeStorage$TranslucentModelSubmit.<init> (Lnet/minecraft/client/renderer/SubmitNodeStorage$ModelSubmit;Lnet/minecraft/client/renderer/RenderType;Lorg/joml/Vector3f;)V
        // 73: invokeinterface java/util/List.add (Ljava/lang/Object;)Z 2
        // 78: pop
        // 79: return
    }

    @Override
    public void submitModelPart(
        ModelPart modelPart,
        PoseStack poseStack,
        RenderType renderType,
        int i,
        int j,
        @Nullable TextureAtlasSprite textureAtlasSprite,
        boolean bl,
        boolean bl2,
        int k,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        this.wasUsed = true;
        this.modelPartSubmits
            .computeIfAbsent(renderType, renderTypex -> new ArrayList<>())
            .add(new SubmitNodeStorage.ModelPartSubmit(poseStack.last().copy(), modelPart, i, j, textureAtlasSprite, bl, bl2, k, crumblingOverlay));
    }

    @Override
    public void submitBlock(PoseStack poseStack, BlockState blockState, int i, int j, int k) {
        this.wasUsed = true;
        this.blockSubmits.add(new SubmitNodeStorage.BlockSubmit(poseStack.last().copy(), blockState, i, j, k));
        Minecraft.getInstance()
            .getModelManager()
            .specialBlockModelRenderer()
            .get()
            .renderByBlock(blockState.getBlock(), ItemDisplayContext.NONE, poseStack, this.submitNodeStorage, i, j);
    }

    @Override
    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
        this.wasUsed = true;
        this.movingBlockSubmits.add(new SubmitNodeStorage.MovingBlockSubmit(new Matrix4f(poseStack.last().pose()), movingBlockRenderState));
    }

    @Override
    public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float g, float h, int i, int j, int k) {
        this.wasUsed = true;
        this.blockModelSubmits.add(new SubmitNodeStorage.BlockModelSubmit(poseStack.last().copy(), renderType, blockStateModel, f, g, h, i, j, k));
    }

    @Override
    public void submitItem(
        PoseStack poseStack,
        ItemDisplayContext itemDisplayContext,
        int i,
        int j,
        int k,
        int[] is,
        List<BakedQuad> list,
        RenderType renderType,
        ItemStackRenderState.FoilType foilType
    ) {
        this.wasUsed = true;
        this.itemSubmits.add(new SubmitNodeStorage.ItemSubmit(poseStack.last().copy(), itemDisplayContext, i, j, k, is, list, renderType, foilType));
    }

    @Override
    public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        this.wasUsed = true;
        List<SubmitNodeStorage.CustomGeometrySubmit> list = this.customGeometrySubmits.computeIfAbsent(renderType, renderTypex -> new ArrayList<>());
        list.add(new SubmitNodeStorage.CustomGeometrySubmit(poseStack.last().copy(), customGeometryRenderer));
    }

    @Override
    public void submitParticleGroup(SubmitNodeCollector.ParticleGroupRenderer particleGroupRenderer) {
        this.wasUsed = true;
        this.particleGroupRenderers.add(particleGroupRenderer);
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

    public List<SubmitNodeStorage.MovingBlockSubmit> getMovingBlockSubmits() {
        return this.movingBlockSubmits;
    }

    public List<SubmitNodeStorage.BlockModelSubmit> getBlockModelSubmits() {
        return this.blockModelSubmits;
    }

    public Map<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> getModelPartSubmits() {
        return this.modelPartSubmits;
    }

    public List<SubmitNodeStorage.ItemSubmit> getItemSubmits() {
        return this.itemSubmits;
    }

    public List<SubmitNodeCollector.ParticleGroupRenderer> getParticleGroupRenderers() {
        return this.particleGroupRenderers;
    }

    public Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> getOpaqueModelSubmits() {
        return this.opaqueModelSubmits;
    }

    public List<SubmitNodeStorage.TranslucentModelSubmit<?>> getTranslucentModelSubmits() {
        return this.translucentModelSubmits;
    }

    public Map<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> getCustomGeometrySubmits() {
        return this.customGeometrySubmits;
    }

    public boolean wasUsed() {
        return this.wasUsed;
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
        this.movingBlockSubmits.clear();
        this.blockModelSubmits.clear();
        this.itemSubmits.clear();
        this.translucentModelSubmits.clear();
        this.particleGroupRenderers.clear();

        for (Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> entry : this.opaqueModelSubmits.entrySet()) {
            List<SubmitNodeStorage.ModelSubmit<?>> list = entry.getValue();
            if (!list.isEmpty()) {
                this.usedModelSubmitBuckets.add(entry.getKey());
                list.clear();
            }
        }

        for (Entry<RenderType, List<SubmitNodeStorage.CustomGeometrySubmit>> entry2 : this.customGeometrySubmits.entrySet()) {
            if (!entry2.getValue().isEmpty()) {
                this.customGeometrySubmitsUsage.add(entry2.getKey());
                entry2.getValue().clear();
            }
        }

        for (Entry<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> entry3 : this.modelPartSubmits.entrySet()) {
            if (!entry3.getValue().isEmpty()) {
                this.modelPartSubmitsUsage.add(entry3.getKey());
                entry3.getValue().clear();
            }
        }
    }

    public void endFrame() {
        this.opaqueModelSubmits.keySet().removeIf(renderType -> !this.usedModelSubmitBuckets.contains(renderType));
        this.usedModelSubmitBuckets.clear();
        this.modelPartSubmits.keySet().removeIf(renderType -> !this.modelPartSubmitsUsage.contains(renderType));
        this.modelPartSubmitsUsage.clear();
        this.customGeometrySubmits.keySet().removeIf(renderType -> !this.customGeometrySubmitsUsage.contains(renderType));
        this.customGeometrySubmitsUsage.clear();
        this.wasUsed = false;
    }
}

