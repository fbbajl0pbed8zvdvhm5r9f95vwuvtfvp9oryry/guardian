package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.InputFormDialog;
import net.minecraft.server.dialog.MultiActionInputFormDialog;

@Environment(EnvType.CLIENT)
public class MultiActionInputFormDialogScreen extends DialogScreen<MultiActionInputFormDialog> {
    public static final int FOOTER_MARGIN = 5;

    public MultiActionInputFormDialogScreen(
        @Nullable Screen screen, MultiActionInputFormDialog multiActionInputFormDialog, DialogConnectionAccess dialogConnectionAccess
    ) {
        super(screen, multiActionInputFormDialog, dialogConnectionAccess);
    }

    protected void populateBodyElements(
        LinearLayout linearLayout, MultiActionInputFormDialog multiActionInputFormDialog, DialogConnectionAccess dialogConnectionAccess
    ) {
        super.populateBodyElements(linearLayout, multiActionInputFormDialog, dialogConnectionAccess);
        InputFormControlSet inputFormControlSet = new InputFormControlSet(this);

        for (InputFormDialog.Input input : multiActionInputFormDialog.inputs()) {
            inputFormControlSet.addInput(input, linearLayout::addChild);
        }

        List<Button> list = multiActionInputFormDialog.actions()
            .stream()
            .map(submitAction -> inputFormControlSet.createActionButton(submitAction, dialogConnectionAccess, this).build())
            .toList();
        linearLayout.addChild(packControlsIntoColumns(list, multiActionInputFormDialog.columns()));
    }

    protected void updateHeaderAndFooter(
        HeaderAndFooterLayout headerAndFooterLayout, MultiActionInputFormDialog multiActionInputFormDialog, DialogConnectionAccess dialogConnectionAccess
    ) {
        super.updateHeaderAndFooter(headerAndFooterLayout, multiActionInputFormDialog, dialogConnectionAccess);
        headerAndFooterLayout.setFooterHeight(5);
    }
}

