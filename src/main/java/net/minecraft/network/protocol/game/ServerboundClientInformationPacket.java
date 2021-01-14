package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

public class ServerboundClientInformationPacket implements Packet<ServerGamePacketListener> {
    private String language;
    private int viewDistance;
    private ChatVisiblity chatVisibility;
    private boolean chatColors;
    private int modelCustomisation;
    private HumanoidArm mainHand;

    public ServerboundClientInformationPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundClientInformationPacket(String string, int i, ChatVisiblity chatVisiblity, boolean bl, int j, HumanoidArm humanoidArm) {
        this.language = string;
        this.viewDistance = i;
        this.chatVisibility = chatVisiblity;
        this.chatColors = bl;
        this.modelCustomisation = j;
        this.mainHand = humanoidArm;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.language = friendlyByteBuf.readUtf(16);
        this.viewDistance = friendlyByteBuf.readByte();
        this.chatVisibility = friendlyByteBuf.readEnum(ChatVisiblity.class);
        this.chatColors = friendlyByteBuf.readBoolean();
        this.modelCustomisation = friendlyByteBuf.readUnsignedByte();
        this.mainHand = friendlyByteBuf.readEnum(HumanoidArm.class);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeUtf(this.language);
        buffer.writeByte(this.viewDistance);
        buffer.writeEnum(this.chatVisibility);
        buffer.writeBoolean(this.chatColors);
        buffer.writeByte(this.modelCustomisation);
        buffer.writeEnum(this.mainHand);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleClientInformation(this);
    }

    public ChatVisiblity getChatVisibility() {
        return this.chatVisibility;
    }

    public boolean getChatColors() {
        return this.chatColors;
    }

    public int getModelCustomisation() {
        return this.modelCustomisation;
    }

    public HumanoidArm getMainHand() {
        return this.mainHand;
    }
}

