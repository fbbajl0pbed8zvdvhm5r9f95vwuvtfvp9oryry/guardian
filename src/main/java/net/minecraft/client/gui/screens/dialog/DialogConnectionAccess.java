package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.Dialog;

@Environment(EnvType.CLIENT)
public interface DialogConnectionAccess {
    void disconnect(Component component);

    void runCommand(String string, @Nullable Screen screen);

    void openDialog(Holder<Dialog> holder);

    void sendCustomAction(ResourceLocation resourceLocation, Optional<String> optional);

    ServerLinks serverLinks();
}

