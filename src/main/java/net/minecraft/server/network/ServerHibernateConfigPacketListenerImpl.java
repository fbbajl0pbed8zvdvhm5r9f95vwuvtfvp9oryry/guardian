package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.ClientInformation;
import org.slf4j.Logger;

public class ServerHibernateConfigPacketListenerImpl extends ServerLessCommonPacketListenerImpl implements ServerConfigurationPacketListener {
    private final Executor mainThreadExecutor;
    private final GameProfile gameProfile;
    private static final Logger LOGGER = LogUtils.getLogger();
    private ClientInformation clientInformation;

    public ServerHibernateConfigPacketListenerImpl(Connection connection, CommonListenerCookie commonListenerCookie, Executor executor) {
        super(connection, commonListenerCookie);
        this.mainThreadExecutor = executor;
        this.gameProfile = commonListenerCookie.gameProfile();
        this.clientInformation = commonListenerCookie.clientInformation();
    }

    @Override
    public void handleConfigurationFinished(ServerboundFinishConfigurationPacket serverboundFinishConfigurationPacket) {
        LOGGER.warn("Unexpected packet {}", serverboundFinishConfigurationPacket.type());
    }

    @Override
    public void handleSelectKnownPacks(ServerboundSelectKnownPacks serverboundSelectKnownPacks) {
    }

    @Override
    protected boolean shouldFLush() {
        return true;
    }

    @Override
    public void disconnect(DisconnectionDetails disconnectionDetails) {
        this.connection
            .send(
                new ClientboundDisconnectPacket(disconnectionDetails.reason()),
                PacketSendListener.thenRun(() -> this.connection.disconnect(disconnectionDetails))
            );
        this.connection.setReadOnly();
        CompletableFuture.runAsync(this.connection::handleDisconnection, this.mainThreadExecutor).join();
    }

    @Override
    protected boolean isSingleplayerOwner() {
        return false;
    }

    @Override
    protected GameProfile playerProfile() {
        return this.gameProfile;
    }

    @Override
    public void handleClientInformation(ServerboundClientInformationPacket serverboundClientInformationPacket) {
        this.clientInformation = serverboundClientInformationPacket.information();
    }

    @Override
    public void onDisconnect(DisconnectionDetails disconnectionDetails) {
        LOGGER.info("{} lost connection: {}", this.gameProfile, disconnectionDetails.reason().getString());
    }

    @Override
    public boolean isAcceptingMessages() {
        return false;
    }

    public ServerConfigurationPacketListenerImpl unfreeze(TheGame theGame) {
        return new ServerConfigurationPacketListenerImpl(theGame, this.connection, this.createCookie(this.clientInformation));
    }
}

