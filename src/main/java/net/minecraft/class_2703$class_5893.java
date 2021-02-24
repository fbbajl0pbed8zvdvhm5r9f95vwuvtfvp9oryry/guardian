package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

public enum class_2703$class_5893 {
    field_29136 {
        @Override
        protected PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf) {
            GameProfile gameProfile = new GameProfile(packetByteBuf.readUuid(), packetByteBuf.readString(16));
            PropertyMap propertyMap = gameProfile.getProperties();
            packetByteBuf.method_34065(packetByteBufx -> {
                String string = packetByteBufx.readString();
                String string2 = packetByteBufx.readString();
                if (packetByteBufx.readBoolean()) {
                    String string3 = packetByteBufx.readString();
                    propertyMap.put(string, new Property(string, string2, string3));
                } else {
                    propertyMap.put(string, new Property(string, string2));
                }
            });
            GameMode gameMode = GameMode.byId(packetByteBuf.readVarInt());
            int i = packetByteBuf.readVarInt();
            Text text = PlayerListS2CPacket.method_34147(packetByteBuf);
            return new PlayerListS2CPacket.Entry(gameProfile, i, gameMode, text);
        }

        @Override
        protected void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry) {
            packetByteBuf.writeUuid(entry.getProfile().getId());
            packetByteBuf.writeString(entry.getProfile().getName());
            packetByteBuf.method_34062(entry.getProfile().getProperties().values(), (packetByteBufx, property) -> {
                packetByteBufx.writeString(property.getName());
                packetByteBufx.writeString(property.getValue());
                if (property.hasSignature()) {
                    packetByteBufx.writeBoolean(true);
                    packetByteBufx.writeString(property.getSignature());
                } else {
                    packetByteBufx.writeBoolean(false);
                }
            });
            packetByteBuf.writeVarInt(entry.getGameMode().getId());
            packetByteBuf.writeVarInt(entry.getLatency());
            PlayerListS2CPacket.method_34146(packetByteBuf, entry.getDisplayName());
        }
    },
    field_29137 {
        @Override
        protected PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf) {
            GameProfile gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
            GameMode gameMode = GameMode.byId(packetByteBuf.readVarInt());
            return new PlayerListS2CPacket.Entry(gameProfile, 0, gameMode, null);
        }

        @Override
        protected void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry) {
            packetByteBuf.writeUuid(entry.getProfile().getId());
            packetByteBuf.writeVarInt(entry.getGameMode().getId());
        }
    },
    field_29138 {
        @Override
        protected PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf) {
            GameProfile gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
            int i = packetByteBuf.readVarInt();
            return new PlayerListS2CPacket.Entry(gameProfile, i, null, null);
        }

        @Override
        protected void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry) {
            packetByteBuf.writeUuid(entry.getProfile().getId());
            packetByteBuf.writeVarInt(entry.getLatency());
        }
    },
    field_29139 {
        @Override
        protected PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf) {
            GameProfile gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
            Text text = PlayerListS2CPacket.method_34147(packetByteBuf);
            return new PlayerListS2CPacket.Entry(gameProfile, 0, null, text);
        }

        @Override
        protected void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry) {
            packetByteBuf.writeUuid(entry.getProfile().getId());
            PlayerListS2CPacket.method_34146(packetByteBuf, entry.getDisplayName());
        }
    },
    field_29140 {
        @Override
        protected PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf) {
            GameProfile gameProfile = new GameProfile(packetByteBuf.readUuid(), null);
            return new PlayerListS2CPacket.Entry(gameProfile, 0, null, null);
        }

        @Override
        protected void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry) {
            packetByteBuf.writeUuid(entry.getProfile().getId());
        }
    };

    class_2703$class_5893() {
    }

    protected abstract PlayerListS2CPacket.Entry method_34150(PacketByteBuf packetByteBuf);

    protected abstract void method_34151(PacketByteBuf packetByteBuf, PlayerListS2CPacket.Entry entry);
}

