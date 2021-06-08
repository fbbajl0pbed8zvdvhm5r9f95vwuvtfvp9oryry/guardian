package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

public class ServerboundClientInformationPacket implements Packet<ServerGamePacketListener> {
    public static final int MAX_LANGUAGE_LENGTH = 16;
    private final String language;
    private final int viewDistance;
    private final ChatVisiblity chatVisibility;
    private final boolean chatColors;
    private final int modelCustomisation;
    private final HumanoidArm mainHand;
    private final boolean textFilteringEnabled;

    public ServerboundClientInformationPacket(
        String language,
        int viewDistance,
        ChatVisiblity chatVisiblity,
        boolean chatColors,
        int modelCustomisation,
        HumanoidArm mainHand,
        boolean textFilteringEnabled
    ) {
        this.language = language;
        this.viewDistance = viewDistance;
        this.chatVisibility = chatVisiblity;
        this.chatColors = chatColors;
        this.modelCustomisation = modelCustomisation;
        this.mainHand = mainHand;
        this.textFilteringEnabled = textFilteringEnabled;
    }

    public ServerboundClientInformationPacket(FriendlyByteBuf buffer) {
        this.language = buffer.readUtf(16);
        this.viewDistance = buffer.readByte();
        this.chatVisibility = buffer.readEnum(ChatVisiblity.class);
        this.chatColors = buffer.readBoolean();
        this.modelCustomisation = buffer.readUnsignedByte();
        this.mainHand = buffer.readEnum(HumanoidArm.class);
        this.textFilteringEnabled = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.language);
        buffer.writeByte(this.viewDistance);
        buffer.writeEnum(this.chatVisibility);
        buffer.writeBoolean(this.chatColors);
        buffer.writeByte(this.modelCustomisation);
        buffer.writeEnum(this.mainHand);
        buffer.writeBoolean(this.textFilteringEnabled);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleClientInformation(this);
    }

    public String getLanguage() {
        return this.language;
    }

    public int getViewDistance() {
        return this.viewDistance;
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

    public boolean isTextFilteringEnabled() {
        return this.textFilteringEnabled;
    }
}

