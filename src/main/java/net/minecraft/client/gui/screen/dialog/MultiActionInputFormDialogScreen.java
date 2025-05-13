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

    public MultiActionInputFormDialogScreen(@Nullable Screen parent, MultiActionInputFormDialog dialog) {
        super(parent, dialog);
    }

    protected void initBody(DirectionalLayoutWidget directionalLayoutWidget, MultiActionInputFormDialog multiActionInputFormDialog) {
        super.initBody(directionalLayoutWidget, multiActionInputFormDialog);
        InputFormControls inputFormControls = new InputFormControls(this.client, this);

        for (InputFormDialog.DialogInput dialogInput : multiActionInputFormDialog.inputs()) {
            inputFormControls.addInput(dialogInput, directionalLayoutWidget::add);
        }

        List<ButtonWidget> list = multiActionInputFormDialog.actions().stream().map(action -> inputFormControls.createButtonWidget(action).build()).toList();
        directionalLayoutWidget.add(createGridWidget(list, 2));
    }

    protected void initHeaderAndFooter(ThreePartsLayoutWidget threePartsLayoutWidget, MultiActionInputFormDialog multiActionInputFormDialog) {
        threePartsLayoutWidget.setFooterHeight(5);
    }
}

