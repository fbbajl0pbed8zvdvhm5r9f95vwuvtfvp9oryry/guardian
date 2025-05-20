package net.minecraft.client.gui.screen.dialog;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.ScrollableLayoutWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.body.DialogBody;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.mutable.MutableObject;

@Environment(EnvType.CLIENT)
public abstract class DialogScreen<T extends Dialog> extends Screen {
    public static final Text CUSTOM_SCREEN_REJECTED_DISCONNECT_TEXT = Text.translatable("menu.custom_screen_info.disconnect");
    private static final int field_60758 = 20;
    private static final ButtonTextures WARNING_BUTTON_TEXTURES = new ButtonTextures(
        Identifier.ofVanilla("dialog/warning_button"),
        Identifier.ofVanilla("dialog/warning_button_disabled"),
        Identifier.ofVanilla("dialog/warning_button_highlighted")
    );
    private final T dialog;
    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);
    @Nullable
    private final Screen parent;
    @Nullable
    private ScrollableLayoutWidget contents;
    private ButtonWidget warningButton;
    private final DialogNetworkAccess networkAccess;

    public DialogScreen(@Nullable Screen parent, T dialog, DialogNetworkAccess networkAccess) {
        super(dialog.common().title());
        this.dialog = dialog;
        this.parent = parent;
        this.networkAccess = networkAccess;
    }

    @Override
    protected final void init() {
        super.init();
        this.warningButton = this.createWarningButton();
        this.warningButton.setNavigationOrder(-10);
        DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.vertical().spacing(10);
        directionalLayoutWidget.getMainPositioner().alignHorizontalCenter();
        this.initDialog(this.dialog, this.networkAccess);
        this.layout.addHeader(this.createHeader());

        for (DialogBody dialogBody : this.dialog.common().body()) {
            Widget widget = DialogBodyHandlers.createWidget(this, dialogBody);
            if (widget != null) {
                directionalLayoutWidget.add(widget);
            }
        }

        this.initBody(directionalLayoutWidget, this.dialog, this.networkAccess);
        this.contents = new ScrollableLayoutWidget(this.client, directionalLayoutWidget, this.layout.getContentHeight());
        this.layout.addBody(this.contents);
        this.initHeaderAndFooter(this.layout, this.dialog, this.networkAccess);
        this.layout.forEachChild(child -> {
            if (child != this.warningButton) {
                this.addDrawableChild(child);
            }
        });
        this.addDrawableChild(this.warningButton);
        this.refreshWidgetPositions();
    }

    protected void initDialog(T dialog, DialogNetworkAccess networkAccess) {
    }

    protected void initBody(DirectionalLayoutWidget bodyLayout, T dialog, DialogNetworkAccess networkAccess) {
    }

    protected void initHeaderAndFooter(ThreePartsLayoutWidget layout, T dialog, DialogNetworkAccess networkAccess) {
    }

    @Override
    protected void refreshWidgetPositions() {
        this.contents.setHeight(this.layout.getContentHeight());
        this.layout.refreshPositions();
        this.resetWarningButtonPosition();
    }

    protected Widget createHeader() {
        DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(10);
        directionalLayoutWidget.getMainPositioner().alignHorizontalCenter().alignVerticalCenter();
        directionalLayoutWidget.add(new TextWidget(this.title, this.textRenderer));
        directionalLayoutWidget.add(this.warningButton);
        return directionalLayoutWidget;
    }

    protected void resetWarningButtonPosition() {
        int i = this.warningButton.getX();
        int j = this.warningButton.getY();
        if (i < 0 || j < 0 || i > this.width - 20 || j > this.height - 20) {
            this.warningButton.setX(Math.max(0, this.width - 40));
            this.warningButton.setY(Math.min(5, this.height));
        }
    }

    private ButtonWidget createWarningButton() {
        TexturedButtonWidget texturedButtonWidget = new TexturedButtonWidget(
            0,
            0,
            20,
            20,
            WARNING_BUTTON_TEXTURES,
            button -> this.client.setScreen(DialogScreen.WarningScreen.create(this.client, this.networkAccess, this)),
            Text.translatable("menu.custom_screen_info.button_narration")
        );
        texturedButtonWidget.setTooltip(Tooltip.of(Text.translatable("menu.custom_screen_info.tooltip")));
        return texturedButtonWidget;
    }

    public static ButtonWidget.Builder createButtonWidget(DialogButtonData dialogButtonData, ButtonWidget.PressAction pressAction) {
        ButtonWidget.Builder builder = ButtonWidget.builder(dialogButtonData.label(), pressAction);
        builder.width(dialogButtonData.width());
        if (dialogButtonData.tooltip().isPresent()) {
            builder = builder.tooltip(Tooltip.of(dialogButtonData.tooltip().get()));
        }

        return builder;
    }

    protected ButtonWidget.Builder createButtonWidget(DialogButton dialogButton) {
        return createButtonWidget(dialogButton.buttonData(), button -> this.onButtonClick(dialogButton.onClick()));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return this.dialog.common().canCloseWithEscape();
    }

    @Override
    public void close() {
        this.onButtonClick(this.dialog.onCancel());
    }

    private void onButtonClick(Optional<ClickEvent> clickEvent) {
        clickEvent.ifPresent(this::handleClickEvent);
        if (this.client.currentScreen == this) {
            this.client.setScreen(this.parent);
        }
    }

    private void handleClickEvent(ClickEvent clickEvent) {
        switch (clickEvent) {
            case ClickEvent.RunCommand(String string):
                this.networkAccess.runClickEventCommand(CommandManager.stripLeadingSlash(string), this.parent);
                break;
            case ClickEvent.ShowDialog showDialog:
                this.networkAccess.showDialog(showDialog.dialog());
                break;
            case ClickEvent.Custom custom:
                this.networkAccess.sendCustomClickActionPacket(custom.id(), custom.payload());
                break;
            default:
                handleBasicClickEvent(clickEvent, this.client, this.parent);
        }
    }

    @Nullable
    public Screen getParentScreen() {
        return this.parent;
    }

    protected static Widget createGridWidget(List<? extends Widget> widgets, int columns) {
        GridWidget gridWidget = new GridWidget();
        gridWidget.getMainPositioner().alignHorizontalCenter();
        gridWidget.setColumnSpacing(2).setRowSpacing(2);
        int i = widgets.size();
        int j = i / columns;
        int k = j * columns;

        for (int l = 0; l < k; l++) {
            gridWidget.add(widgets.get(l), l / columns, l % columns);
        }

        if (i != k) {
            DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(2);
            directionalLayoutWidget.getMainPositioner().alignHorizontalCenter();

            for (int m = k; m < i; m++) {
                directionalLayoutWidget.add(widgets.get(m));
            }

            gridWidget.add(directionalLayoutWidget, j, 0, 1, columns);
        }

        return gridWidget;
    }

    @Environment(EnvType.CLIENT)
    public static class WarningScreen extends ConfirmScreen {
        private final MutableObject<DialogScreen<?>> dialogScreen;

        public static Screen create(MinecraftClient client, DialogNetworkAccess networkAccess, DialogScreen<?> dialogScreen) {
            return new DialogScreen.WarningScreen(client, networkAccess, new MutableObject<>(dialogScreen));
        }

        private WarningScreen(MinecraftClient client, DialogNetworkAccess networkAccess, MutableObject<DialogScreen<?>> dialogScreen) {
            super(
                disconnect -> {
                    if (disconnect) {
                        client.setScreen(null);
                        networkAccess.disconnect(DialogScreen.CUSTOM_SCREEN_REJECTED_DISCONNECT_TEXT);
                    } else {
                        client.setScreen(dialogScreen.getValue());
                    }
                },
                Text.translatable("menu.custom_screen_info.title"),
                Text.translatable("menu.custom_screen_info.contents"),
                ScreenTexts.returnToMenuOrDisconnect(client.isInSingleplayer()),
                ScreenTexts.BACK
            );
            this.dialogScreen = dialogScreen;
        }

        public DialogScreen<?> getDialogScreen() {
            return this.dialogScreen.getValue();
        }

        public void setDialogScreen(DialogScreen<?> dialogScreen) {
            this.dialogScreen.setValue(dialogScreen);
        }

        public void clearDialogScreen() {
            this.dialogScreen.setValue(null);
        }
    }
}

