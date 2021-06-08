package net.minecraft.client.renderer.entity;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import java.util.List;
import java.util.Random;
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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;

@Environment(EnvType.CLIENT)
public class ItemRenderer implements ResourceManagerReloadListener {
    public static final ResourceLocation ENCHANT_GLINT_LOCATION = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final Set<Item> IGNORED = Sets.newHashSet(Items.AIR);
    private static final int GUI_SLOT_CENTER_X = 8;
    private static final int GUI_SLOT_CENTER_Y = 8;
    public static final int ITEM_COUNT_BLIT_OFFSET = 200;
    public static final float COMPASS_FOIL_UI_SCALE = 0.5F;
    public static final float COMPASS_FOIL_FIRST_PERSON_SCALE = 0.75F;
    public float blitOffset;
    private final ItemModelShaper itemModelShaper;
    private final TextureManager textureManager;
    private final ItemColors itemColors;
    private final BlockEntityWithoutLevelRenderer blockEntityRenderer;

    public ItemRenderer(
        TextureManager textureManager, ModelManager modelManager, ItemColors itemColors, BlockEntityWithoutLevelRenderer blockEntityWithoutLevelRenderer
    ) {
        this.textureManager = textureManager;
        this.itemModelShaper = new ItemModelShaper(modelManager);
        this.blockEntityRenderer = blockEntityWithoutLevelRenderer;

        for (Item item : Registry.ITEM) {
            if (!IGNORED.contains(item)) {
                this.itemModelShaper.register(item, new ModelResourceLocation(Registry.ITEM.getKey(item), "inventory"));
            }
        }

        this.itemColors = itemColors;
    }

    public ItemModelShaper getItemModelShaper() {
        return this.itemModelShaper;
    }

    private void renderModelLists(BakedModel model, ItemStack stack, int combinedLight, int combinedOverlay, PoseStack matrixStack, VertexConsumer buffer) {
        Random random = new Random();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            this.renderQuadList(matrixStack, buffer, model.getQuads(null, direction, random), stack, combinedLight, combinedOverlay);
        }

