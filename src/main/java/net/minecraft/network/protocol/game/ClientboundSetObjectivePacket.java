package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ClientboundSetObjectivePacket implements Packet<ClientGamePacketListener> {
    private String objectiveName;
    private Component displayName;
    private ObjectiveCriteria.RenderType renderType;
    private int method;

    public ClientboundSetObjectivePacket() {
    }

    public ClientboundSetObjectivePacket(Objective objective, int method) {
        this.objectiveName = objective.getName();
        this.displayName = objective.getDisplayName();
        this.renderType = objective.getRenderType();
        this.method = method;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.objectiveName = friendlyByteBuf.readUtf(16);
        this.method = friendlyByteBuf.readByte();
        if (this.method == 0 || this.method == 2) {
            this.displayName = friendlyByteBuf.readComponent();
            this.renderType = friendlyByteBuf.readEnum(ObjectiveCriteria.RenderType.class);
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeUtf(this.objectiveName);
        buffer.writeByte(this.method);
        if (this.method == 0 || this.method == 2) {
            buffer.writeComponent(this.displayName);
            buffer.writeEnum(this.renderType);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAddObjective(this);
    }

    @Environment(EnvType.CLIENT)
    public String getObjectiveName() {
        return this.objectiveName;
    }

    @Environment(EnvType.CLIENT)
    public Component getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public int getMethod() {
        return this.method;
    }

    @Environment(EnvType.CLIENT)
    public ObjectiveCriteria.RenderType getRenderType() {
        return this.renderType;
    }
}

