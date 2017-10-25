package net.minecraft.client.main;

import com.mojang.authlib.properties.PropertyMap;
import java.io.File;
import java.net.Proxy;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.client.resource.DirectAssetIndex;

@Environment(EnvType.CLIENT)
public class RunArgs {
    public final RunArgs.User user;
    public final RunArgs.Display display;
    public final RunArgs.Directories location;
    public final RunArgs.Game game;
    public final RunArgs.Server server;

    public RunArgs(RunArgs.User user, RunArgs.Display display, RunArgs.Directories directories, RunArgs.Game game, RunArgs.Server server) {
        this.user = user;
        this.display = display;
        this.location = directories;
        this.game = game;
        this.server = server;
    }

    @Environment(EnvType.CLIENT)
    public static class Directories {
        public final File gameDir;
        public final File resourcePacksDir;
        public final File assetsDir;
        public final String assetIndex;

        public Directories(File file, File file2, File file3, @Nullable String string) {
            this.gameDir = file;
            this.resourcePacksDir = file2;
            this.assetsDir = file3;
            this.assetIndex = string;
        }

        public AssetIndex getAssetIndex() {
            return this.assetIndex == null ? new DirectAssetIndex(this.assetsDir) : new AssetIndex(this.assetsDir, this.assetIndex);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Display {
        public final int width;
        public final int height;
        public final Optional<Integer> fullscreenWidth;
        public final Optional<Integer> fullscreenHeight;
        public final boolean fullscreen;
        public final boolean checkGlErrors;

        public Display(int i, int j, Optional<Integer> optional, Optional<Integer> optional2, boolean bl, boolean bl2) {
            this.width = i;
            this.height = j;
            this.fullscreenWidth = optional;
            this.fullscreenHeight = optional2;
            this.fullscreen = bl;
            this.checkGlErrors = bl2;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Game {
        public final boolean demo;
        public final String version;
        public final String versionType;

        public Game(boolean bl, String string, String string2) {
            this.demo = bl;
            this.version = string;
            this.versionType = string2;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Server {
        public final String ip;
        public final int port;

        public Server(String string, int i) {
            this.ip = string;
            this.port = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class User {
        public final Session session;
        public final PropertyMap userProperties;
        public final PropertyMap profileProperties;
        public final Proxy proxy;

        public User(Session session, PropertyMap propertyMap, PropertyMap propertyMap2, Proxy proxy) {
            this.session = session;
            this.userProperties = propertyMap;
            this.profileProperties = propertyMap2;
            this.proxy = proxy;
        }
    }
}

