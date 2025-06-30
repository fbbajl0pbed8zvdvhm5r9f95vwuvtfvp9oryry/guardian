package net.minecraft.network.protocol.game;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public record ClientboundMapItemDataPacket(
    MapId mapId, byte scale, boolean locked, Optional<List<MapDecoration>> decorations, Optional<MapItemSavedData.MapPatch> colorPatch
) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMapItemDataPacket> STREAM_CODEC = StreamCodec.composite(
        MapId.STREAM_CODEC,
        ClientboundMapItemDataPacket::mapId,
        ByteBufCodecs.BYTE,
        ClientboundMapItemDataPacket::scale,
        ByteBufCodecs.BOOL,
        ClientboundMapItemDataPacket::locked,
        MapDecoration.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::optional),
        ClientboundMapItemDataPacket::decorations,
        MapItemSavedData.MapPatch.STREAM_CODEC,
        ClientboundMapItemDataPacket::colorPatch,
        ClientboundMapItemDataPacket::new
    );

    public ClientboundMapItemDataPacket(
        MapId mapId, byte b, boolean bl, @Nullable Collection<MapDecoration> collection, @Nullable MapItemSavedData.MapPatch mapPatch
    ) {
        this(mapId, b, bl, collection != null ? Optional.of(List.copyOf(collection)) : Optional.empty(), Optional.ofNullable(mapPatch));
    }

    public ClientboundMapItemDataPacket(
        MapId mapId, byte scale, boolean locked, Optional<List<MapDecoration>> decorations, Optional<MapItemSavedData.MapPatch> colorPatch
    ) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        // java.lang.OutOfMemoryError: Java heap space
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.ensureCapacity
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.putInternal
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.put
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.setCurrentVar
        //   at org.jetbrains.java.decompiler.util.collections.SFormsFastMapDirect.setCurrentVar
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SSAUConstructorSparseEx.initParameter
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SFormsConstructor.createFirstMap
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SFormsConstructor.splitVariables
        //   at org.jetbrains.java.decompiler.modules.decompiler.sforms.SSAUConstructorSparseEx.splitVariables
        //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.StackVarsProcessor.simplifyStackVars
        //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava
        //
        // Bytecode:
        // 00: aload 0
        // 01: invokespecial java/lang/Record.<init> ()V
        // 04: aload 0
        // 05: aload 1
        // 06: putfield net/minecraft/network/protocol/game/ClientboundMapItemDataPacket.mapId Lnet/minecraft/world/level/saveddata/maps/MapId;
        // 09: aload 0
        // 0a: iload 2
        // 0b: putfield net/minecraft/network/protocol/game/ClientboundMapItemDataPacket.scale B
        // 0e: aload 0
        // 0f: iload 3
        // 10: putfield net/minecraft/network/protocol/game/ClientboundMapItemDataPacket.locked Z
        // 13: aload 0
        // 14: aload 4
        // 16: putfield net/minecraft/network/protocol/game/ClientboundMapItemDataPacket.decorations Ljava/util/Optional;
        // 19: aload 0
        // 1a: aload 5
        // 1c: putfield net/minecraft/network/protocol/game/ClientboundMapItemDataPacket.colorPatch Ljava/util/Optional;
        // 1f: return
    }

    @Override
    public PacketType<ClientboundMapItemDataPacket> type() {
        return GamePacketTypes.CLIENTBOUND_MAP_ITEM_DATA;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleMapItemData(this);
    }

    public void applyToMap(MapItemSavedData mapItemSavedData) {
        this.decorations.ifPresent(mapItemSavedData::addClientSideDecorations);
        this.colorPatch.ifPresent(mapPatch -> mapPatch.applyToMap(mapItemSavedData));
    }
}

