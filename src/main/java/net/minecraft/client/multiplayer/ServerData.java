package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerData {
    private static final Logger LOGGER = LogUtils.getLogger();
    public String name;
    public String ip;
    public Component status;
    public Component motd;
    @Nullable
    public ServerStatus.Players players;
    public long ping;
    public int protocol = SharedConstants.getCurrentVersion().getProtocolVersion();
    public Component version = Component.literal(SharedConstants.getCurrentVersion().getName());
    public boolean pinged;
    public List<Component> playerList = Collections.emptyList();
    private ServerData.ServerPackStatus packStatus = ServerData.ServerPackStatus.PROMPT;
    @Nullable
    private byte[] iconBytes;
    /**
     * True if the server is a LAN server
     */
    private boolean lan;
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
        if (this.iconBytes != null) {
            compoundTag.putString("icon", Base64.getEncoder().encodeToString(this.iconBytes));
        }

        if (this.packStatus == ServerData.ServerPackStatus.ENABLED) {
            compoundTag.putBoolean("acceptTextures", true);
        } else if (this.packStatus == ServerData.ServerPackStatus.DISABLED) {
            compoundTag.putBoolean("acceptTextures", false);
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
            try {
                serverData.setIconBytes(Base64.getDecoder().decode(nbtCompound.getString("icon")));
            } catch (IllegalArgumentException illegalArgumentException) {
                LOGGER.warn("Malformed base64 server icon", illegalArgumentException);
            }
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

        return serverData;
    }

    @Nullable
    public byte[] getIconBytes() {
        return this.iconBytes;
    }

    public void setIconBytes(@Nullable byte[] iconBytes) {
        this.iconBytes = iconBytes;
    }

    /**
     * Returns {@code true} if the server is a LAN server.
     */
    public boolean isLan() {
        return this.lan;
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
        this.iconBytes = other.iconBytes;
    }

    public void copyFrom(ServerData serverData) {
        this.copyNameIconFrom(serverData);
        this.setResourcePackStatus(serverData.getResourcePackStatus());
        this.lan = serverData.lan;
        this.enforcesSecureChat = serverData.enforcesSecureChat;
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

