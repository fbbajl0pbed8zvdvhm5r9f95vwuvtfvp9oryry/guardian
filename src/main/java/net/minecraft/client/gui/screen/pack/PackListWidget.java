package net.minecraft.client.gui.screen.pack;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_521$class_11779;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.MultilineText;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.resource.ResourcePackCompatibility;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class PackListWidget extends AlwaysSelectedEntryListWidget<PackListWidget.class_11778> {
    static final Identifier SELECT_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("transferable_list/select_highlighted");
    static final Identifier SELECT_TEXTURE = Identifier.ofVanilla("transferable_list/select");
    static final Identifier UNSELECT_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("transferable_list/unselect_highlighted");
    static final Identifier UNSELECT_TEXTURE = Identifier.ofVanilla("transferable_list/unselect");
    static final Identifier MOVE_UP_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("transferable_list/move_up_highlighted");
    static final Identifier MOVE_UP_TEXTURE = Identifier.ofVanilla("transferable_list/move_up");
    static final Identifier MOVE_DOWN_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("transferable_list/move_down_highlighted");
    static final Identifier MOVE_DOWN_TEXTURE = Identifier.ofVanilla("transferable_list/move_down");
    static final Text INCOMPATIBLE = Text.translatable("pack.incompatible");
    static final Text INCOMPATIBLE_CONFIRM = Text.translatable("pack.incompatible.confirm.title");
    private static final int field_62180 = 2;
    private final Text title;
    final PackScreen screen;

    public PackListWidget(MinecraftClient client, PackScreen screen, int width, int height, Text title) {
        super(client, width, height, 33, 36);
        this.screen = screen;
        this.title = title;
        this.centerListVertically = false;
    }

    @Override
    public int getRowWidth() {
        return this.width - 4;
    }

    @Override
    protected int getScrollbarX() {
        return this.getRight() - 6;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.getSelectedOrNull() != null
            ? this.getSelectedOrNull().keyPressed(keyCode, scanCode, modifiers)
            : super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void method_73445(Stream<ResourcePackOrganizer.Pack> stream, @Nullable ResourcePackOrganizer.AbstractPack abstractPack) {
        this.clearEntries();
        Text text = Text.empty().append(this.title).formatted(Formatting.UNDERLINE, Formatting.BOLD);
        this.method_73370(new class_521$class_11779(this, this.client.textRenderer, text), (int)(9.0F * 1.5F));
        this.setSelected(null);
        stream.forEach(pack -> {
            PackListWidget.ResourcePackEntry resourcePackEntry = new PackListWidget.ResourcePackEntry(this.client, this, pack);
            this.addEntry(resourcePackEntry);
            if (abstractPack != null && abstractPack.getName().equals(pack.getName())) {
                this.screen.setFocused(this);
                this.setFocused(resourcePackEntry);
            }
        });
    }

    @Environment(EnvType.CLIENT)
    public class ResourcePackEntry extends PackListWidget.class_11778 {
        private static final int field_32403 = 157;
        private static final int field_32404 = 157;
        private static final String ELLIPSIS = "...";
        private final PackListWidget widget;
        protected final MinecraftClient client;
        private final ResourcePackOrganizer.Pack pack;
        private final OrderedText displayName;
        private final MultilineText description;
        private final OrderedText incompatibleText;
        private final MultilineText compatibilityNotificationText;

        public ResourcePackEntry(final MinecraftClient minecraftClient, final PackListWidget packListWidget2, final ResourcePackOrganizer.Pack pack) {
            this.client = minecraftClient;
            this.pack = pack;
            this.widget = packListWidget2;
            this.displayName = trimTextToWidth(minecraftClient, pack.getDisplayName());
            this.description = createMultilineText(minecraftClient, pack.getDecoratedDescription());
            this.incompatibleText = trimTextToWidth(minecraftClient, PackListWidget.INCOMPATIBLE);
            this.compatibilityNotificationText = createMultilineText(minecraftClient, pack.getCompatibility().getNotification());
        }

        private static OrderedText trimTextToWidth(MinecraftClient client, Text text) {
            int i = client.textRenderer.getWidth(text);
            if (i > 157) {
                StringVisitable stringVisitable = StringVisitable.concat(
                    client.textRenderer.trimToWidth(text, 157 - client.textRenderer.getWidth("...")), StringVisitable.plain("...")
                );
                return Language.getInstance().reorder(stringVisitable);
            } else {
                return text.asOrderedText();
            }
        }

        private static MultilineText createMultilineText(MinecraftClient client, Text text) {
            return MultilineText.create(client.textRenderer, 157, 2, text);
        }

        @Override
        public Text getNarration() {
            return Text.translatable("narrator.select", this.pack.getDisplayName());
        }

        @Override
        public void render(DrawContext context, int index, int y, boolean bl, float f) {
            ResourcePackCompatibility resourcePackCompatibility = this.pack.getCompatibility();
            if (!resourcePackCompatibility.isCompatible()) {
                int i = this.method_73380() - 1;
                int j = this.method_73382() - 1;
                int k = this.method_73389() + 1;
                int l = this.method_73386() + 1;
                context.fill(i, j, k, l, -8978432);
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, this.pack.getIconId(), this.method_73380(), this.method_73382(), 0.0F, 0.0F, 32, 32, 32, 32);
            OrderedText orderedText = this.displayName;
            MultilineText multilineText = this.description;
            if (this.isSelectable()
                && (this.client.options.getTouchscreen().getValue() || bl || this.widget.getSelectedOrNull() == this && this.widget.isFocused())) {
                context.fill(this.method_73380(), this.method_73382(), this.method_73380() + 32, this.method_73382() + 32, -1601138544);
                int m = index - this.method_73380();
                int n = y - this.method_73382();
                if (!this.pack.getCompatibility().isCompatible()) {
                    orderedText = this.incompatibleText;
                    multilineText = this.compatibilityNotificationText;
                }

                if (this.pack.canBeEnabled()) {
                    if (m < 32) {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, PackListWidget.SELECT_HIGHLIGHTED_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                        );
                    } else {
                        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, PackListWidget.SELECT_TEXTURE, this.method_73380(), this.method_73382(), 32, 32);
                    }
                } else {
                    if (this.pack.canBeDisabled()) {
                        if (m < 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.UNSELECT_HIGHLIGHTED_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.UNSELECT_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        }
                    }

                    if (this.pack.canMoveTowardStart()) {
                        if (m < 32 && m > 16 && n < 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_UP_HIGHLIGHTED_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_UP_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        }
                    }

                    if (this.pack.canMoveTowardEnd()) {
                        if (m < 32 && m > 16 && n > 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_DOWN_HIGHLIGHTED_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_DOWN_TEXTURE, this.method_73380(), this.method_73382(), 32, 32
                            );
                        }
                    }
                }
            }

            context.drawTextWithShadow(this.client.textRenderer, orderedText, this.method_73380() + 32 + 2, this.method_73382() + 1, -1);
            multilineText.method_73212(context, MultilineText.class_11735.LEFT, this.method_73380() + 32 + 2, this.method_73382() + 12, 10, true, -8355712);
        }

        @Override
        public String getName() {
            return this.pack.getName();
        }

        private boolean isSelectable() {
            return !this.pack.isPinned() || !this.pack.isAlwaysEnabled();
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            switch (keyCode) {
                case 32:
                case 257:
                    this.toggle();
                    return true;
                default:
                    if (Screen.hasShiftDown()) {
                        switch (keyCode) {
                            case 264:
                                this.moveTowardEnd();
                                return true;
                            case 265:
                                this.moveTowardStart();
                                return true;
                        }
                    }

                    return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }

        public void toggle() {
            if (this.pack.canBeEnabled()) {
                this.enable();
            } else if (this.pack.canBeDisabled()) {
                this.pack.disable();
            }
        }

        private void moveTowardStart() {
            if (this.pack.canMoveTowardStart()) {
                this.pack.moveTowardStart();
            }
        }

        private void moveTowardEnd() {
            if (this.pack.canMoveTowardEnd()) {
                this.pack.moveTowardEnd();
            }
        }

        private void enable() {
            if (this.pack.getCompatibility().isCompatible()) {
                this.pack.enable();
            } else {
                Text text = this.pack.getCompatibility().getConfirmMessage();
                this.client.setScreen(new ConfirmScreen(confirmed -> {
                    this.client.setScreen(this.widget.screen);
                    if (confirmed) {
                        this.pack.enable();
                    }
                }, PackListWidget.INCOMPATIBLE_CONFIRM, text));
            }
        }

        @Override
        public boolean method_72784() {
            return PackListWidget.this.children().stream().anyMatch(entry -> entry.getName().equals(this.getName()));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button, boolean doubleClick) {
            double d = mouseX - this.getX();
            double e = mouseY - this.getY();
            if (this.isSelectable() && d <= 32.0) {
                this.widget.screen.clearSelection();
                if (this.pack.canBeEnabled()) {
                    this.enable();
                    return true;
                }

                if (d < 16.0 && this.pack.canBeDisabled()) {
                    this.pack.disable();
                    return true;
                }

                if (d > 16.0 && e < 16.0 && this.pack.canMoveTowardStart()) {
                    this.pack.moveTowardStart();
                    return true;
                }

                if (d > 16.0 && e > 16.0 && this.pack.canMoveTowardEnd()) {
                    this.pack.moveTowardEnd();
                    return true;
                }
            }

            return super.mouseClicked(mouseX, mouseY, button, doubleClick);
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract class class_11778 extends AlwaysSelectedEntryListWidget.Entry<PackListWidget.class_11778> {
        @Override
        public int getWidth() {
            return super.getWidth() - (PackListWidget.this.overflows() ? 6 : 0);
        }

        public abstract String getName();
    }
}

