package net.minecraft.client.gui.screen.dialog;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.dialog.type.InputFormDialog;
import net.minecraft.dialog.type.MultiActionInputFormDialog;

@Environment(EnvType.CLIENT)
public class MultiActionInputFormDialogScreen extends DialogScreen<MultiActionInputFormDialog> {
    public static final int FOOTER_HEIGHT = 5;

    public MultiActionInputFormDialogScreen(@Nullable Screen parent, MultiActionInputFormDialog dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected void initBody(
        DirectionalLayoutWidget directionalLayoutWidget, MultiActionInputFormDialog multiActionInputFormDialog, DialogNetworkAccess dialogNetworkAccess
    ) {
        super.initBody(directionalLayoutWidget, multiActionInputFormDialog, dialogNetworkAccess);
        InputFormControls inputFormControls = new InputFormControls(this);

        for (InputFormDialog.DialogInput dialogInput : multiActionInputFormDialog.inputs()) {
            inputFormControls.addInput(dialogInput, directionalLayoutWidget::add);
        }

        List<ButtonWidget> list = multiActionInputFormDialog.actions()
            .stream()
            .map(action -> inputFormControls.createButtonWidget(action, dialogNetworkAccess, this).build())
            .toList();
        directionalLayoutWidget.add(createGridWidget(list, multiActionInputFormDialog.columns()));
    }

    protected void initHeaderAndFooter(
        ThreePartsLayoutWidget threePartsLayoutWidget, MultiActionInputFormDialog multiActionInputFormDialog, DialogNetworkAccess dialogNetworkAccess
    ) {
        super.initHeaderAndFooter(threePartsLayoutWidget, multiActionInputFormDialog, dialogNetworkAccess);
        threePartsLayoutWidget.setFooterHeight(5);
    }
}

