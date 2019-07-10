package net.minecraft.network.handler;

import net.minecraft.network.Connection;
import net.minecraft.text.Text;

public interface PacketHandler {
    void onDisconnect(Text text);

    Connection getConnection();
}

