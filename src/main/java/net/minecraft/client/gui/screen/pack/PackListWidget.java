package net.minecraft.client.gui.screen.pack;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.Alignment;
import net.minecraft.client.font.MultilineText;
import net.minecraft.client.font.TextConsumer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.resource.ResourcePackCompatibility;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class PackListWidget extends AlwaysSelectedEntryListWidget<PackListWidget.Entry> {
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
    public boolean keyPressed(KeyInput input) {
        return this.getSelectedOrNull() != null ? this.getSelectedOrNull().keyPressed(input) : super.keyPressed(input);
    }

    public void set(Stream<ResourcePackOrganizer.Pack> packs, @Nullable ResourcePackOrganizer.AbstractPack focused) {
        this.clearEntries();
        Text text = Text.empty().append(this.title).formatted(Formatting.UNDERLINE, Formatting.BOLD);
        this.addEntry(new PackListWidget.HeaderEntry(this.client.textRenderer, text), (int)(9.0F * 1.5F));
        this.setSelected(null);
        packs.forEach(pack -> {
            PackListWidget.ResourcePackEntry resourcePackEntry = new PackListWidget.ResourcePackEntry(this.client, this, pack);
            this.addEntry(resourcePackEntry);
            if (focused != null && focused.getName().equals(pack.getName())) {
                this.screen.setFocused(this);
                this.setFocused(resourcePackEntry);
            }
        });
        this.refreshScroll();
    }

    @Environment(EnvType.CLIENT)
    public abstract class Entry extends AlwaysSelectedEntryListWidget.Entry<PackListWidget.Entry> {
        @Override
        public int getWidth() {
            return super.getWidth() - (PackListWidget.this.overflows() ? 6 : 0);
        }

        public abstract String getName();
    }

    @Environment(EnvType.CLIENT)
    public class HeaderEntry extends PackListWidget.Entry {
        private final TextRenderer textRenderer;
        private final Text text;

        public HeaderEntry(final TextRenderer textRenderer, final Text text) {
            this.textRenderer = textRenderer;
            this.text = text;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            context.drawCenteredTextWithShadow(this.textRenderer, this.text, this.getX() + this.getWidth() / 2, this.getContentMiddleY() - 9 / 2, Colors.WHITE);
        }

        @Override
        public Text getNarration() {
            return this.text;
        }

        @Override
        public String getName() {
            return "";
        }
    }

    @Environment(EnvType.CLIENT)
    public class ResourcePackEntry extends PackListWidget.Entry {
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

        public ResourcePackEntry(final MinecraftClient client, final PackListWidget widget, final ResourcePackOrganizer.Pack pack) {
            this.client = client;
            this.pack = pack;
            this.widget = widget;
            this.displayName = trimTextToWidth(client, pack.getDisplayName());
            this.description = createMultilineText(client, pack.getDecoratedDescription());
            this.incompatibleText = trimTextToWidth(client, PackListWidget.INCOMPATIBLE);
            this.compatibilityNotificationText = createMultilineText(client, pack.getCompatibility().getNotification());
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
            return MultilineText.create(client.textRenderer, 157, 2, Texts.withStyle(text, Style.EMPTY.withColor(Colors.GRAY)));
        }

        @Override
        public Text getNarration() {
            return Text.translatable("narrator.select", this.pack.getDisplayName());
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            ResourcePackCompatibility resourcePackCompatibility = this.pack.getCompatibility();
            if (!resourcePackCompatibility.isCompatible()) {
                int i = this.getContentX() - 1;
                int j = this.getContentY() - 1;
                int k = this.getContentRightEnd() + 1;
                int l = this.getContentBottomEnd() + 1;
                context.fill(i, j, k, l, -8978432);
            }

            context.drawTexture(RenderPipelines.GUI_TEXTURED, this.pack.getIconId(), this.getContentX(), this.getContentY(), 0.0F, 0.0F, 32, 32, 32, 32);
            OrderedText orderedText = this.displayName;
            MultilineText multilineText = this.description;
            if (this.isSelectable()
                && (this.client.options.getTouchscreen().getValue() || hovered || this.widget.getSelectedOrNull() == this && this.widget.isFocused())) {
                context.fill(this.getContentX(), this.getContentY(), this.getContentX() + 32, this.getContentY() + 32, -1601138544);
                int m = mouseX - this.getContentX();
                int n = mouseY - this.getContentY();
                if (!this.pack.getCompatibility().isCompatible()) {
                    orderedText = this.incompatibleText;
                    multilineText = this.compatibilityNotificationText;
                }

                if (this.pack.canBeEnabled()) {
                    if (m < 32) {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, PackListWidget.SELECT_HIGHLIGHTED_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                        );
                    } else {
                        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, PackListWidget.SELECT_TEXTURE, this.getContentX(), this.getContentY(), 32, 32);
                    }
                } else {
                    if (this.pack.canBeDisabled()) {
                        if (m < 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.UNSELECT_HIGHLIGHTED_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.UNSELECT_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                            );
                        }
                    }

                    if (this.pack.canMoveTowardStart()) {
                        if (m < 32 && m > 16 && n < 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_UP_HIGHLIGHTED_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_UP_TEXTURE, this.getContentX(), this.getContentY(), 32, 32);
                        }
                    }

                    if (this.pack.canMoveTowardEnd()) {
                        if (m < 32 && m > 16 && n > 16) {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_DOWN_HIGHLIGHTED_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                            );
                        } else {
                            context.drawGuiTexture(
                                RenderPipelines.GUI_TEXTURED, PackListWidget.MOVE_DOWN_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                            );
                        }
                    }
                }
            }

            TextConsumer textConsumer = context.getTextConsumer();
            context.drawTextWithShadow(this.client.textRenderer, orderedText, this.getContentX() + 32 + 2, this.getContentY() + 1, -1);
            multilineText.draw(Alignment.LEFT, this.getContentX() + 32 + 2, this.getContentY() + 12, 10, textConsumer);
        }

        @Override
        public String getName() {
            return this.pack.getName();
        }

        private boolean isSelectable() {
            return !this.pack.isPinned() || !this.pack.isAlwaysEnabled();
        }

        @Override
        public boolean keyPressed(KeyInput input) {
            if (input.isEnter()) {
                this.toggle();
                return true;
            }

            if (input.hasShift()) {
                if (input.isUp()) {
                    this.moveTowardStart();
                    return true;
                }

                if (input.isDown()) {
                    this.moveTowardEnd();
                    return true;
                }
            }

            return super.keyPressed(input);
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
        public boolean isClickable() {
            return PackListWidget.this.children().stream().anyMatch(entry -> entry.getName().equals(this.getName()));
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double d = click.x() - this.getX();
            double e = click.y() - this.getY();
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

            return super.mouseClicked(click, doubled);
        }
    }
}

