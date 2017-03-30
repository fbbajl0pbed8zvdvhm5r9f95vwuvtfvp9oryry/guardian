package net.minecraft.client.gui.chat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface ChatListener {
    void handle(MessageType messageType, Text text);
}

