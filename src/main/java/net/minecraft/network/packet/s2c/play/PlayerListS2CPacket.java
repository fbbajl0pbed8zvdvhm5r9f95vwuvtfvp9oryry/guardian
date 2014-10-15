package net.minecraft.network.packet.s2c.play;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2578;
import net.minecraft.class_2579;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.GameMode;

public class PlayerListS2CPacket implements Packet {
    private class_2578 field_11635;
    private final List entries = Lists.newArrayList();

    public PlayerListS2CPacket() {
    }

    public PlayerListS2CPacket(class_2578 var1, ServerPlayerEntity... var2) {
        this.field_11635 = var1;

        for (ServerPlayerEntity var6 : var2) {
            this.entries.add(new class_2579(this, var6.getGameProfile(), var6.ping, var6.interactionManager.getGameMode(), var6.getDisplayName()));
        }
    }

    public PlayerListS2CPacket(class_2578 var1, Iterable var2) {
        this.field_11635 = var1;

        for (ServerPlayerEntity var4 : var2) {
            this.entries.add(new class_2579(this, var4.getGameProfile(), var4.ping, var4.interactionManager.getGameMode(), var4.getDisplayName()));
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_11635 = (class_2578)var1.readEnumConstant(class_2578.class);
        int var2 = var1.readVarInt();

        for (int var3 = 0; var3 < var2; var3++) {
            GameProfile var4 = null;
            int var5 = 0;
            GameMode var6 = null;
            Text var7 = null;
            switch (this.field_11635) {
                case ADD_PLAYER:
                    var4 = new GameProfile(var1.readUuid(), var1.readString(16));
                    int var8 = var1.readVarInt();
                    int var9 = 0;

                    for (; var9 < var8; var9++) {
                        String var10 = var1.readString(32767);
                        String var11 = var1.readString(32767);
                        if (var1.readBoolean()) {
                            var4.getProperties().put(var10, new Property(var10, var11, var1.readString(32767)));
                        } else {
                            var4.getProperties().put(var10, new Property(var10, var11));
                        }
                    }

                    var6 = GameMode.setGameModeWithId(var1.readVarInt());
                    var5 = var1.readVarInt();
                    if (var1.readBoolean()) {
                        var7 = var1.readText();
                    }
                    break;
                case UPDATE_GAME_MODE:
                    var4 = new GameProfile(var1.readUuid(), null);
                    var6 = GameMode.setGameModeWithId(var1.readVarInt());
                    break;
                case UPDATE_LATENCY:
                    var4 = new GameProfile(var1.readUuid(), null);
                    var5 = var1.readVarInt();
                    break;
                case UPDATE_DISPLAY_NAME:
                    var4 = new GameProfile(var1.readUuid(), null);
                    if (var1.readBoolean()) {
                        var7 = var1.readText();
                    }
                    break;
                case REMOVE_PLAYER:
                    var4 = new GameProfile(var1.readUuid(), null);
            }

            this.entries.add(new class_2579(this, var4, var5, var6, var7));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.field_11635);
        var1.writeVarInt(this.entries.size());

        for (class_2579 var3 : this.entries) {
            switch (this.field_11635) {
                case ADD_PLAYER:
                    var1.writeUUID(var3.method_10671().getId());
                    var1.writeString(var3.method_10671().getName());
                    var1.writeVarInt(var3.method_10671().getProperties().size());

                    for (Property var5 : var3.method_10671().getProperties().values()) {
                        var1.writeString(var5.getName());
                        var1.writeString(var5.getValue());
                        if (var5.hasSignature()) {
                            var1.writeBoolean(true);
                            var1.writeString(var5.getSignature());
                        } else {
                            var1.writeBoolean(false);
                        }
                    }

                    var1.writeVarInt(var3.method_10673().getGameModeId());
                    var1.writeVarInt(var3.method_10672());
                    if (var3.method_10674() == null) {
                        var1.writeBoolean(false);
                    } else {
                        var1.writeBoolean(true);
                        var1.writeText(var3.method_10674());
                    }
                    break;
                case UPDATE_GAME_MODE:
                    var1.writeUUID(var3.method_10671().getId());
                    var1.writeVarInt(var3.method_10673().getGameModeId());
                    break;
                case UPDATE_LATENCY:
                    var1.writeUUID(var3.method_10671().getId());
                    var1.writeVarInt(var3.method_10672());
                    break;
                case UPDATE_DISPLAY_NAME:
                    var1.writeUUID(var3.method_10671().getId());
                    if (var3.method_10674() == null) {
                        var1.writeBoolean(false);
                    } else {
                        var1.writeBoolean(true);
                        var1.writeText(var3.method_10674());
                    }
                    break;
                case REMOVE_PLAYER:
                    var1.writeUUID(var3.method_10671().getId());
            }
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerList(this);
    }

    @Environment(EnvType.CLIENT)
    public List getEntries() {
        return this.entries;
    }

    @Environment(EnvType.CLIENT)
    public class_2578 method_7833() {
        return this.field_11635;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("action", this.field_11635).add("entries", this.entries).toString();
    }
}

