package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.ParseException;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerData {
    private static final Logger LOGGER = LogUtils.getLogger();
    public String name;
    public String ip;
    public Component status;
    public Component motd;
    public long ping;
    public int protocol = SharedConstants.getCurrentVersion().getProtocolVersion();
    public Component version = Component.literal(SharedConstants.getCurrentVersion().getName());
    public boolean pinged;
    public List<Component> playerList = Collections.emptyList();
    private ServerData.ServerPackStatus packStatus = ServerData.ServerPackStatus.PROMPT;
    @Nullable
    private String iconB64;
    /**
     * True if the server is a LAN server
     */
    private boolean lan;
    @Nullable
    private ServerData.ChatPreview chatPreview;
    private boolean chatPreviewEnabled = true;
    private boolean enforcesSecureChat;

    public ServerData(String name, String ip, boolean lan) {
        this.name = name;
        this.ip = ip;
        this.lan = lan;
    }

    /**
     * Returns an NBTTagCompound with the server's name, IP and maybe acceptTextures.
     */
    public CompoundTag write() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("name", this.name);
        compoundTag.putString("ip", this.ip);
        if (this.iconB64 != null) {
            compoundTag.putString("icon", this.iconB64);
        }

        if (this.packStatus == ServerData.ServerPackStatus.ENABLED) {
            compoundTag.putBoolean("acceptTextures", true);
        } else if (this.packStatus == ServerData.ServerPackStatus.DISABLED) {
            compoundTag.putBoolean("acceptTextures", false);
        }

        if (this.chatPreview != null) {
            ServerData.ChatPreview.CODEC.encodeStart(NbtOps.INSTANCE, this.chatPreview).result().ifPresent(tag -> compoundTag.put("chatPreview", tag));
        }

        return compoundTag;
    }

    public ServerData.ServerPackStatus getResourcePackStatus() {
        return this.packStatus;
    }

    public void setResourcePackStatus(ServerData.ServerPackStatus packStatus) {
        this.packStatus = packStatus;
    }

    /**
     * Takes an NBTTagCompound with 'name' and 'ip' keys, returns a ServerData instance.
     */
    public static ServerData read(CompoundTag nbtCompound) {
        ServerData serverData = new ServerData(nbtCompound.getString("name"), nbtCompound.getString("ip"), false);
        if (nbtCompound.contains("icon", 8)) {
            serverData.setIconB64(nbtCompound.getString("icon"));
        }

        if (nbtCompound.contains("acceptTextures", 1)) {
            if (nbtCompound.getBoolean("acceptTextures")) {
                serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
            } else {
                serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
            }
        } else {
            serverData.setResourcePackStatus(ServerData.ServerPackStatus.PROMPT);
        }

        if (nbtCompound.contains("chatPreview", 10)) {
            ServerData.ChatPreview.CODEC
                .parse(NbtOps.INSTANCE, nbtCompound.getCompound("chatPreview"))
                .resultOrPartial(LOGGER::error)
                .ifPresent(chatPreview -> serverData.chatPreview = chatPreview);
        }

        return serverData;
    }

    /**
     * Returns the base-64 encoded representation of the server's icon, or null if not available
     */
    @Nullable
    public String getIconB64() {
        return this.iconB64;
    }

    public static String parseFavicon(String string) throws ParseException {
        if (string.startsWith("data:image/png;base64,")) {
            return string.substring("data:image/png;base64,".length());
        } else {
            throw new ParseException("Unknown format", 0);
        }
    }

    public void setIconB64(@Nullable String iconB64) {
        this.iconB64 = iconB64;
    }

    /**
     * Returns {@code true} if the server is a LAN server.
     */
    public boolean isLan() {
        return this.lan;
    }

    public void setPreviewsChat(boolean previewsChat) {
        if (previewsChat && this.chatPreview == null) {
            this.chatPreview = new ServerData.ChatPreview(false, false);
        } else if (!previewsChat && this.chatPreview != null) {
            this.chatPreview = null;
        }
    }

    @Nullable
    public ServerData.ChatPreview getChatPreview() {
        return this.chatPreview;
    }

    public void setChatPreviewEnabled(boolean chatPreviewEnabled) {
        this.chatPreviewEnabled = chatPreviewEnabled;
    }

    public boolean previewsChat() {
        return this.chatPreviewEnabled && this.chatPreview != null;
    }

    public void setEnforcesSecureChat(boolean enforcesSecureChat) {
        this.enforcesSecureChat = enforcesSecureChat;
    }

    public boolean enforcesSecureChat() {
        return this.enforcesSecureChat;
    }

    public void copyNameIconFrom(ServerData other) {
        this.ip = other.ip;
        this.name = other.name;
        this.iconB64 = other.iconB64;
    }

    public void copyFrom(ServerData serverData) {
        this.copyNameIconFrom(serverData);
        this.setResourcePackStatus(serverData.getResourcePackStatus());
        this.lan = serverData.lan;
        this.chatPreview = Util.mapNullable(serverData.chatPreview, ServerData.ChatPreview::copy);
        this.enforcesSecureChat = serverData.enforcesSecureChat;
    }

    @Environment(EnvType.CLIENT)
    public static class ChatPreview {
        public static final Codec<ServerData.ChatPreview> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.BOOL.optionalFieldOf("acknowledged", false).forGetter(chatPreview -> chatPreview.acknowledged),
                    Codec.BOOL.optionalFieldOf("toastShown", false).forGetter(chatPreview -> chatPreview.toastShown)
                )
                .apply(instance, ServerData.ChatPreview::new)
        );
        private boolean acknowledged;
        private boolean toastShown;

        ChatPreview(boolean acknowledged, boolean toastShown) {
            this.acknowledged = acknowledged;
            this.toastShown = toastShown;
        }

        public void acknowledge() {
            this.acknowledged = true;
        }

        public boolean showToast() {
            if (!this.toastShown) {
                this.toastShown = true;
                return true;
            } else {
                return false;
            }
        }

        public boolean isAcknowledged() {
            return this.acknowledged;
        }

        private ServerData.ChatPreview copy() {
            return new ServerData.ChatPreview(this.acknowledged, this.toastShown);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum ServerPackStatus {
        ENABLED("enabled"),
        DISABLED("disabled"),
        PROMPT("prompt");

        private final Component name;

        ServerPackStatus(String name) {
            this.name = Component.translatable("addServer.resourcePack." + name);
        }

        public Component getName() {
            return this.name;
        }
    }
}

