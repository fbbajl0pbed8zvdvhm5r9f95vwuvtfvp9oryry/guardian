package net.minecraft.network.listener;

import net.minecraft.network.NetworkState;
import net.minecraft.text.Text;

public interface PacketListener {
    void onDisconnected(Text reason);

    void switchNetworkState(NetworkState from, NetworkState to);

    void tick();
}

