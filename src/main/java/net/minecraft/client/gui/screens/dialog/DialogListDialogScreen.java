package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.ClickAction;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogListDialog;

@Environment(EnvType.CLIENT)
public class DialogListDialogScreen extends ButtonListDialogScreen<DialogListDialog> {
    public DialogListDialogScreen(@Nullable Screen screen, DialogListDialog dialogListDialog, DialogConnectionAccess dialogConnectionAccess) {
        super(screen, dialogListDialog, dialogConnectionAccess);
    }

    protected Stream<ClickAction> createListActions(DialogListDialog dialogListDialog, DialogConnectionAccess dialogConnectionAccess) {
        return dialogListDialog.dialogs().stream().map(holder -> createDialogClickAction(dialogListDialog, (Holder<Dialog>)holder));
    }

    private static ClickAction createDialogClickAction(DialogListDialog dialogListDialog, Holder<Dialog> holder) {
        return new ClickAction(
            new CommonButtonData(holder.value().common().computeExternalTitle(), dialogListDialog.buttonWidth()),
            Optional.of(new ClickEvent.ShowDialog(holder))
        );
    }
}

