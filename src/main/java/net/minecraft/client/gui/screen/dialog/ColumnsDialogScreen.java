package net.minecraft.client.gui.screen.dialog;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.type.ColumnsDialog;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.ClickEvent;

@Environment(EnvType.CLIENT)
public abstract class ColumnsDialogScreen<T extends ColumnsDialog> extends DialogScreen<T> {
    public static final DialogButtonData CANCEL_BUTTON_DATA = new DialogButtonData(ScreenTexts.CANCEL, 200);
    public static final DialogButtonData BACK_BUTTON_DATA = new DialogButtonData(ScreenTexts.BACK, 200);

    public ColumnsDialogScreen(@Nullable Screen parent, T dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected void initBody(DirectionalLayoutWidget directionalLayoutWidget, T columnsDialog, DialogNetworkAccess dialogNetworkAccess) {
        super.initBody(directionalLayoutWidget, columnsDialog, dialogNetworkAccess);
        List<ButtonWidget> list = this.streamButtons(columnsDialog, dialogNetworkAccess).map(button -> this.createButtonWidget(button).build()).toList();
        directionalLayoutWidget.add(createGridWidget(list, columnsDialog.columns()));
    }

    protected abstract Stream<DialogButton> streamButtons(T dialog, DialogNetworkAccess networkAccess);

    protected DialogButton createFooterButton(T dialog) {
        Optional<ClickEvent> optional = dialog.onCancel();
        boolean bl = optional.isPresent();
        return new DialogButton(bl ? CANCEL_BUTTON_DATA : BACK_BUTTON_DATA, optional);
    }

    protected void initHeaderAndFooter(ThreePartsLayoutWidget threePartsLayoutWidget, T columnsDialog, DialogNetworkAccess dialogNetworkAccess) {
        super.initHeaderAndFooter(threePartsLayoutWidget, columnsDialog, dialogNetworkAccess);
        threePartsLayoutWidget.addFooter(this.createButtonWidget(this.createFooterButton(columnsDialog)).build());
    }
}

