package net.minecraft.client.gui.screens.packs;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class TransferableSelectionList extends ObjectSelectionList<TransferableSelectionList.PackEntry> {
    static final ResourceLocation ICON_OVERLAY_LOCATION = new ResourceLocation("textures/gui/resource_packs.png");
    static final Component INCOMPATIBLE_TITLE = Component.translatable("pack.incompatible");
    static final Component INCOMPATIBLE_CONFIRM_TITLE = Component.translatable("pack.incompatible.confirm.title");
    private final Component title;
    private final Screen screen;

    public TransferableSelectionList(Minecraft minecraft, Screen screen, int width, int height, Component title) {
        super(minecraft, width, height, 32, height - 55 + 4, 36);
        this.screen = screen;
        this.title = title;
        this.centerListVertically = false;
        this.setRenderHeader(true, (int)(9.0F * 1.5F));
    }

    @Override
    protected void renderHeader(PoseStack poseStack, int x, int y, Tesselator tesselator) {
        Component component = Component.empty().append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
        this.minecraft.font.draw(poseStack, component, x + this.width / 2 - this.minecraft.font.width(component) / 2, Math.min(this.y0 + 3, y), 16777215);
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
    }

    @Override
    protected boolean isFocused() {
        return this.screen.getFocused() == this;
    }

    @Environment(EnvType.CLIENT)
    public static class PackEntry extends ObjectSelectionList.Entry<TransferableSelectionList.PackEntry> {
        private static final int ICON_OVERLAY_X_MOVE_RIGHT = 0;
        private static final int ICON_OVERLAY_X_MOVE_LEFT = 32;
        private static final int ICON_OVERLAY_X_MOVE_DOWN = 64;
        private static final int ICON_OVERLAY_X_MOVE_UP = 96;
        private static final int ICON_OVERLAY_Y_UNSELECTED = 0;
        private static final int ICON_OVERLAY_Y_SELECTED = 32;
        private static final int MAX_DESCRIPTION_WIDTH_PIXELS = 157;
        private static final int MAX_NAME_WIDTH_PIXELS = 157;
        private static final String TOO_LONG_NAME_SUFFIX = "...";
        private final TransferableSelectionList parent;
        protected final Minecraft minecraft;
        protected final Screen screen;
        private final PackSelectionModel.Entry pack;
        private final FormattedCharSequence nameDisplayCache;
        private final MultiLineLabel descriptionDisplayCache;
        private final FormattedCharSequence incompatibleNameDisplayCache;
        private final MultiLineLabel incompatibleDescriptionDisplayCache;

        public PackEntry(Minecraft minecraft, TransferableSelectionList parent, Screen screen, PackSelectionModel.Entry pack) {
            this.minecraft = minecraft;
            this.screen = screen;
            this.pack = pack;
            this.parent = parent;
            this.nameDisplayCache = cacheName(minecraft, pack.getTitle());
            this.descriptionDisplayCache = cacheDescription(minecraft, pack.getExtendedDescription());
            this.incompatibleNameDisplayCache = cacheName(minecraft, TransferableSelectionList.INCOMPATIBLE_TITLE);
            this.incompatibleDescriptionDisplayCache = cacheDescription(minecraft, pack.getCompatibility().getDescription());
        }

        private static FormattedCharSequence cacheName(Minecraft minecraft, Component name) {
            int i = minecraft.font.width(name);
            if (i > 157) {
                FormattedText formattedText = FormattedText.composite(
                    minecraft.font.substrByWidth(name, 157 - minecraft.font.width("...")), FormattedText.of("...")
                );
                return Language.getInstance().getVisualOrder(formattedText);
            } else {
                return name.getVisualOrderText();
            }
        }

        private static MultiLineLabel cacheDescription(Minecraft minecraft, Component text) {
            return MultiLineLabel.create(minecraft.font, text, 157, 2);
        }

        @Override
        public Component getNarration() {
            return Component.translatable("narrator.select", this.pack.getTitle());
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            PackCompatibility packCompatibility = this.pack.getCompatibility();
            if (!packCompatibility.isCompatible()) {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                GuiComponent.fill(poseStack, left - 1, top - 1, left + width - 9, top + height + 1, -8978432);
            }

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.pack.getIconTexture());
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            GuiComponent.blit(poseStack, left, top, 0.0F, 0.0F, 32, 32, 32, 32);
            FormattedCharSequence formattedCharSequence = this.nameDisplayCache;
            MultiLineLabel multiLineLabel = this.descriptionDisplayCache;
            if (this.showHoverOverlay() && (this.minecraft.options.touchscreen().get() || isMouseOver)) {
                RenderSystem.setShaderTexture(0, TransferableSelectionList.ICON_OVERLAY_LOCATION);
                GuiComponent.fill(poseStack, left, top, left + 32, top + 32, -1601138544);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                int i = mouseX - left;
                int j = mouseY - top;
                if (!this.pack.getCompatibility().isCompatible()) {
                    formattedCharSequence = this.incompatibleNameDisplayCache;
                    multiLineLabel = this.incompatibleDescriptionDisplayCache;
                }

                if (this.pack.canSelect()) {
                    if (i < 32) {
                        GuiComponent.blit(poseStack, left, top, 0.0F, 32.0F, 32, 32, 256, 256);
                    } else {
                        GuiComponent.blit(poseStack, left, top, 0.0F, 0.0F, 32, 32, 256, 256);
                    }
                } else {
                    if (this.pack.canUnselect()) {
                        if (i < 16) {
                            GuiComponent.blit(poseStack, left, top, 32.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(poseStack, left, top, 32.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }

                    if (this.pack.canMoveUp()) {
                        if (i < 32 && i > 16 && j < 16) {
                            GuiComponent.blit(poseStack, left, top, 96.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(poseStack, left, top, 96.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }

                    if (this.pack.canMoveDown()) {
                        if (i < 32 && i > 16 && j > 16) {
                            GuiComponent.blit(poseStack, left, top, 64.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(poseStack, left, top, 64.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }
                }
            }

            this.minecraft.font.drawShadow(poseStack, formattedCharSequence, left + 32 + 2, top + 1, 16777215);
            multiLineLabel.renderLeftAligned(poseStack, left + 32 + 2, top + 12, 10, 8421504);
        }

        private boolean showHoverOverlay() {
            return !this.pack.isFixedPosition() || !this.pack.isRequired();
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            double d = mouseX - this.parent.getRowLeft();
            double e = mouseY - this.parent.getRowTop(this.parent.children().indexOf(this));
            if (this.showHoverOverlay() && d <= 32.0) {
                if (this.pack.canSelect()) {
                    PackCompatibility packCompatibility = this.pack.getCompatibility();
                    if (packCompatibility.isCompatible()) {
                        this.pack.select();
                    } else {
                        Component component = packCompatibility.getConfirmation();
                        this.minecraft.setScreen(new ConfirmScreen(confirmed -> {
                            this.minecraft.setScreen(this.screen);
                            if (confirmed) {
                                this.pack.select();
                            }
                        }, TransferableSelectionList.INCOMPATIBLE_CONFIRM_TITLE, component));
                    }

                    return true;
                }

                if (d < 16.0 && this.pack.canUnselect()) {
                    this.pack.unselect();
                    return true;
                }

                if (d > 16.0 && e < 16.0 && this.pack.canMoveUp()) {
                    this.pack.moveUp();
                    return true;
                }

                if (d > 16.0 && e > 16.0 && this.pack.canMoveDown()) {
                    this.pack.moveDown();
                    return true;
                }
            }

            return false;
        }
    }
}

