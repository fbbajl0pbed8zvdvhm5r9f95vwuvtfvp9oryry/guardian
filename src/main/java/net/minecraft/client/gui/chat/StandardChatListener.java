package net.minecraft.client.gui.chat;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class StandardChatListener implements ChatListener {
    private final Minecraft minecraft;

    public StandardChatListener(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    /**
     * Called whenever this listener receives a chat message, if this listener is registered to the given type in {@link net.minecraft.client.gui.GuiIngame#chatListeners chatListeners}
     */
    @Override
    public void handle(ChatType chatType, Component message, UUID sender) {
        if (chatType != ChatType.CHAT) {
            this.minecraft.gui.getChat().addMessage(message);
        } else {
            this.minecraft.gui.getChat().enqueueMessage(message);
        }
    }
}

