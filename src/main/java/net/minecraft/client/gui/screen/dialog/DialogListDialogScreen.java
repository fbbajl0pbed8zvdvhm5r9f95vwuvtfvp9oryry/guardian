package net.minecraft.client.gui.screen.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.dialog.type.DialogListDialog;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.ClickEvent;

@Environment(EnvType.CLIENT)
public class DialogListDialogScreen extends ColumnsDialogScreen<DialogListDialog> {
    public DialogListDialogScreen(@Nullable Screen parent, DialogListDialog dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected Stream<DialogButton> streamButtons(DialogListDialog dialogListDialog, DialogNetworkAccess dialogNetworkAccess) {
        return dialogListDialog.dialogs().stream().map(entry -> createButton(dialogListDialog, (RegistryEntry<Dialog>)entry));
    }

    private static DialogButton createButton(DialogListDialog dialog, RegistryEntry<Dialog> entry) {
        return new DialogButton(
            new DialogButtonData(entry.value().common().getExternalTitle(), dialog.buttonWidth()), Optional.of(new ClickEvent.ShowDialog(entry))
        );
    }
}

