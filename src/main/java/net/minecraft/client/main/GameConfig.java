package net.minecraft.client.main;

import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.DisplayData;
import java.io.File;
import java.net.Proxy;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.User;
import net.minecraft.client.resources.AssetIndex;
import net.minecraft.client.resources.DirectAssetIndex;

@Environment(EnvType.CLIENT)
public class GameConfig {
    public final GameConfig.UserData user;
    public final DisplayData display;
    public final GameConfig.FolderData location;
    public final GameConfig.GameData game;
    public final GameConfig.ServerData server;

    public GameConfig(GameConfig.UserData user, DisplayData display, GameConfig.FolderData location, GameConfig.GameData game, GameConfig.ServerData server) {
        this.user = user;
        this.display = display;
        this.location = location;
        this.game = game;
        this.server = server;
    }

    @Environment(EnvType.CLIENT)
    public static class FolderData {
        public final File gameDirectory;
        public final File resourcePackDirectory;
        public final File assetDirectory;
        @Nullable
        public final String assetIndex;

        public FolderData(File gameDirectory, File resourcePackDirectory, File assetDirectory, @Nullable String assetIndex) {
            this.gameDirectory = gameDirectory;
            this.resourcePackDirectory = resourcePackDirectory;
            this.assetDirectory = assetDirectory;
            this.assetIndex = assetIndex;
        }

        public AssetIndex getAssetIndex() {
            return this.assetIndex == null ? new DirectAssetIndex(this.assetDirectory) : new AssetIndex(this.assetDirectory, this.assetIndex);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class GameData {
        public final boolean demo;
        public final String launchVersion;
        public final String versionType;
        public final boolean disableMultiplayer;
        public final boolean disableChat;

        public GameData(boolean demo, String launchVersion, String versionType, boolean disableMultiplayer, boolean disableChat) {
            this.demo = demo;
            this.launchVersion = launchVersion;
            this.versionType = versionType;
            this.disableMultiplayer = disableMultiplayer;
            this.disableChat = disableChat;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ServerData {
        @Nullable
        public final String hostname;
        public final int port;

        public ServerData(@Nullable String hostname, int port) {
            this.hostname = hostname;
            this.port = port;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class UserData {
        public final User user;
        public final PropertyMap userProperties;
        public final PropertyMap profileProperties;
        public final Proxy proxy;

        public UserData(User user, PropertyMap userProperties, PropertyMap profileProperties, Proxy proxy) {
            this.user = user;
            this.userProperties = userProperties;
            this.profileProperties = profileProperties;
            this.proxy = proxy;
        }
    }
}

