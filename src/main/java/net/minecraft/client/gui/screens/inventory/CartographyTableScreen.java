package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class CartographyTableScreen extends AbstractContainerScreen<CartographyTableMenu> {
    private static final ResourceLocation BG_LOCATION = new ResourceLocation("textures/gui/container/cartography_table.png");

    public CartographyTableScreen(CartographyTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.titleLabelY -= 2;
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
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BG_LOCATION);
        int i = this.leftPos;
        int j = this.topPos;
        this.blit(poseStack, i, j, 0, 0, this.imageWidth, this.imageHeight);
        ItemStack itemStack = this.menu.getSlot(1).getItem();
        boolean bl = itemStack.is(Items.MAP);
        boolean bl2 = itemStack.is(Items.PAPER);
        boolean bl3 = itemStack.is(Items.GLASS_PANE);
        ItemStack itemStack2 = this.menu.getSlot(0).getItem();
        boolean bl4 = false;
        Integer integer;
        MapItemSavedData mapItemSavedData;
        if (itemStack2.is(Items.FILLED_MAP)) {
            integer = MapItem.getMapId(itemStack2);
            mapItemSavedData = MapItem.getSavedData(integer, this.minecraft.level);
            if (mapItemSavedData != null) {
                if (mapItemSavedData.locked) {
                    bl4 = true;
                    if (bl2 || bl3) {
                        this.blit(poseStack, i + 35, j + 31, this.imageWidth + 50, 132, 28, 21);
                    }
                }

                if (bl2 && mapItemSavedData.scale >= 4) {
                    bl4 = true;
                    this.blit(poseStack, i + 35, j + 31, this.imageWidth + 50, 132, 28, 21);
                }
            }
        } else {
            integer = null;
            mapItemSavedData = null;
        }

        this.renderResultingMap(poseStack, integer, mapItemSavedData, bl, bl2, bl3, bl4);
    }

    private void renderResultingMap(
        PoseStack poseStack,
        @Nullable Integer mapId,
        @Nullable MapItemSavedData mapData,
        boolean hasMap,
        boolean hasPaper,
        boolean hasGlassPane,
        boolean isMaxSize
    ) {
        int i = this.leftPos;
        int j = this.topPos;
        if (hasPaper && !isMaxSize) {
            this.blit(poseStack, i + 67, j + 13, this.imageWidth, 66, 66, 66);
            this.renderMap(poseStack, mapId, mapData, i + 85, j + 31, 0.226F);
        } else if (hasMap) {
            this.blit(poseStack, i + 67 + 16, j + 13, this.imageWidth, 132, 50, 66);
            this.renderMap(poseStack, mapId, mapData, i + 86, j + 16, 0.34F);
            RenderSystem.setShaderTexture(0, BG_LOCATION);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 1.0F);
            this.blit(poseStack, i + 67, j + 13 + 16, this.imageWidth, 132, 50, 66);
            this.renderMap(poseStack, mapId, mapData, i + 70, j + 32, 0.34F);
            poseStack.popPose();
        } else if (hasGlassPane) {
            this.blit(poseStack, i + 67, j + 13, this.imageWidth, 0, 66, 66);
            this.renderMap(poseStack, mapId, mapData, i + 71, j + 17, 0.45F);
            RenderSystem.setShaderTexture(0, BG_LOCATION);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 1.0F);
            this.blit(poseStack, i + 66, j + 12, 0, this.imageHeight, 66, 66);
            poseStack.popPose();
        } else {
            this.blit(poseStack, i + 67, j + 13, this.imageWidth, 0, 66, 66);
            this.renderMap(poseStack, mapId, mapData, i + 71, j + 17, 0.45F);
        }
    }

    private void renderMap(PoseStack poseStack, @Nullable Integer mapId, @Nullable MapItemSavedData mapData, int x, int y, float scale) {
        if (mapId != null && mapData != null) {
            poseStack.pushPose();
            poseStack.translate(x, y, 1.0F);
            poseStack.scale(scale, scale, 1.0F);
            MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
            this.minecraft.gameRenderer.getMapRenderer().render(poseStack, bufferSource, mapId, mapData, true, 15728880);
            bufferSource.endBatch();
            poseStack.popPose();
        }
    }
}

