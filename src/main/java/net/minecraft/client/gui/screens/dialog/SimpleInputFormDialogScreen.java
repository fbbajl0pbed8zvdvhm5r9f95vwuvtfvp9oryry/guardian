package net.minecraft.client.gui.screens.dialog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.InputFormDialog;
import net.minecraft.server.dialog.SimpleInputFormDialog;

@Environment(EnvType.CLIENT)
public class SimpleInputFormDialogScreen extends DialogScreen<SimpleInputFormDialog> {
    private InputFormControlSet inputSet;

    public SimpleInputFormDialogScreen(@Nullable Screen screen, SimpleInputFormDialog simpleInputFormDialog) {
        super(screen, simpleInputFormDialog);
    }

    protected void dialogInit(SimpleInputFormDialog simpleInputFormDialog) {
        this.inputSet = new InputFormControlSet(this.minecraft, this);
    }

    protected void populateBodyElements(LinearLayout linearLayout, SimpleInputFormDialog simpleInputFormDialog) {
        super.populateBodyElements(linearLayout, simpleInputFormDialog);

        for (InputFormDialog.Input input : simpleInputFormDialog.inputs()) {
            this.inputSet.addInput(input, linearLayout::addChild);
        }
    }

    protected void updateHeaderAndFooter(HeaderAndFooterLayout headerAndFooterLayout, SimpleInputFormDialog simpleInputFormDialog) {
        headerAndFooterLayout.addToFooter(this.inputSet.createActionButton(simpleInputFormDialog.action()).build());
    }
}

