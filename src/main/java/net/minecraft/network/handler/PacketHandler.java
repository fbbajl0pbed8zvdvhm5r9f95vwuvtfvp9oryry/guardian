package net.minecraft.network.handler;

import net.minecraft.network.NetworkProtocol;
import net.minecraft.text.Text;

public interface PacketHandler {
    void onDisconnect(Text text);

    void changeProtocol(NetworkProtocol networkProtocol, NetworkProtocol networkProtocol2);

    void tick();
}

