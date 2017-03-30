package net.minecraft.client.gui.chat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class OverlayChatListener implements ChatListener {
    private final Minecraft minecraft;

    public OverlayChatListener(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void handle(MessageType messageType, Text text) {
        this.minecraft.gui.setOverlayMessage(text, false);
    }
}

