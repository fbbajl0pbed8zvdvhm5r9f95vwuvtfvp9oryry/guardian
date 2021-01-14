package net.minecraft.client.multiplayer;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class ServerData {
    public String name;
    public String ip;
    public Component status;
    public Component motd;
    public long ping;
    public int protocol = SharedConstants.getCurrentVersion().getProtocolVersion();
    public Component version = new TextComponent(SharedConstants.getCurrentVersion().getName());
    public boolean pinged;
    public List<Component> playerList = Collections.emptyList();
    private ServerData.ServerPackStatus packStatus = ServerData.ServerPackStatus.PROMPT;
    @Nullable
    private String iconB64;
    /**
     * True if the server is a LAN server
     */
    private boolean lan;

    public ServerData(String string, String string2, boolean bl) {
        this.name = string;
        this.ip = string2;
        this.lan = bl;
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

        return compoundTag;
    }

    public ServerData.ServerPackStatus getResourcePackStatus() {
        return this.packStatus;
    }

    public void setResourcePackStatus(ServerData.ServerPackStatus mode) {
        this.packStatus = mode;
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

        return serverData;
    }

    /**
     * Returns the base-64 encoded representation of the server's icon, or null if not available
     */
    @Nullable
    public String getIconB64() {
        return this.iconB64;
    }

    public void setIconB64(@Nullable String icon) {
        this.iconB64 = icon;
    }

    /**
     * Return true if the server is a LAN server
     */
    public boolean isLan() {
        return this.lan;
    }

    public void copyFrom(ServerData serverData) {
        this.ip = serverData.ip;
        this.name = serverData.name;
        this.setResourcePackStatus(serverData.getResourcePackStatus());
        this.iconB64 = serverData.iconB64;
        this.lan = serverData.lan;
    }

    @Environment(EnvType.CLIENT)
    public enum ServerPackStatus {
        ENABLED("enabled"),
        DISABLED("disabled"),
        PROMPT("prompt");

        private final Component name;

        ServerPackStatus(String string) {
            this.name = new TranslatableComponent("addServer.resourcePack." + string);
        }

        public Component getName() {
            return this.name;
        }
    }
}

