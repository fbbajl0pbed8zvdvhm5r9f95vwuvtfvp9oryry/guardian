package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.math.MatrixUtil;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Environment(EnvType.CLIENT)
public class ItemRenderer {
    public static final ResourceLocation ENCHANTED_GLINT_ENTITY = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_entity.png");
    public static final ResourceLocation ENCHANTED_GLINT_ITEM = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_item.png");
    public static final int GUI_SLOT_CENTER_X = 8;
    public static final int GUI_SLOT_CENTER_Y = 8;
    public static final int ITEM_DECORATION_BLIT_OFFSET = 200;
    public static final float COMPASS_FOIL_UI_SCALE = 0.5F;
    public static final float COMPASS_FOIL_FIRST_PERSON_SCALE = 0.75F;
    public static final float COMPASS_FOIL_TEXTURE_SCALE = 0.0078125F;
    public static final int NO_TINT = -1;
    private final ItemModelResolver resolver;
    private final ItemStackRenderState scratchItemStackRenderState = new ItemStackRenderState();

    public ItemRenderer(ItemModelResolver itemModelResolver) {
        this.resolver = itemModelResolver;
    }

    private static void renderModelLists(BakedModel bakedModel, int[] is, int i, int j, PoseStack poseStack, VertexConsumer vertexConsumer) {
        RandomSource randomSource = RandomSource.create();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            randomSource.setSeed(42L);
            renderQuadList(poseStack, vertexConsumer, bakedModel.getQuads(null, direction, randomSource), is, i, j);
        }

        randomSource.setSeed(42L);
        renderQuadList(poseStack, vertexConsumer, bakedModel.getQuads(null, null, randomSource), is, i, j);
    }

    public static void renderItem(
        ItemDisplayContext itemDisplayContext,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        int[] is,
        BakedModel bakedModel,
        RenderType renderType,
        ItemStackRenderState.FoilType foilType
    ) {
        VertexConsumer vertexConsumer;
        if (foilType == ItemStackRenderState.FoilType.SPECIAL) {
            PoseStack.Pose pose = poseStack.last().copy();
            if (itemDisplayContext == ItemDisplayContext.GUI) {
                MatrixUtil.mulComponentWise(pose.pose(), 0.5F);
            } else if (itemDisplayContext.firstPerson()) {
                MatrixUtil.mulComponentWise(pose.pose(), 0.75F);
            }

            vertexConsumer = getCompassFoilBuffer(multiBufferSource, renderType, pose);
        } else {
            vertexConsumer = getFoilBuffer(multiBufferSource, renderType, true, foilType != ItemStackRenderState.FoilType.NONE);
        }

        renderModelLists(bakedModel, is, i, j, poseStack, vertexConsumer);
    }

    public static VertexConsumer getArmorFoilBuffer(MultiBufferSource multiBufferSource, RenderType renderType, boolean bl) {
        return bl
            ? VertexMultiConsumer.create(multiBufferSource.getBuffer(RenderType.armorEntityGlint()), multiBufferSource.getBuffer(renderType))
            : multiBufferSource.getBuffer(renderType);
    }

    private static VertexConsumer getCompassFoilBuffer(MultiBufferSource multiBufferSource, RenderType renderType, PoseStack.Pose pose) {
        return VertexMultiConsumer.create(
            new SheetedDecalTextureGenerator(multiBufferSource.getBuffer(RenderType.glint()), pose, 0.0078125F), multiBufferSource.getBuffer(renderType)
        );
    }

    public static VertexConsumer getFoilBuffer(MultiBufferSource multiBufferSource, RenderType renderType, boolean bl, boolean bl2) {
        if (bl2) {
            return Minecraft.useShaderTransparency() && renderType == Sheets.translucentItemSheet()
                ? VertexMultiConsumer.create(multiBufferSource.getBuffer(RenderType.glintTranslucent()), multiBufferSource.getBuffer(renderType))
                : VertexMultiConsumer.create(
                    multiBufferSource.getBuffer(bl ? RenderType.glint() : RenderType.entityGlint()), multiBufferSource.getBuffer(renderType)
                );
        } else {
            return multiBufferSource.getBuffer(renderType);
        }
    }

    private static int getLayerColorSafe(int[] is, int i) {
        return i >= 0 && i < is.length ? is[i] : -1;
    }

    private static void renderQuadList(PoseStack poseStack, VertexConsumer vertexConsumer, List<BakedQuad> list, int[] is, int i, int j) {
        PoseStack.Pose pose = poseStack.last();

        for (BakedQuad bakedQuad : list) {
            float f;
            float g;
            float h;
            float l;
            if (bakedQuad.isTinted()) {
                int k = getLayerColorSafe(is, bakedQuad.getTintIndex());
                f = ARGB.alpha(k) / 255.0F;
                g = ARGB.red(k) / 255.0F;
                h = ARGB.green(k) / 255.0F;
                l = ARGB.blue(k) / 255.0F;
            } else {
                f = 1.0F;
                g = 1.0F;
                h = 1.0F;
                l = 1.0F;
            }

            vertexConsumer.putBulkData(pose, bakedQuad, g, h, l, f, i, j);
        }
    }

    public void renderStatic(
        ItemStack itemStack,
        ItemDisplayContext itemDisplayContext,
        int i,
        int j,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        @Nullable Level level,
        int k
    ) {
        this.renderStatic(null, itemStack, itemDisplayContext, false, poseStack, multiBufferSource, level, i, j, k);
    }

    public void renderStatic(
        @Nullable LivingEntity livingEntity,
        ItemStack itemStack,
        ItemDisplayContext itemDisplayContext,
        boolean bl,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        @Nullable Level level,
        int i,
        int j,
        int k
    ) {
        this.resolver.updateForTopItem(this.scratchItemStackRenderState, itemStack, itemDisplayContext, bl, level, livingEntity, k);
        this.scratchItemStackRenderState.render(poseStack, multiBufferSource, i, j);
    }
}

