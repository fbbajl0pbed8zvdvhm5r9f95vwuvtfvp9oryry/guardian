package net.minecraft.server.network;

import net.minecraft.ReportedException;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.TheGame;

public abstract class ServerCommonPacketListenerImpl extends ServerLessCommonPacketListenerImpl {
    protected final TheGame theGame;
    private volatile boolean suspendFlushingOnServerThread = false;

    public ServerCommonPacketListenerImpl(TheGame theGame, Connection connection, CommonListenerCookie commonListenerCookie) {
        super(connection, commonListenerCookie);
        this.theGame = theGame;
    }

    @Override
    public void onDisconnect(DisconnectionDetails disconnectionDetails) {
        if (this.isSingleplayerOwner()) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.theGame.server().halt(false);
        }
    }

    @Override
    public void onPacketError(Packet packet, Exception exception) throws ReportedException {
        super.onPacketError(packet, exception);
        this.theGame.server().reportPacketHandlingException(exception, packet.type());
    }

    @Override
    public void handleResourcePackResponse(ServerboundResourcePackPacket serverboundResourcePackPacket) {
        PacketUtils.ensureRunningOnSameThread(serverboundResourcePackPacket, this, this.theGame.eventLoop());
        if (serverboundResourcePackPacket.action() == ServerboundResourcePackPacket.Action.DECLINED && this.theGame.server().isResourcePackRequired()) {
            LOGGER.info("Disconnecting {} due to resource pack {} rejection", this.playerProfile().getName(), serverboundResourcePackPacket.id());
            this.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
        }
    }

    public void suspendFlushing() {
        this.suspendFlushingOnServerThread = true;
    }

    public void resumeFlushing() {
        this.suspendFlushingOnServerThread = false;
        this.connection.flushChannel();
    }

    @Override
    public void disconnect(DisconnectionDetails disconnectionDetails) {
        this.connection
            .send(
                new ClientboundDisconnectPacket(disconnectionDetails.reason()),
                PacketSendListener.thenRun(() -> this.connection.disconnect(disconnectionDetails))
            );
        this.connection.setReadOnly();
        this.theGame.eventLoop().executeBlocking(this.connection::handleDisconnection);
    }

    @Override
    protected boolean isSingleplayerOwner() {
        return this.theGame.server().isSingleplayerOwner(this.playerProfile());
    }

    @Override
    protected boolean shouldFLush() {
        return !this.suspendFlushingOnServerThread || !this.theGame.eventLoop().isSameThread();
    }
}

