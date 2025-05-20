package net.minecraft.client.gui.screen.dialog;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.type.SimpleDialog;

@Environment(EnvType.CLIENT)
public class SimpleDialogScreen<T extends SimpleDialog> extends DialogScreen<T> {
    public SimpleDialogScreen(@Nullable Screen parent, T dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected void initHeaderAndFooter(ThreePartsLayoutWidget threePartsLayoutWidget, T simpleDialog, DialogNetworkAccess dialogNetworkAccess) {
        super.initHeaderAndFooter(threePartsLayoutWidget, simpleDialog, dialogNetworkAccess);
        DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(8);

        for (DialogButton dialogButton : simpleDialog.getButtons()) {
            directionalLayoutWidget.add(this.createButtonWidget(dialogButton).build());
        }

        threePartsLayoutWidget.addFooter(directionalLayoutWidget);
    }
}

