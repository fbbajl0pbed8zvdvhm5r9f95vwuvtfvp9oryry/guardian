package net.minecraft.client.gui.screen.dialog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.dialog.type.InputFormDialog;
import net.minecraft.dialog.type.SimpleInputFormDialog;

@Environment(EnvType.CLIENT)
public class SimpleInputFormDialogScreen extends DialogScreen<SimpleInputFormDialog> {
    private InputFormControls controls;

    public SimpleInputFormDialogScreen(@Nullable Screen parent, SimpleInputFormDialog dialog) {
        super(parent, dialog);
    }

    protected void initDialog(SimpleInputFormDialog simpleInputFormDialog) {
        this.controls = new InputFormControls(this.client, this);
    }

    protected void initBody(DirectionalLayoutWidget directionalLayoutWidget, SimpleInputFormDialog simpleInputFormDialog) {
        super.initBody(directionalLayoutWidget, simpleInputFormDialog);

        for (InputFormDialog.DialogInput dialogInput : simpleInputFormDialog.inputs()) {
            this.controls.addInput(dialogInput, directionalLayoutWidget::add);
        }
    }

    protected void initHeaderAndFooter(ThreePartsLayoutWidget threePartsLayoutWidget, SimpleInputFormDialog simpleInputFormDialog) {
        threePartsLayoutWidget.addFooter(this.controls.createButtonWidget(simpleInputFormDialog.action()).build());
    }
}

