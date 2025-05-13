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
    private ServerLinks links = ServerLinks.EMPTY;

    public ServerLinksDialogScreen(@Nullable Screen parent, ServerLinksDialog dialog) {
        super(parent, dialog);
    }

    protected void initDialog(ServerLinksDialog serverLinksDialog) {
        this.links = this.client.player.networkHandler.getServerLinks();
    }

    protected Stream<DialogButton> streamButtons(ServerLinksDialog serverLinksDialog) {
        return this.links.entries().stream().map(entry -> createButton(serverLinksDialog, entry));
    }

    private static DialogButton createButton(ServerLinksDialog dialog, ServerLinks.Entry entry) {
        return new DialogButton(new DialogButtonData(entry.getText(), dialog.buttonWidth()), Optional.of(new ClickEvent.OpenUrl(entry.link())));
    }
}

