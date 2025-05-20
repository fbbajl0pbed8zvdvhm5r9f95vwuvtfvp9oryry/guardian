package net.minecraft.client.gui.screen.dialog;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.type.MultiActionDialog;

@Environment(EnvType.CLIENT)
public class MultiActionDialogScreen extends ColumnsDialogScreen<MultiActionDialog> {
    public MultiActionDialogScreen(@Nullable Screen parent, MultiActionDialog dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected Stream<DialogButton> streamButtons(MultiActionDialog multiActionDialog, DialogNetworkAccess dialogNetworkAccess) {
        return multiActionDialog.actions().stream();
    }
}

