package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

public class ServerboundContainerClickPacket implements Packet<ServerGamePacketListener> {
    private static final int MAX_SLOT_COUNT = 128;
    /**
     * The id of the window which was clicked. 0 for player inventory.
     */
    private final int containerId;
    private final int stateId;
    /**
     * Id of the clicked slot
     */
    private final int slotNum;
    /**
     * Button used
     */
    private final int buttonNum;
    /**
     * Inventory operation mode
     */
    private final ClickType clickType;
    private final ItemStack carriedItem;
    private final Int2ObjectMap<ItemStack> changedSlots;

    public ServerboundContainerClickPacket(
        int containerId, int stateId, int slotNum, int buttonNum, ClickType clickType, ItemStack carriedItem, Int2ObjectMap<ItemStack> changedSlots
    ) {
        this.containerId = containerId;
        this.stateId = stateId;
        this.slotNum = slotNum;
        this.buttonNum = buttonNum;
        this.clickType = clickType;
        this.carriedItem = carriedItem;
        this.changedSlots = Int2ObjectMaps.unmodifiable(changedSlots);
    }

    public ServerboundContainerClickPacket(FriendlyByteBuf buffer) {
        this.containerId = buffer.readByte();
        this.stateId = buffer.readVarInt();
        this.slotNum = buffer.readShort();
        this.buttonNum = buffer.readByte();
        this.clickType = buffer.readEnum(ClickType.class);
        IntFunction<Int2ObjectOpenHashMap<ItemStack>> intFunction = FriendlyByteBuf.limitValue(Int2ObjectOpenHashMap::new, 128);
        this.changedSlots = Int2ObjectMaps.unmodifiable(
            buffer.readMap(intFunction, friendlyByteBuf -> Integer.valueOf(friendlyByteBuf.readShort()), FriendlyByteBuf::readItem)
        );
        this.carriedItem = buffer.readItem();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeByte(this.containerId);
        buffer.writeVarInt(this.stateId);
        buffer.writeShort(this.slotNum);
        buffer.writeByte(this.buttonNum);
        buffer.writeEnum(this.clickType);
        buffer.writeMap(this.changedSlots, FriendlyByteBuf::writeShort, FriendlyByteBuf::writeItem);
        buffer.writeItem(this.carriedItem);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleContainerClick(this);
    }

    public int getContainerId() {
        return this.containerId;
    }

    public int getSlotNum() {
        return this.slotNum;
    }

    public int getButtonNum() {
        return this.buttonNum;
    }

    public ItemStack getCarriedItem() {
        return this.carriedItem;
    }

    public Int2ObjectMap<ItemStack> getChangedSlots() {
        return this.changedSlots;
    }

    public ClickType getClickType() {
        return this.clickType;
    }

    public int getStateId() {
        return this.stateId;
    }
}

