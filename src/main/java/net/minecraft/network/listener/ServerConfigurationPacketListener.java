package net.minecraft.network.listener;

import net.minecraft.class_11752;
import net.minecraft.network.NetworkPhase;
import net.minecraft.network.packet.c2s.config.ReadyC2SPacket;
import net.minecraft.network.packet.c2s.config.SelectKnownPacksC2SPacket;

public interface ServerConfigurationPacketListener extends ServerCommonPacketListener {
    @Override
    default NetworkPhase getPhase() {
        return NetworkPhase.CONFIGURATION;
    }

    void onReady(ReadyC2SPacket packet);

    void onSelectKnownPacks(SelectKnownPacksC2SPacket packet);

    void method_73259(class_11752 record);
}

