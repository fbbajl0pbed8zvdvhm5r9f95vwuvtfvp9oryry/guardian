package net.minecraft.client.gui.screen.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.dialog.DialogButton;
import net.minecraft.dialog.DialogButtonData;
import net.minecraft.dialog.type.ServerLinksDialog;
import net.minecraft.server.ServerLinks;
import net.minecraft.text.ClickEvent;

@Environment(EnvType.CLIENT)
public class ServerLinksDialogScreen extends ColumnsDialogScreen<ServerLinksDialog> {
    public ServerLinksDialogScreen(@Nullable Screen parent, ServerLinksDialog dialog, DialogNetworkAccess networkAccess) {
        super(parent, dialog, networkAccess);
    }

    protected Stream<DialogButton> streamButtons(ServerLinksDialog serverLinksDialog, DialogNetworkAccess dialogNetworkAccess) {
        return dialogNetworkAccess.getServerLinks().entries().stream().map(entry -> createButton(serverLinksDialog, entry));
    }

    private static DialogButton createButton(ServerLinksDialog dialog, ServerLinks.Entry entry) {
        return new DialogButton(new DialogButtonData(entry.getText(), dialog.buttonWidth()), Optional.of(new ClickEvent.OpenUrl(entry.link())));
    }
}

