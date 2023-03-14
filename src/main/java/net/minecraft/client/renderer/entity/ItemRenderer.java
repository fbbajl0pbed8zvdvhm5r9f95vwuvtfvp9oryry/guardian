package net.minecraft.client.renderer.entity;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.math.MatrixUtil;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class ItemRenderer implements ResourceManagerReloadListener {
    public static final ResourceLocation ENCHANTED_GLINT_ENTITY = new ResourceLocation("textures/misc/enchanted_glint_entity.png");
    public static final ResourceLocation ENCHANTED_GLINT_ITEM = new ResourceLocation("textures/misc/enchanted_glint_item.png");
    private static final Set<Item> IGNORED = Sets.newHashSet(Items.AIR);
    private static final int GUI_SLOT_CENTER_X = 8;
    private static final int GUI_SLOT_CENTER_Y = 8;
    public static final int ITEM_COUNT_BLIT_OFFSET = 200;
    public static final float COMPASS_FOIL_UI_SCALE = 0.5F;
    public static final float COMPASS_FOIL_FIRST_PERSON_SCALE = 0.75F;
    public static final float COMPASS_FOIL_TEXTURE_SCALE = 0.0078125F;
    private static final ModelResourceLocation TRIDENT_MODEL = ModelResourceLocation.vanilla("trident", "inventory");
    public static final ModelResourceLocation TRIDENT_IN_HAND_MODEL = ModelResourceLocation.vanilla("trident_in_hand", "inventory");
    private static final ModelResourceLocation SPYGLASS_MODEL = ModelResourceLocation.vanilla("spyglass", "inventory");
    public static final ModelResourceLocation SPYGLASS_IN_HAND_MODEL = ModelResourceLocation.vanilla("spyglass_in_hand", "inventory");
    private final Minecraft minecraft;
    private final ItemModelShaper itemModelShaper;
    private final TextureManager textureManager;
    private final ItemColors itemColors;
    private final BlockEntityWithoutLevelRenderer blockEntityRenderer;

    public ItemRenderer(
        Minecraft minecraft,
        TextureManager textureManager,
        ModelManager modelManager,
        ItemColors itemColors,
        BlockEntityWithoutLevelRenderer blockEntityRenderer
    ) {
        this.minecraft = minecraft;
        this.textureManager = textureManager;
        this.itemModelShaper = new ItemModelShaper(modelManager);
        this.blockEntityRenderer = blockEntityRenderer;

        for (Item item : BuiltInRegistries.ITEM) {
            if (!IGNORED.contains(item)) {
                this.itemModelShaper.register(item, new ModelResourceLocation(BuiltInRegistries.ITEM.getKey(item), "inventory"));
            }
        }

        this.itemColors = itemColors;
    }

    public ItemModelShaper getItemModelShaper() {
        return this.itemModelShaper;
    }

    private void renderModelLists(BakedModel model, ItemStack stack, int combinedLight, int combinedOverlay, PoseStack matrixStack, VertexConsumer buffer) {
        RandomSource randomSource = RandomSource.create();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            randomSource.setSeed(42L);
            this.renderQuadList(matrixStack, buffer, model.getQuads(null, direction, randomSource), stack, combinedLight, combinedOverlay);
        }

        randomSource.setSeed(42L);
        this.renderQuadList(matrixStack, buffer, model.getQuads(null, null, randomSource), stack, combinedLight, combinedOverlay);
    }

    public void render(
        ItemStack itemStack,
        ItemDisplayContext displayContext,
        boolean leftHand,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int combinedLight,
        int combinedOverlay,
        BakedModel model
    ) {
        if (!itemStack.isEmpty()) {
            poseStack.pushPose();
            boolean bl = displayContext == ItemDisplayContext.GUI || displayContext == ItemDisplayContext.GROUND || displayContext == ItemDisplayContext.FIXED;
            if (bl) {
                if (itemStack.is(Items.TRIDENT)) {
                    model = this.itemModelShaper.getModelManager().getModel(TRIDENT_MODEL);
                } else if (itemStack.is(Items.SPYGLASS)) {
                    model = this.itemModelShaper.getModelManager().getModel(SPYGLASS_MODEL);
                }
            }

            model.getTransforms().getTransform(displayContext).apply(leftHand, poseStack);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            if (!model.isCustomRenderer() && (!itemStack.is(Items.TRIDENT) || bl)) {
                boolean bl2;
                if (displayContext != ItemDisplayContext.GUI && !displayContext.firstPerson() && itemStack.getItem() instanceof BlockItem) {
                    Block block = ((BlockItem)itemStack.getItem()).getBlock();
                    bl2 = !(block instanceof HalfTransparentBlock) && !(block instanceof StainedGlassPaneBlock);
                } else {
                    bl2 = true;
                }

                RenderType renderType = ItemBlockRenderTypes.getRenderType(itemStack, bl2);
                VertexConsumer vertexConsumer;
                if (itemStack.is(ItemTags.COMPASSES) && itemStack.hasFoil()) {
                    poseStack.pushPose();
                    PoseStack.Pose pose = poseStack.last();
                    if (displayContext == ItemDisplayContext.GUI) {
                        MatrixUtil.mulComponentWise(pose.pose(), 0.5F);
                    } else if (displayContext.firstPerson()) {
                        MatrixUtil.mulComponentWise(pose.pose(), 0.75F);
                    }

                    if (bl2) {
                        vertexConsumer = getCompassFoilBufferDirect(buffer, renderType, pose);
                    } else {
                        vertexConsumer = getCompassFoilBuffer(buffer, renderType, pose);
                    }

                    poseStack.popPose();
                } else if (bl2) {
                    vertexConsumer = getFoilBufferDirect(buffer, renderType, true, itemStack.hasFoil());
                } else {
                    vertexConsumer = getFoilBuffer(buffer, renderType, true, itemStack.hasFoil());
                }

                this.renderModelLists(model, itemStack, combinedLight, combinedOverlay, poseStack, vertexConsumer);
            } else {
                this.blockEntityRenderer.renderByItem(itemStack, displayContext, poseStack, buffer, combinedLight, combinedOverlay);
            }

            poseStack.popPose();
        }
    }

    public static VertexConsumer getArmorFoilBuffer(MultiBufferSource buffer, RenderType renderType, boolean noEntity, boolean withGlint) {
        return withGlint
            ? VertexMultiConsumer.create(buffer.getBuffer(noEntity ? RenderType.armorGlint() : RenderType.armorEntityGlint()), buffer.getBuffer(renderType))
            : buffer.getBuffer(renderType);
    }

    public static VertexConsumer getCompassFoilBuffer(MultiBufferSource buffer, RenderType renderType, PoseStack.Pose matrixEntry) {
        return VertexMultiConsumer.create(
            new SheetedDecalTextureGenerator(buffer.getBuffer(RenderType.glint()), matrixEntry.pose(), matrixEntry.normal(), 0.0078125F),
            buffer.getBuffer(renderType)
        );
    }

    public static VertexConsumer getCompassFoilBufferDirect(MultiBufferSource buffer, RenderType renderType, PoseStack.Pose matrixEntry) {
        return VertexMultiConsumer.create(
            new SheetedDecalTextureGenerator(buffer.getBuffer(RenderType.glintDirect()), matrixEntry.pose(), matrixEntry.normal(), 0.0078125F),
            buffer.getBuffer(renderType)
        );
    }

    public static VertexConsumer getFoilBuffer(MultiBufferSource buffer, RenderType renderType, boolean isItem, boolean glint) {
        if (glint) {
            return Minecraft.useShaderTransparency() && renderType == Sheets.translucentItemSheet()
                ? VertexMultiConsumer.create(buffer.getBuffer(RenderType.glintTranslucent()), buffer.getBuffer(renderType))
                : VertexMultiConsumer.create(buffer.getBuffer(isItem ? RenderType.glint() : RenderType.entityGlint()), buffer.getBuffer(renderType));
        } else {
            return buffer.getBuffer(renderType);
        }
    }

    public static VertexConsumer getFoilBufferDirect(MultiBufferSource buffer, RenderType renderType, boolean noEntity, boolean withGlint) {
        return withGlint
            ? VertexMultiConsumer.create(buffer.getBuffer(noEntity ? RenderType.glintDirect() : RenderType.entityGlintDirect()), buffer.getBuffer(renderType))
            : buffer.getBuffer(renderType);
    }

    private void renderQuadList(PoseStack poseStack, VertexConsumer buffer, List<BakedQuad> quads, ItemStack itemStack, int combinedLight, int combinedOverlay) {
        boolean bl = !itemStack.isEmpty();
        PoseStack.Pose pose = poseStack.last();

        for (BakedQuad bakedQuad : quads) {
            int i = -1;
            if (bl && bakedQuad.isTinted()) {
                i = this.itemColors.getColor(itemStack, bakedQuad.getTintIndex());
            }

            float f = (i >> 16 & 0xFF) / 255.0F;
            float g = (i >> 8 & 0xFF) / 255.0F;
            float h = (i & 0xFF) / 255.0F;
            buffer.putBulkData(pose, bakedQuad, f, g, h, combinedLight, combinedOverlay);
        }
    }

    public BakedModel getModel(ItemStack stack, @Nullable Level level, @Nullable LivingEntity entity, int seed) {
        BakedModel bakedModel;
        if (stack.is(Items.TRIDENT)) {
            bakedModel = this.itemModelShaper.getModelManager().getModel(TRIDENT_IN_HAND_MODEL);
        } else if (stack.is(Items.SPYGLASS)) {
            bakedModel = this.itemModelShaper.getModelManager().getModel(SPYGLASS_IN_HAND_MODEL);
        } else {
            bakedModel = this.itemModelShaper.getItemModel(stack);
        }

        ClientLevel clientLevel = level instanceof ClientLevel ? (ClientLevel)level : null;
        BakedModel bakedModel4 = bakedModel.getOverrides().resolve(bakedModel, stack, clientLevel, entity, seed);
        return bakedModel4 == null ? this.itemModelShaper.getModelManager().getMissingModel() : bakedModel4;
    }

    public void renderStatic(
        ItemStack stack,
        ItemDisplayContext displayContext,
        int combinedLight,
        int combinedOverlay,
        PoseStack poseStack,
        MultiBufferSource buffer,
        @Nullable Level level,
        int seed
    ) {
        this.renderStatic(null, stack, displayContext, false, poseStack, buffer, level, combinedLight, combinedOverlay, seed);
    }

    public void renderStatic(
        @Nullable LivingEntity entity,
        ItemStack itemStack,
        ItemDisplayContext diplayContext,
        boolean leftHand,
        PoseStack poseStack,
        MultiBufferSource buffer,
        @Nullable Level level,
        int combinedLight,
        int combinedOverlay,
        int seed
    ) {
        if (!itemStack.isEmpty()) {
            BakedModel bakedModel = this.getModel(itemStack, level, entity, seed);
            this.render(itemStack, diplayContext, leftHand, poseStack, buffer, combinedLight, combinedOverlay, bakedModel);
        }
    }

    public void renderGuiItem(PoseStack poseStack, ItemStack stack, int x, int y) {
        this.renderGuiItem(poseStack, stack, x, y, this.getModel(stack, null, null, 0));
    }

    protected void renderGuiItem(PoseStack poseStack, ItemStack stack, int x, int y, BakedModel bakedModel) {
        poseStack.pushPose();
        poseStack.translate(x, y, 100.0F);
        poseStack.translate(8.0F, 8.0F, 0.0F);
        poseStack.mulPoseMatrix(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
        poseStack.scale(16.0F, 16.0F, 16.0F);
        MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
        boolean bl = !bakedModel.usesBlockLight();
        if (bl) {
            Lighting.setupForFlatItems();
        }

        PoseStack poseStack2 = RenderSystem.getModelViewStack();
        poseStack2.pushPose();
        poseStack2.mulPoseMatrix(poseStack.last().pose());
        RenderSystem.applyModelViewMatrix();
        this.render(stack, ItemDisplayContext.GUI, false, new PoseStack(), bufferSource, 15728880, OverlayTexture.NO_OVERLAY, bakedModel);
        bufferSource.endBatch();
        RenderSystem.enableDepthTest();
        if (bl) {
            Lighting.setupFor3DItems();
        }

        poseStack.popPose();
        poseStack2.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    public void renderAndDecorateItem(PoseStack poseStack, ItemStack stack, int x, int y) {
        this.tryRenderGuiItem(poseStack, this.minecraft.player, this.minecraft.level, stack, x, y, 0);
    }

    public void renderAndDecorateItem(PoseStack poseStack, ItemStack stack, int x, int y, int seed) {
        this.tryRenderGuiItem(poseStack, this.minecraft.player, this.minecraft.level, stack, x, y, seed);
    }

    public void renderAndDecorateItem(PoseStack poseStack, ItemStack stack, int x, int y, int seed, int i) {
        this.tryRenderGuiItem(poseStack, this.minecraft.player, this.minecraft.level, stack, x, y, seed, i);
    }

    public void renderAndDecorateFakeItem(PoseStack poseStack, ItemStack stack, int x, int y) {
        this.tryRenderGuiItem(poseStack, null, this.minecraft.level, stack, x, y, 0);
    }

    public void renderAndDecorateItem(PoseStack poseStack, LivingEntity entity, ItemStack stack, int x, int y, int seed) {
        this.tryRenderGuiItem(poseStack, entity, entity.level, stack, x, y, seed);
    }

    private void tryRenderGuiItem(PoseStack poseStack, @Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed) {
        this.tryRenderGuiItem(poseStack, entity, level, stack, x, y, seed, 0);
    }

    private void tryRenderGuiItem(PoseStack poseStack, @Nullable LivingEntity entity, @Nullable Level level, ItemStack stack, int x, int y, int seed, int i) {
        if (!stack.isEmpty()) {
            BakedModel bakedModel = this.getModel(stack, level, entity, seed);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 50 + (bakedModel.isGui3d() ? i : 0));

            try {
                this.renderGuiItem(poseStack, stack, x, y, bakedModel);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering item");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being rendered");
                crashReportCategory.setDetail("Item Type", () -> String.valueOf(stack.getItem()));
                crashReportCategory.setDetail("Item Damage", () -> String.valueOf(stack.getDamageValue()));
                crashReportCategory.setDetail("Item NBT", () -> String.valueOf(stack.getTag()));
                crashReportCategory.setDetail("Item Foil", () -> String.valueOf(stack.hasFoil()));
                throw new ReportedException(crashReport);
            }

            poseStack.popPose();
        }
    }

    public void renderGuiItemDecorations(PoseStack poseStack, Font font, ItemStack stack, int x, int y) {
        this.renderGuiItemDecorations(poseStack, font, stack, x, y, null);
    }

    public void renderGuiItemDecorations(PoseStack poseStack, Font font, ItemStack stack, int x, int y, @Nullable String text) {
        if (!stack.isEmpty()) {
            poseStack.pushPose();
            if (stack.getCount() != 1 || text != null) {
                String string = text == null ? String.valueOf(stack.getCount()) : text;
                poseStack.translate(0.0F, 0.0F, 200.0F);
                MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
                font.drawInBatch(
                    string,
                    x + 19 - 2 - font.width(string),
                    y + 6 + 3,
                    16777215,
                    true,
                    poseStack.last().pose(),
                    bufferSource,
                    Font.DisplayMode.NORMAL,
                    0,
                    15728880
                );
                bufferSource.endBatch();
            }

            if (stack.isBarVisible()) {
                RenderSystem.disableDepthTest();
                int i = stack.getBarWidth();
                int j = stack.getBarColor();
                int k = x + 2;
                int l = y + 13;
                GuiComponent.fill(poseStack, k, l, k + 13, l + 2, -16777216);
                GuiComponent.fill(poseStack, k, l, k + i, l + 1, j | 0xFF000000);
                RenderSystem.enableDepthTest();
            }

            LocalPlayer localPlayer = this.minecraft.player;
            float f = localPlayer == null ? 0.0F : localPlayer.getCooldowns().getCooldownPercent(stack.getItem(), this.minecraft.getFrameTime());
            if (f > 0.0F) {
                RenderSystem.disableDepthTest();
                int m = y + Mth.floor(16.0F * (1.0F - f));
                int n = m + Mth.ceil(16.0F * f);
                GuiComponent.fill(poseStack, x, m, x + 16, n, Integer.MAX_VALUE);
                RenderSystem.enableDepthTest();
            }

            poseStack.popPose();
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.itemModelShaper.rebuildCache();
    }
}

