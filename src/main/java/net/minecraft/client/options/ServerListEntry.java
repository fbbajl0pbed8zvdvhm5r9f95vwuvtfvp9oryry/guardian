package net.minecraft.client.options;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class ServerListEntry {
    public String name;
    public String ip;
    public String status;
    public String motd;
    public long ping;
    public int protocol = SharedConstants.m_66841122().getProtocolVersion();
    public String version = SharedConstants.m_66841122().getName();
    public boolean loaded;
    public String onlinePlayers;
    private ServerListEntry.ResourcePackStatus resourcePackStatus = ServerListEntry.ResourcePackStatus.PROMPT;
    private String icon;
    private boolean local;

    public ServerListEntry(String string, String string2, boolean bl) {
        this.name = string;
        this.ip = string2;
        this.local = bl;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("name", this.name);
        nbtCompound.putString("ip", this.ip);
        if (this.icon != null) {
            nbtCompound.putString("icon", this.icon);
        }

        if (this.resourcePackStatus == ServerListEntry.ResourcePackStatus.ENABLED) {
            nbtCompound.putBoolean("acceptTextures", true);
        } else if (this.resourcePackStatus == ServerListEntry.ResourcePackStatus.DISABLED) {
            nbtCompound.putBoolean("acceptTextures", false);
        }

        return nbtCompound;
    }

    public ServerListEntry.ResourcePackStatus getResourcePackStatus() {
        return this.resourcePackStatus;
    }

    public void setResourcePackStatus(ServerListEntry.ResourcePackStatus resourcePackStatus) {
        this.resourcePackStatus = resourcePackStatus;
    }

    public static ServerListEntry fromNbt(NbtCompound nbtCompound) {
        ServerListEntry serverListEntry = new ServerListEntry(nbtCompound.getString("name"), nbtCompound.getString("ip"), false);
        if (nbtCompound.contains("icon", 8)) {
            serverListEntry.setIcon(nbtCompound.getString("icon"));
        }

        if (nbtCompound.contains("acceptTextures", 1)) {
            if (nbtCompound.getBoolean("acceptTextures")) {
                serverListEntry.setResourcePackStatus(ServerListEntry.ResourcePackStatus.ENABLED);
            } else {
                serverListEntry.setResourcePackStatus(ServerListEntry.ResourcePackStatus.DISABLED);
            }
        } else {
            serverListEntry.setResourcePackStatus(ServerListEntry.ResourcePackStatus.PROMPT);
        }

        return serverListEntry;
    }

    @Nullable
    public String getIcon() {
        return this.icon;
    }

    public void setIcon(@Nullable String string) {
        this.icon = string;
    }

    public boolean isLocal() {
        return this.local;
    }

    public void set(ServerListEntry serverListEntry) {
        this.ip = serverListEntry.ip;
        this.name = serverListEntry.name;
        this.setResourcePackStatus(serverListEntry.getResourcePackStatus());
        this.icon = serverListEntry.icon;
        this.local = serverListEntry.local;
    }

    @Environment(EnvType.CLIENT)
    public enum ResourcePackStatus {
        ENABLED("enabled"),
        DISABLED("disabled"),
        PROMPT("prompt");

        private final Text message;

        ResourcePackStatus(String string) {
            this.message = new TranslatableText("addServer.resourcePack." + string);
        }

        public Text getMessage() {
            return this.message;
        }
    }
}

