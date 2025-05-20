package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.dialog.ButtonListDialog;
import net.minecraft.server.dialog.ClickAction;
import net.minecraft.server.dialog.CommonButtonData;

@Environment(EnvType.CLIENT)
public abstract class ButtonListDialogScreen<T extends ButtonListDialog> extends DialogScreen<T> {
    public static final CommonButtonData DEFAULT_CANCEL_BUTTON_DATA = new CommonButtonData(CommonComponents.GUI_CANCEL, 200);
    public static final CommonButtonData DEFAULT_BACK_BUTTON_DATA = new CommonButtonData(CommonComponents.GUI_BACK, 200);

    public ButtonListDialogScreen(@Nullable Screen screen, T buttonListDialog, DialogConnectionAccess dialogConnectionAccess) {
        super(screen, buttonListDialog, dialogConnectionAccess);
    }

    protected void populateBodyElements(LinearLayout linearLayout, T buttonListDialog, DialogConnectionAccess dialogConnectionAccess) {
        super.populateBodyElements(linearLayout, buttonListDialog, dialogConnectionAccess);
        List<Button> list = this.createListActions(buttonListDialog, dialogConnectionAccess)
            .map(clickAction -> this.createClickActionButton(clickAction).build())
            .toList();
        linearLayout.addChild(packControlsIntoColumns(list, buttonListDialog.columns()));
    }

    protected abstract Stream<ClickAction> createListActions(T buttonListDialog, DialogConnectionAccess dialogConnectionAccess);

    protected ClickAction createCancelAction(T buttonListDialog) {
        Optional<ClickEvent> optional = buttonListDialog.onCancel();
        boolean bl = optional.isPresent();
        return new ClickAction(bl ? DEFAULT_CANCEL_BUTTON_DATA : DEFAULT_BACK_BUTTON_DATA, optional);
    }

    protected void updateHeaderAndFooter(HeaderAndFooterLayout headerAndFooterLayout, T buttonListDialog, DialogConnectionAccess dialogConnectionAccess) {
        super.updateHeaderAndFooter(headerAndFooterLayout, buttonListDialog, dialogConnectionAccess);
        headerAndFooterLayout.addToFooter(this.createClickActionButton(this.createCancelAction(buttonListDialog)).build());
    }
}