        random.setSeed(42L);
        this.renderQuadList(matrixStack, buffer, model.getQuads(null, null, random), stack, combinedLight, combinedOverlay);
    }

    public void render(
        ItemStack itemStack,
        ItemTransforms.TransformType transformType,
        boolean leftHand,
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int combinedLight,
        int combinedOverlay,
        BakedModel model
    ) {
        if (!itemStack.isEmpty()) {
            matrixStack.pushPose();
            boolean bl = transformType == ItemTransforms.TransformType.GUI
                || transformType == ItemTransforms.TransformType.GROUND
                || transformType == ItemTransforms.TransformType.FIXED;
            if (bl) {
                if (itemStack.is(Items.TRIDENT)) {
                    model = this.itemModelShaper.getModelManager().getModel(new ModelResourceLocation("minecraft:trident#inventory"));
                } else if (itemStack.is(Items.SPYGLASS)) {
                    model = this.itemModelShaper.getModelManager().getModel(new ModelResourceLocation("minecraft:spyglass#inventory"));
                }
            }

            model.getTransforms().getTransform(transformType).apply(leftHand, matrixStack);
            matrixStack.translate(-0.5, -0.5, -0.5);
            if (!model.isCustomRenderer() && (!itemStack.is(Items.TRIDENT) || bl)) {
                boolean bl2;
                if (transformType != ItemTransforms.TransformType.GUI && !transformType.firstPerson() && itemStack.getItem() instanceof BlockItem) {
                    Block block = ((BlockItem)itemStack.getItem()).getBlock();
                    bl2 = !(block instanceof HalfTransparentBlock) && !(block instanceof StainedGlassPaneBlock);
                } else {
                    bl2 = true;
                }

                RenderType renderType = ItemBlockRenderTypes.getRenderType(itemStack, bl2);
                VertexConsumer vertexConsumer;
                if (itemStack.is(Items.COMPASS) && itemStack.hasFoil()) {
                    matrixStack.pushPose();
                    PoseStack.Pose pose = matrixStack.last();
                    if (transformType == ItemTransforms.TransformType.GUI) {
                        pose.pose().multiply(0.5F);
                    } else if (transformType.firstPerson()) {
                        pose.pose().multiply(0.75F);
                    }

                    if (bl2) {
                        vertexConsumer = getCompassFoilBufferDirect(buffer, renderType, pose);
                    } else {
                        vertexConsumer = getCompassFoilBuffer(buffer, renderType, pose);
                    }

                    matrixStack.popPose();
                } else if (bl2) {
                    vertexConsumer = getFoilBufferDirect(buffer, renderType, true, itemStack.hasFoil());
                } else {
                    vertexConsumer = getFoilBuffer(buffer, renderType, true, itemStack.hasFoil());
                }

                this.renderModelLists(model, itemStack, combinedLight, combinedOverlay, matrixStack, vertexConsumer);
            } else {
                this.blockEntityRenderer.renderByItem(itemStack, transformType, matrixStack, buffer, combinedLight, combinedOverlay);
            }

            matrixStack.popPose();
        }
    }

    public static VertexConsumer getArmorFoilBuffer(MultiBufferSource buffer, RenderType renderType, boolean noEntity, boolean withGlint) {
        return withGlint
            ? VertexMultiConsumer.create(buffer.getBuffer(noEntity ? RenderType.armorGlint() : RenderType.armorEntityGlint()), buffer.getBuffer(renderType))
            : buffer.getBuffer(renderType);
    }

    public static VertexConsumer getCompassFoilBuffer(MultiBufferSource buffer, RenderType renderType, PoseStack.Pose matrixEntry) {
        return VertexMultiConsumer.create(
            new SheetedDecalTextureGenerator(buffer.getBuffer(RenderType.glint()), matrixEntry.pose(), matrixEntry.normal()), buffer.getBuffer(renderType)
        );
    }

    public static VertexConsumer getCompassFoilBufferDirect(MultiBufferSource buffer, RenderType renderType, PoseStack.Pose matrixEntry) {
        return VertexMultiConsumer.create(
            new SheetedDecalTextureGenerator(buffer.getBuffer(RenderType.glintDirect()), matrixEntry.pose(), matrixEntry.normal()),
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

    private void renderQuadList(
        PoseStack matrixStack, VertexConsumer buffer, List<BakedQuad> quads, ItemStack itemStack, int combinedLight, int combinedOverlay
    ) {
        boolean bl = !itemStack.isEmpty();
        PoseStack.Pose pose = matrixStack.last();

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

    public BakedModel getModel(ItemStack itemStack, @Nullable Level level, @Nullable LivingEntity livingEntity, int i) {
        BakedModel bakedModel;
        if (itemStack.is(Items.TRIDENT)) {
            bakedModel = this.itemModelShaper.getModelManager().getModel(new ModelResourceLocation("minecraft:trident_in_hand#inventory"));
        } else if (itemStack.is(Items.SPYGLASS)) {
            bakedModel = this.itemModelShaper.getModelManager().getModel(new ModelResourceLocation("minecraft:spyglass_in_hand#inventory"));
        } else {
            bakedModel = this.itemModelShaper.getItemModel(itemStack);
        }

        ClientLevel clientLevel = level instanceof ClientLevel ? (ClientLevel)level : null;
        BakedModel bakedModel4 = bakedModel.getOverrides().resolve(bakedModel, itemStack, clientLevel, livingEntity, i);
        return bakedModel4 == null ? this.itemModelShaper.getModelManager().getMissingModel() : bakedModel4;
    }

    public void renderStatic(
        ItemStack itemStack, ItemTransforms.TransformType transformType, int i, int j, PoseStack poseStack, MultiBufferSource multiBufferSource, int k
    ) {
        this.renderStatic(null, itemStack, transformType, false, poseStack, multiBufferSource, null, i, j, k);
    }

    public void renderStatic(
        @Nullable LivingEntity livingEntity,
        ItemStack itemStack,
        ItemTransforms.TransformType transformType,
        boolean bl,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        @Nullable Level level,
        int i,
        int j,
        int k
    ) {
        if (!itemStack.isEmpty()) {
            BakedModel bakedModel = this.getModel(itemStack, level, livingEntity, k);
            this.render(itemStack, transformType, bl, poseStack, multiBufferSource, i, j, bakedModel);
        }
    }

    public void renderGuiItem(ItemStack stack, int x, int y) {
        this.renderGuiItem(stack, x, y, this.getModel(stack, null, null, 0));
    }

    protected void renderGuiItem(ItemStack stack, int x, int y, BakedModel bakedmodel) {
        this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        PoseStack poseStack = RenderSystem.getModelViewStack();
        poseStack.pushPose();
        poseStack.translate(x, y, 100.0F + this.blitOffset);
        poseStack.translate(8.0, 8.0, 0.0);
        poseStack.scale(1.0F, -1.0F, 1.0F);
        poseStack.scale(16.0F, 16.0F, 16.0F);
        RenderSystem.applyModelViewMatrix();
        PoseStack poseStack2 = new PoseStack();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        boolean bl = !bakedmodel.usesBlockLight();
        if (bl) {
            Lighting.setupForFlatItems();
        }

        this.render(stack, ItemTransforms.TransformType.GUI, false, poseStack2, bufferSource, 15728880, OverlayTexture.NO_OVERLAY, bakedmodel);
        bufferSource.endBatch();
        RenderSystem.enableDepthTest();
        if (bl) {
            Lighting.setupFor3DItems();
        }

        poseStack.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    public void renderAndDecorateItem(ItemStack stack, int xPosition, int yPosition) {
        this.tryRenderGuiItem(Minecraft.getInstance().player, stack, xPosition, yPosition, 0);
    }

    public void renderAndDecorateItem(ItemStack itemStack, int i, int j, int k) {
        this.tryRenderGuiItem(Minecraft.getInstance().player, itemStack, i, j, k);
    }

    public void renderAndDecorateItem(ItemStack itemStack, int i, int j, int k, int l) {
        this.tryRenderGuiItem(Minecraft.getInstance().player, itemStack, i, j, k, l);
    }

    public void renderAndDecorateFakeItem(ItemStack stack, int x, int y) {
        this.tryRenderGuiItem(null, stack, x, y, 0);
    }

    public void renderAndDecorateItem(LivingEntity livingEntity, ItemStack itemStack, int i, int j, int k) {
        this.tryRenderGuiItem(livingEntity, itemStack, i, j, k);
    }

    private void tryRenderGuiItem(@Nullable LivingEntity livingEntity, ItemStack itemStack, int i, int j, int k) {
        this.tryRenderGuiItem(livingEntity, itemStack, i, j, k, 0);
    }

    private void tryRenderGuiItem(@Nullable LivingEntity livingEntity, ItemStack itemStack, int i, int j, int k, int l) {
        if (!itemStack.isEmpty()) {
            BakedModel bakedModel = this.getModel(itemStack, null, livingEntity, k);
            this.blitOffset = bakedModel.isGui3d() ? this.blitOffset + 50.0F + l : this.blitOffset + 50.0F;

            try {
                this.renderGuiItem(itemStack, i, j, bakedModel);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering item");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Item being rendered");
                crashReportCategory.setDetail("Item Type", () -> String.valueOf(itemStack.getItem()));
                crashReportCategory.setDetail("Item Damage", () -> String.valueOf(itemStack.getDamageValue()));
                crashReportCategory.setDetail("Item NBT", () -> String.valueOf(itemStack.getTag()));
                crashReportCategory.setDetail("Item Foil", () -> String.valueOf(itemStack.hasFoil()));
                throw new ReportedException(crashReport);
            }

            this.blitOffset = bakedModel.isGui3d() ? this.blitOffset - 50.0F - l : this.blitOffset - 50.0F;
        }
    }

    public void renderGuiItemDecorations(Font fr, ItemStack stack, int xPosition, int yPosition) {
        this.renderGuiItemDecorations(fr, stack, xPosition, yPosition, null);
    }

    /**
     * Renders the stack size and/or damage bar for the given ItemStack.
     */
    public void renderGuiItemDecorations(Font fr, ItemStack stack, int xPosition, int yPosition, @Nullable String text) {
        if (!stack.isEmpty()) {
            PoseStack poseStack = new PoseStack();
            if (stack.getCount() != 1 || text != null) {
                String string = text == null ? String.valueOf(stack.getCount()) : text;
                poseStack.translate(0.0, 0.0, this.blitOffset + 200.0F);
                MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
                fr.drawInBatch(
                    string, xPosition + 19 - 2 - fr.width(string), yPosition + 6 + 3, 16777215, true, poseStack.last().pose(), bufferSource, false, 0, 15728880
                );
                bufferSource.endBatch();
            }

            if (stack.isBarVisible()) {
                RenderSystem.disableDepthTest();
                RenderSystem.disableTexture();
                RenderSystem.disableBlend();
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuilder();
                int i = stack.getBarWidth();
                int j = stack.getBarColor();
                this.fillRect(bufferBuilder, xPosition + 2, yPosition + 13, 13, 2, 0, 0, 0, 255);
                this.fillRect(bufferBuilder, xPosition + 2, yPosition + 13, i, 1, j >> 16 & 0xFF, j >> 8 & 0xFF, j & 0xFF, 255);
                RenderSystem.enableBlend();
                RenderSystem.enableTexture();
                RenderSystem.enableDepthTest();
            }

            LocalPlayer localPlayer = Minecraft.getInstance().player;
            float f = localPlayer == null ? 0.0F : localPlayer.getCooldowns().getCooldownPercent(stack.getItem(), Minecraft.getInstance().getFrameTime());
            if (f > 0.0F) {
                RenderSystem.disableDepthTest();
                RenderSystem.disableTexture();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                Tesselator tesselator2 = Tesselator.getInstance();
                BufferBuilder bufferBuilder2 = tesselator2.getBuilder();
                this.fillRect(bufferBuilder2, xPosition, yPosition + Mth.floor(16.0F * (1.0F - f)), 16, Mth.ceil(16.0F * f), 255, 255, 255, 127);
                RenderSystem.enableTexture();
                RenderSystem.enableDepthTest();
            }
        }
    }

    /**
     * Draw with the WorldRenderer
     */
    private void fillRect(BufferBuilder renderer, int x, int y, int width, int height, int red, int green, int blue, int alpha) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        renderer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        renderer.vertex(x + 0, y + 0, 0.0).color(red, green, blue, alpha).endVertex();
        renderer.vertex(x + 0, y + height, 0.0).color(red, green, blue, alpha).endVertex();
        renderer.vertex(x + width, y + height, 0.0).color(red, green, blue, alpha).endVertex();
        renderer.vertex(x + width, y + 0, 0.0).color(red, green, blue, alpha).endVertex();
        renderer.end();
        BufferUploader.end(renderer);
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.itemModelShaper.rebuildCache();
    }
}

