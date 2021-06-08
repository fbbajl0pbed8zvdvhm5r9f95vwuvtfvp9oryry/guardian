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
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class TransferableSelectionList extends ObjectSelectionList<TransferableSelectionList.PackEntry> {
    static final ResourceLocation ICON_OVERLAY_LOCATION = new ResourceLocation("textures/gui/resource_packs.png");
    static final Component INCOMPATIBLE_TITLE = new TranslatableComponent("pack.incompatible");
    static final Component INCOMPATIBLE_CONFIRM_TITLE = new TranslatableComponent("pack.incompatible.confirm.title");
    private final Component title;

    public TransferableSelectionList(Minecraft minecraft, int i, int j, Component component) {
        super(minecraft, i, j, 32, j - 55 + 4, 36);
        this.title = component;
        this.centerListVertically = false;
        this.setRenderHeader(true, (int)(9.0F * 1.5F));
    }

    @Override
    protected void renderHeader(PoseStack matrixStack, int x, int y, Tesselator tessellator) {
        Component component = new TextComponent("").append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
        this.minecraft.font.draw(matrixStack, component, x + this.width / 2 - this.minecraft.font.width(component) / 2, Math.min(this.y0 + 3, y), 16777215);
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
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

        public PackEntry(Minecraft minecraft, TransferableSelectionList transferableSelectionList, Screen screen, PackSelectionModel.Entry entry) {
            this.minecraft = minecraft;
            this.screen = screen;
            this.pack = entry;
            this.parent = transferableSelectionList;
            this.nameDisplayCache = cacheName(minecraft, entry.getTitle());
            this.descriptionDisplayCache = cacheDescription(minecraft, entry.getExtendedDescription());
            this.incompatibleNameDisplayCache = cacheName(minecraft, TransferableSelectionList.INCOMPATIBLE_TITLE);
            this.incompatibleDescriptionDisplayCache = cacheDescription(minecraft, entry.getCompatibility().getDescription());
        }

        private static FormattedCharSequence cacheName(Minecraft minecraft, Component component) {
            int i = minecraft.font.width(component);
            if (i > 157) {
                FormattedText formattedText = FormattedText.composite(
                    minecraft.font.substrByWidth(component, 157 - minecraft.font.width("...")), FormattedText.of("...")
                );
                return Language.getInstance().getVisualOrder(formattedText);
            } else {
                return component.getVisualOrderText();
            }
        }

        private static MultiLineLabel cacheDescription(Minecraft minecraft, Component component) {
            return MultiLineLabel.create(minecraft.font, component, 157, 2);
        }

        @Override
        public Component getNarration() {
            return new TranslatableComponent("narrator.select", this.pack.getTitle());
        }

        @Override
        public void render(
            PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
        ) {
            PackCompatibility packCompatibility = this.pack.getCompatibility();
            if (!packCompatibility.isCompatible()) {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                GuiComponent.fill(matrixStack, left - 1, top - 1, left + width - 9, top + height + 1, -8978432);
            }

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.pack.getIconTexture());
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            GuiComponent.blit(matrixStack, left, top, 0.0F, 0.0F, 32, 32, 32, 32);
            FormattedCharSequence formattedCharSequence = this.nameDisplayCache;
            MultiLineLabel multiLineLabel = this.descriptionDisplayCache;
            if (this.showHoverOverlay() && (this.minecraft.options.touchscreen || isMouseOver)) {
                RenderSystem.setShaderTexture(0, TransferableSelectionList.ICON_OVERLAY_LOCATION);
                GuiComponent.fill(matrixStack, left, top, left + 32, top + 32, -1601138544);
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
                        GuiComponent.blit(matrixStack, left, top, 0.0F, 32.0F, 32, 32, 256, 256);
                    } else {
                        GuiComponent.blit(matrixStack, left, top, 0.0F, 0.0F, 32, 32, 256, 256);
                    }
                } else {
                    if (this.pack.canUnselect()) {
                        if (i < 16) {
                            GuiComponent.blit(matrixStack, left, top, 32.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(matrixStack, left, top, 32.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }

                    if (this.pack.canMoveUp()) {
                        if (i < 32 && i > 16 && j < 16) {
                            GuiComponent.blit(matrixStack, left, top, 96.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(matrixStack, left, top, 96.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }

                    if (this.pack.canMoveDown()) {
                        if (i < 32 && i > 16 && j > 16) {
                            GuiComponent.blit(matrixStack, left, top, 64.0F, 32.0F, 32, 32, 256, 256);
                        } else {
                            GuiComponent.blit(matrixStack, left, top, 64.0F, 0.0F, 32, 32, 256, 256);
                        }
                    }
                }
            }

            this.minecraft.font.drawShadow(matrixStack, formattedCharSequence, left + 32 + 2, top + 1, 16777215);
            multiLineLabel.renderLeftAligned(matrixStack, left + 32 + 2, top + 12, 10, 8421504);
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
                        this.minecraft.setScreen(new ConfirmScreen(bl -> {
                            this.minecraft.setScreen(this.screen);
                            if (bl) {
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

