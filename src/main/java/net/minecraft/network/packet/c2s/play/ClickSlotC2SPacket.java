package net.minecraft.network.packet.c2s.play;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.class_10938;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.screen.slot.SlotActionType;

public record ClickSlotC2SPacket(
    int syncId, int revision, short slot, byte button, SlotActionType actionType, Int2ObjectMap<class_10938> modifiedStacks, class_10938 stack
) implements Packet<ServerPlayPacketListener> {
    private static final int MAX_MODIFIED_STACKS = 128;
    private static final PacketCodec<RegistryByteBuf, Int2ObjectMap<class_10938>> STACK_MAP_CODEC = PacketCodecs.map(
        Int2ObjectOpenHashMap::new, PacketCodecs.SHORT.xmap(Short::intValue, Integer::shortValue), class_10938.field_58177, 128
    );
    public static final PacketCodec<RegistryByteBuf, ClickSlotC2SPacket> CODEC = PacketCodec.tuple(
        PacketCodecs.SYNC_ID,
        ClickSlotC2SPacket::syncId,
        PacketCodecs.VAR_INT,
        ClickSlotC2SPacket::revision,
        PacketCodecs.SHORT,
        ClickSlotC2SPacket::slot,
        PacketCodecs.BYTE,
        ClickSlotC2SPacket::button,
        SlotActionType.field_58134,
        ClickSlotC2SPacket::actionType,
        STACK_MAP_CODEC,
        ClickSlotC2SPacket::modifiedStacks,
        class_10938.field_58177,
        ClickSlotC2SPacket::stack,
        ClickSlotC2SPacket::new
    );

    public ClickSlotC2SPacket {
        modifiedStacks = Int2ObjectMaps.unmodifiable(modifiedStacks);
    }

    @Override
    public PacketType<ClickSlotC2SPacket> getPacketType() {
        return PlayPackets.CONTAINER_CLICK;
    }

    public void apply(ServerPlayPacketListener serverPlayPacketListener) {
        serverPlayPacketListener.onClickSlot(this);
    }
}

