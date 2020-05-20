package net.minecraft.client.gui.chat;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public interface ChatListener {
    void handle(ChatType var1, Component var2, UUID var3);
}

