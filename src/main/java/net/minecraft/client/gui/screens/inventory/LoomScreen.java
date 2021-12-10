package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;

@Environment(EnvType.CLIENT)
public class LoomScreen extends AbstractContainerScreen<LoomMenu> {
    private static final ResourceLocation BG_LOCATION = new ResourceLocation("textures/gui/container/loom.png");
    private static final int BASE_PATTERN_INDEX = 1;
    private static final int PATTERN_COLUMNS = 4;
    private static final int PATTERN_ROWS = 4;
    private static final int TOTAL_PATTERN_ROWS = (BannerPattern.COUNT - BannerPattern.PATTERN_ITEM_COUNT - 1 + 4 - 1) / 4;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int PATTERN_IMAGE_SIZE = 14;
    private static final int SCROLLER_FULL_HEIGHT = 56;
    private static final int PATTERNS_X = 60;
    private static final int PATTERNS_Y = 13;
    private ModelPart flag;
    @Nullable
    private List<Pair<BannerPattern, DyeColor>> resultBannerPatterns;
    private ItemStack bannerStack = ItemStack.EMPTY;
    private ItemStack dyeStack = ItemStack.EMPTY;
    private ItemStack patternStack = ItemStack.EMPTY;
    private boolean displayPatterns;
    private boolean displaySpecialPattern;
    private boolean hasMaxPatterns;
    private float scrollOffs;
    private boolean scrolling;
    private int startIndex = 1;

    public LoomScreen(LoomMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        menu.registerUpdateListener(this::containerChanged);
        this.titleLabelY -= 2;
    }

    @Override
    protected void init() {
        super.init();
        this.flag = this.minecraft.getEntityModels().bakeLayer(ModelLayers.BANNER).getChild("flag");
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int x, int y) {
        this.renderBackground(poseStack);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BG_LOCATION);
        int i = this.leftPos;
        int j = this.topPos;
        this.blit(poseStack, i, j, 0, 0, this.imageWidth, this.imageHeight);
        Slot slot = this.menu.getBannerSlot();
        Slot slot2 = this.menu.getDyeSlot();
        Slot slot3 = this.menu.getPatternSlot();
        Slot slot4 = this.menu.getResultSlot();
        if (!slot.hasItem()) {
            this.blit(poseStack, i + slot.x, j + slot.y, this.imageWidth, 0, 16, 16);
        }

        if (!slot2.hasItem()) {
            this.blit(poseStack, i + slot2.x, j + slot2.y, this.imageWidth + 16, 0, 16, 16);
        }

        if (!slot3.hasItem()) {
            this.blit(poseStack, i + slot3.x, j + slot3.y, this.imageWidth + 32, 0, 16, 16);
        }

        int k = (int)(41.0F * this.scrollOffs);
        this.blit(poseStack, i + 119, j + 13 + k, 232 + (this.displayPatterns ? 0 : 12), 0, 12, 15);
        Lighting.setupForFlatItems();
        if (this.resultBannerPatterns != null && !this.hasMaxPatterns) {
            MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
            poseStack.pushPose();
            poseStack.translate(i + 139, j + 52, 0.0);
            poseStack.scale(24.0F, -24.0F, 1.0F);
            poseStack.translate(0.5, 0.5, 0.5);
            float f = 0.6666667F;
            poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
            this.flag.xRot = 0.0F;
            this.flag.y = -32.0F;
            BannerRenderer.renderPatterns(
                poseStack, bufferSource, 15728880, OverlayTexture.NO_OVERLAY, this.flag, ModelBakery.BANNER_BASE, true, this.resultBannerPatterns
            );
            poseStack.popPose();
            bufferSource.endBatch();
        } else if (this.hasMaxPatterns) {
            this.blit(poseStack, i + slot4.x - 2, j + slot4.y - 2, this.imageWidth, 17, 17, 16);
        }

        if (this.displayPatterns) {
            int l = i + 60;
            int m = j + 13;
            int n = this.startIndex + 16;

            for (int o = this.startIndex; o < n && o < BannerPattern.COUNT - BannerPattern.PATTERN_ITEM_COUNT; o++) {
                int p = o - this.startIndex;
                int q = l + p % 4 * 14;
                int r = m + p / 4 * 14;
                RenderSystem.setShaderTexture(0, BG_LOCATION);
                int s = this.imageHeight;
                if (o == this.menu.getSelectedBannerPatternIndex()) {
                    s += 14;
                } else if (x >= q && y >= r && x < q + 14 && y < r + 14) {
                    s += 28;
                }

                this.blit(poseStack, q, r, 0, s, 14, 14);
                this.renderPattern(o, q, r);
            }
        } else if (this.displaySpecialPattern) {
            int t = i + 60;
            int u = j + 13;
            RenderSystem.setShaderTexture(0, BG_LOCATION);
            this.blit(poseStack, t, u, 0, this.imageHeight, 14, 14);
            int v = this.menu.getSelectedBannerPatternIndex();
            this.renderPattern(v, t, u);
        }

