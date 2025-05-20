package net.minecraft.client.gui.screen.dialog;

import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.ServerLinks;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface DialogNetworkAccess {
    void disconnect(Text reason);

    void runClickEventCommand(String command, @Nullable Screen screenAfterRun);

    void showDialog(RegistryEntry<Dialog> dialog);

    void sendCustomClickActionPacket(Identifier id, Optional<String> payload);

    ServerLinks getServerLinks();
}

