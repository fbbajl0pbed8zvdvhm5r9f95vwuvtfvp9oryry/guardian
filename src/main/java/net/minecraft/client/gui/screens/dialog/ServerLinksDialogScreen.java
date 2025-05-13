package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.ClickAction;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.ServerLinksDialog;

@Environment(EnvType.CLIENT)
public class ServerLinksDialogScreen extends ButtonListDialogScreen<ServerLinksDialog> {
    private ServerLinks links = ServerLinks.EMPTY;

    public ServerLinksDialogScreen(@Nullable Screen screen, ServerLinksDialog serverLinksDialog) {
        super(screen, serverLinksDialog);
    }

    protected void dialogInit(ServerLinksDialog serverLinksDialog) {
        this.links = this.minecraft.player.connection.serverLinks();
    }

    protected Stream<ClickAction> createListActions(ServerLinksDialog serverLinksDialog) {
        return this.links.entries().stream().map(entry -> createDialogClickAction(serverLinksDialog, entry));
    }

    private static ClickAction createDialogClickAction(ServerLinksDialog serverLinksDialog, ServerLinks.Entry entry) {
        return new ClickAction(new CommonButtonData(entry.displayName(), serverLinksDialog.buttonWidth()), Optional.of(new ClickEvent.OpenUrl(entry.link())));
    }
}