        Lighting.setupFor3DItems();
    }

    private void renderPattern(int patternIndex, int x, int y) {
        CompoundTag compoundTag = new CompoundTag();
        ListTag listTag = new BannerPattern.Builder()
            .addPattern(BannerPattern.BASE, DyeColor.GRAY)
            .addPattern(BannerPattern.values()[patternIndex], DyeColor.WHITE)
            .toListTag();
        compoundTag.put("Patterns", listTag);
        ItemStack itemStack = new ItemStack(Items.GRAY_BANNER);
        BlockItem.setBlockEntityData(itemStack, BlockEntityType.BANNER, compoundTag);
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate(x + 0.5F, y + 16, 0.0);
        poseStack.scale(6.0F, -6.0F, 1.0F);
        poseStack.translate(0.5, 0.5, 0.0);
        poseStack.translate(0.5, 0.5, 0.5);
        float f = 0.6666667F;
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
        this.flag.xRot = 0.0F;
        this.flag.y = -32.0F;
        List<Pair<BannerPattern, DyeColor>> list = BannerBlockEntity.createPatterns(DyeColor.GRAY, BannerBlockEntity.getItemPatterns(itemStack));
        BannerRenderer.renderPatterns(poseStack, bufferSource, 15728880, OverlayTexture.NO_OVERLAY, this.flag, ModelBakery.BANNER_BASE, true, list);
        poseStack.popPose();
        bufferSource.endBatch();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.displayPatterns) {
            int i = this.leftPos + 60;
            int j = this.topPos + 13;
            int k = this.startIndex + 16;

            for (int l = this.startIndex; l < k; l++) {
                int m = l - this.startIndex;
                double d = mouseX - (i + m % 4 * 14);
                double e = mouseY - (j + m / 4 * 14);
                if (d >= 0.0 && e >= 0.0 && d < 14.0 && e < 14.0 && this.menu.clickMenuButton(this.minecraft.player, l)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_LOOM_SELECT_PATTERN, 1.0F));
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, l);
                    return true;
                }
            }

            i = this.leftPos + 119;
            j = this.topPos + 9;
            if (mouseX >= i && mouseX < i + 12 && mouseY >= j && mouseY < j + 56) {
                this.scrolling = true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && this.displayPatterns) {
            int i = this.topPos + 13;
            int j = i + 56;
            this.scrollOffs = ((float)mouseY - i - 7.5F) / (j - i - 15.0F);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            int k = TOTAL_PATTERN_ROWS - 4;
            int l = (int)(this.scrollOffs * k + 0.5);
            if (l < 0) {
                l = 0;
            }

            this.startIndex = 1 + l * 4;
            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.displayPatterns) {
            int i = TOTAL_PATTERN_ROWS - 4;
            this.scrollOffs = (float)(this.scrollOffs - delta / i);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = 1 + (int)(this.scrollOffs * i + 0.5) * 4;
        }

        return true;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return mouseX < guiLeft || mouseY < guiTop || mouseX >= guiLeft + this.imageWidth || mouseY >= guiTop + this.imageHeight;
    }

    private void containerChanged() {
        ItemStack itemStack = this.menu.getResultSlot().getItem();
        if (itemStack.isEmpty()) {
            this.resultBannerPatterns = null;
        } else {
            this.resultBannerPatterns = BannerBlockEntity.createPatterns(
                ((BannerItem)itemStack.getItem()).getColor(), BannerBlockEntity.getItemPatterns(itemStack)
            );
        }

        ItemStack itemStack2 = this.menu.getBannerSlot().getItem();
        ItemStack itemStack3 = this.menu.getDyeSlot().getItem();
        ItemStack itemStack4 = this.menu.getPatternSlot().getItem();
        CompoundTag compoundTag = BlockItem.getBlockEntityData(itemStack2);
        this.hasMaxPatterns = compoundTag != null
            && compoundTag.contains("Patterns", 9)
            && !itemStack2.isEmpty()
            && compoundTag.getList("Patterns", 10).size() >= 6;
        if (this.hasMaxPatterns) {
            this.resultBannerPatterns = null;
        }

        if (!ItemStack.matches(itemStack2, this.bannerStack)
            || !ItemStack.matches(itemStack3, this.dyeStack)
            || !ItemStack.matches(itemStack4, this.patternStack)) {
            this.displayPatterns = !itemStack2.isEmpty() && !itemStack3.isEmpty() && itemStack4.isEmpty() && !this.hasMaxPatterns;
            this.displaySpecialPattern = !this.hasMaxPatterns && !itemStack4.isEmpty() && !itemStack2.isEmpty() && !itemStack3.isEmpty();
        }

        this.bannerStack = itemStack2.copy();
        this.dyeStack = itemStack3.copy();
        this.patternStack = itemStack4.copy();
    }
}

