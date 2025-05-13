package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.body.DialogBodyHandlers;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.dialog.ClickAction;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.body.DialogBody;

@Environment(EnvType.CLIENT)
public abstract class DialogScreen<T extends Dialog> extends Screen {
    public static final Component DISCONNECT = Component.translatable("menu.custom_screen_info.disconnect");
    private static final int WARNING_BUTTON_SIZE = 20;
    private static final WidgetSprites WARNING_BUTTON_SPRITES = new WidgetSprites(
        ResourceLocation.withDefaultNamespace("dialog/warning_button"),
        ResourceLocation.withDefaultNamespace("dialog/warning_button_disabled"),
        ResourceLocation.withDefaultNamespace("dialog/warning_button_highlighted")
    );
    private final T dialog;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    @Nullable
    private final Screen previousScreen;
    @Nullable
    private ScrollableLayout bodyScroll;
    private Button warningButton;

    public DialogScreen(@Nullable Screen screen, T dialog) {
        super(dialog.common().title());
        this.dialog = dialog;
        this.previousScreen = screen;
    }

    @Override
    protected final void init() {
        super.init();
        this.warningButton = this.createWarningButton();
        this.warningButton.setTabOrderGroup(-10);
        LinearLayout linearLayout = LinearLayout.vertical().spacing(10);
        linearLayout.defaultCellSetting().alignHorizontallyCenter();
        this.dialogInit(this.dialog);
        this.layout.addToHeader(this.createTitleWithWarningButton());

        for (DialogBody dialogBody : this.dialog.common().body()) {
            LayoutElement layoutElement = DialogBodyHandlers.createBodyElement(this, dialogBody);
            if (layoutElement != null) {
                linearLayout.addChild(layoutElement);
            }
        }

        this.populateBodyElements(linearLayout, this.dialog);
        this.bodyScroll = new ScrollableLayout(this.minecraft, linearLayout, this.layout.getContentHeight());
        this.layout.addToContents(this.bodyScroll);
        this.updateHeaderAndFooter(this.layout, this.dialog);
        this.layout.visitWidgets(abstractWidget -> {
            if (abstractWidget != this.warningButton) {
                this.addRenderableWidget(abstractWidget);
            }
        });
        this.addRenderableWidget(this.warningButton);
        this.repositionElements();
    }

    protected void dialogInit(T dialog) {
    }

    protected void populateBodyElements(LinearLayout linearLayout, T dialog) {
    }

    protected void updateHeaderAndFooter(HeaderAndFooterLayout headerAndFooterLayout, T dialog) {
    }

    @Override
    protected void repositionElements() {
        this.bodyScroll.setMaxHeight(this.layout.getContentHeight());
        this.layout.arrangeElements();
        this.makeSureWarningButtonIsInBounds();
    }

    protected LayoutElement warningButton() {
        return this.warningButton;
    }

    protected LayoutElement createTitleWithWarningButton() {
        LinearLayout linearLayout = LinearLayout.horizontal().spacing(10);
        linearLayout.defaultCellSetting().alignHorizontallyCenter().alignVerticallyMiddle();
        linearLayout.addChild(new StringWidget(this.title, this.font));
        linearLayout.addChild(this.warningButton());
        return linearLayout;
    }

    protected void makeSureWarningButtonIsInBounds() {
        int i = this.warningButton.getX();
        int j = this.warningButton.getY();
        if (i < 0 || j < 0 || i > this.width - 20 || j > this.height - 20) {
            this.warningButton.setX(Math.max(0, this.width - 40));
            this.warningButton.setX(Math.min(5, this.height));
        }
    }

    private Button createWarningButton() {
        ImageButton imageButton = new ImageButton(
            0,
            0,
            20,
            20,
            WARNING_BUTTON_SPRITES,
            button -> this.minecraft
                .setScreen(
                    new ConfirmScreen(
                        bl -> {
                            if (bl) {
                                this.minecraft.setScreen(null);
                                this.minecraft.player.connection.getConnection().disconnect(DISCONNECT);
                            } else {
                                this.minecraft.setScreen(this);
                            }
                        },
                        Component.translatable("menu.custom_screen_info.title"),
                        Component.translatable("menu.custom_screen_info.contents"),
                        CommonComponents.disconnectButtonLabel(this.minecraft.isLocalServer()),
                        CommonComponents.GUI_BACK
                    )
                ),
            Component.translatable("menu.custom_screen_info.button_narration")
        );
        imageButton.setTooltip(Tooltip.create(Component.translatable("menu.custom_screen_info.tooltip")));
        return imageButton;
    }

    public static Button.Builder createDialogButton(CommonButtonData commonButtonData, Button.OnPress onPress) {
        Button.Builder builder = Button.builder(commonButtonData.label(), onPress);
        builder.width(commonButtonData.width());
        if (commonButtonData.tooltip().isPresent()) {
            builder = builder.tooltip(Tooltip.create(commonButtonData.tooltip().get()));
        }

        return builder;
    }

    protected Button.Builder createClickActionButton(ClickAction clickAction) {
        return createDialogButton(clickAction.buttonData(), button -> this.closeScreen(clickAction.onClick()));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return this.dialog.common().canCloseWithEscape();
    }

    @Override
    public void onClose() {
        this.closeScreen(this.dialog.onCancel());
    }

    private void closeScreen(Optional<ClickEvent> optional) {
        optional.ifPresent(clickEvent -> defaultHandleClickEvent(clickEvent, this.minecraft, this.previousScreen));
        if (this.minecraft.screen == this) {
            this.minecraft.setScreen(this.previousScreen);
        }
    }

    @Nullable
    public Screen previousScreen() {
        return this.previousScreen;
    }

    protected static LayoutElement packControlsIntoColumns(List<? extends LayoutElement> list, int i) {
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().alignHorizontallyCenter();
        gridLayout.columnSpacing(2).rowSpacing(2);
        int j = list.size();
        int k = j / i;
        int l = k * i;

        for (int m = 0; m < l; m++) {
            gridLayout.addChild(list.get(m), m / i, m % i);
        }

        if (j != l) {
            LinearLayout linearLayout = LinearLayout.horizontal().spacing(2);
            linearLayout.defaultCellSetting().alignHorizontallyCenter();

            for (int n = l; n < j; n++) {
                linearLayout.addChild(list.get(n));
            }

            gridLayout.addChild(linearLayout, k + 1, 0, 1, i);
        }

        return gridLayout;
    }
}

