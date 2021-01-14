package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.trading.MerchantOffers;

public class ClientboundMerchantOffersPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private MerchantOffers offers;
    private int villagerLevel;
    private int villagerXp;
    private boolean showProgress;
    private boolean canRestock;

    public ClientboundMerchantOffersPacket() {
    }

    public ClientboundMerchantOffersPacket(int containerId, MerchantOffers offers, int villagerLevel, int villagerXp, boolean showProgress, boolean canRestock) {
        this.containerId = containerId;
        this.offers = offers;
        this.villagerLevel = villagerLevel;
        this.villagerXp = villagerXp;
        this.showProgress = showProgress;
        this.canRestock = canRestock;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readVarInt();
        this.offers = MerchantOffers.createFromStream(friendlyByteBuf);
        this.villagerLevel = friendlyByteBuf.readVarInt();
        this.villagerXp = friendlyByteBuf.readVarInt();
        this.showProgress = friendlyByteBuf.readBoolean();
        this.canRestock = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.containerId);
        this.offers.writeToStream(buffer);
        buffer.writeVarInt(this.villagerLevel);
        buffer.writeVarInt(this.villagerXp);
        buffer.writeBoolean(this.showProgress);
        buffer.writeBoolean(this.canRestock);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMerchantOffers(this);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Environment(EnvType.CLIENT)
    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Environment(EnvType.CLIENT)
    public int getVillagerLevel() {
        return this.villagerLevel;
    }

    @Environment(EnvType.CLIENT)
    public int getVillagerXp() {
        return this.villagerXp;
    }

    @Environment(EnvType.CLIENT)
    public boolean showProgress() {
        return this.showProgress;
    }

    @Environment(EnvType.CLIENT)
    public boolean canRestock() {
        return this.canRestock;
    }
}

