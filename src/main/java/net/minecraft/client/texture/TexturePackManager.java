package net.minecraft.client.texture;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.FolderTexturePack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TexturePackDownloadListener;
import net.minecraft.client.gui.screen.TaskProgressScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.NetworkUtils;

@Environment(EnvType.CLIENT)
public class TexturePackManager {
    private static final ITexturePack DEFAULT_PACK = new DefaultTexturePack();
    private final Minecraft client;
    private final File texturePackFolder;
    private final File multiplayerCacheFolder;
    private List field_2243 = new ArrayList();
    private Map field_2244 = new HashMap();
    private ITexturePack currentPack;
    private boolean downloadingTexturePack;

    public TexturePackManager(File var1, Minecraft var2) {
        this.client = var2;
        this.texturePackFolder = new File(var1, "texturepacks");
        this.multiplayerCacheFolder = new File(var1, "texturepacks-mp-cache");
        this.createFolders();
        this.method_1687();
    }

    private void createFolders() {
        if (!this.texturePackFolder.isDirectory()) {
            this.texturePackFolder.delete();
            this.texturePackFolder.mkdirs();
        }

        if (!this.multiplayerCacheFolder.isDirectory()) {
            this.multiplayerCacheFolder.delete();
            this.multiplayerCacheFolder.mkdirs();
        }
    }

    public boolean setCurrentPack(ITexturePack var1) {
        if (var1 == this.currentPack) {
            return false;
        }

        this.downloadingTexturePack = false;
        this.currentPack = var1;
        this.client.options.currentTexturePackName = var1.getName();
        this.client.options.save();
        return true;
    }

    public void loadFromURL(String var1) {
        String var2 = var1.substring(var1.lastIndexOf("/") + 1);
        if (var2.contains("?")) {
            var2 = var2.substring(0, var2.indexOf("?"));
        }

        if (var2.endsWith(".zip")) {
            File var3 = new File(this.multiplayerCacheFolder, var2);
            this.downloadTexturePack(var1, var3);
        }
    }

    private void downloadTexturePack(String var1, File var2) {
        HashMap var3 = new HashMap();
        TaskProgressScreen var4 = new TaskProgressScreen();
        var3.put("X-Minecraft-Username", this.client.session.username);
        var3.put("X-Minecraft-Version", "1.5.1");
        var3.put("X-Minecraft-Supported-Resolutions", "16");
        this.downloadingTexturePack = true;
        this.client.openScreen(var4);
        NetworkUtils.downloadFile(var2, var1, new TexturePackDownloadListener(this), var3, 10000000, var4);
    }

    public boolean isDownloadingTexturePack() {
        return this.downloadingTexturePack;
    }

    public void method_1685() {
        this.downloadingTexturePack = false;
        this.method_1687();
        this.client.method_2966();
    }

    public void method_1687() {
        ArrayList var1 = new ArrayList();
        this.currentPack = DEFAULT_PACK;
        var1.add(DEFAULT_PACK);

        for (File var3 : this.method_1693()) {
            String var4 = this.method_1682(var3);
            if (var4 != null) {
                ITexturePack var5 = (ITexturePack)this.field_2244.get(var4);
                if (var5 == null) {
                    var5 = var3.isDirectory() ? new FolderTexturePack(var4, var3, DEFAULT_PACK) : new ZipTexturePack(var4, var3, DEFAULT_PACK);
                    this.field_2244.put(var4, var5);
                }

                if (var5.getName().equals(this.client.options.currentTexturePackName)) {
                    this.currentPack = var5;
                }

                var1.add(var5);
            }
        }

        this.field_2243.removeAll(var1);

        for (ITexturePack var7 : this.field_2243) {
            var7.method_1669(this.client.textureManager);
            this.field_2244.remove(var7.method_1671());
        }

        this.field_2243 = var1;
    }

    private String method_1682(File var1) {
        if (var1.isFile() && var1.getName().toLowerCase().endsWith(".zip")) {
            return var1.getName() + ":" + var1.length() + ":" + var1.lastModified();
        } else {
            return var1.isDirectory() && new File(var1, "pack.txt").exists() ? var1.getName() + ":folder:" + var1.lastModified() : null;
        }
    }

    private List method_1693() {
        return this.texturePackFolder.exists() && this.texturePackFolder.isDirectory()
            ? Arrays.asList(this.texturePackFolder.listFiles())
            : Collections.emptyList();
    }

    public List method_1688() {
        return Collections.unmodifiableList(this.field_2243);
    }

    public ITexturePack getCurrentTexturePack() {
        return this.currentPack;
    }

    public boolean method_1690() {
        if (!this.client.options.useServerTextures) {
            return false;
        }

        ServerInfo var1 = this.client.getCurrentServerEntryInfo();
        return var1 == null ? true : var1.method_1272();
    }

    public boolean method_1691() {
        if (!this.client.options.useServerTextures) {
            return false;
        }

        ServerInfo var1 = this.client.getCurrentServerEntryInfo();
        return var1 == null ? false : var1.method_1271();
    }
}

