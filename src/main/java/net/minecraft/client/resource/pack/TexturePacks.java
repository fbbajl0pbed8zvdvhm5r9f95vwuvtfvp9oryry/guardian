package net.minecraft.client.resource.pack;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ServerTexturePackScreen;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.pack.TexturePacks$net.minecraft.client.resource.pack.TexturePacks__1;
import net.minecraft.util.HttpUtil;

@Environment(EnvType.CLIENT)
public class TexturePacks {
    private static final TexturePack DEFAULT_PACK = new BuiltInTexturePack();
    private final Minecraft minecraft;
    private final File dir;
    private final File multiplayerDir;
    private List<TexturePack> availablePacks = new ArrayList<>();
    private Map<String, TexturePack> availablePacksByKey = new HashMap<>();
    private TexturePack selected;
    private boolean hasServerTextures;

    public TexturePacks(File var1, Minecraft var2) {
        this.minecraft = var2;
        this.dir = new File(var1, "texturepacks");
        this.multiplayerDir = new File(var1, "texturepacks-mp-cache");
        this.mkdirs();
        this.reload();
    }

    private void mkdirs() {
        if (!this.dir.isDirectory()) {
            this.dir.delete();
            this.dir.mkdirs();
        }

        if (!this.multiplayerDir.isDirectory()) {
            this.multiplayerDir.delete();
            this.multiplayerDir.mkdirs();
        }
    }

    public boolean select(TexturePack var1) {
        if (var1 == this.selected) {
            return false;
        }

        this.hasServerTextures = false;
        this.selected = var1;
        this.minecraft.options.skin = var1.getName();
        this.minecraft.options.save();
        return true;
    }

    public void selectServerPack(String var1) {
        String var2 = var1.substring(var1.lastIndexOf("/") + 1);
        if (var2.contains("?")) {
            var2 = var2.substring(0, var2.indexOf("?"));
        }

        if (var2.endsWith(".zip")) {
            File var3 = new File(this.multiplayerDir, var2);
            this.downloadServerPack(var1, var3);
        }
    }

    private void downloadServerPack(String var1, File var2) {
        HashMap var3 = new HashMap();
        ServerTexturePackScreen var4 = new ServerTexturePackScreen();
        var3.put("X-Minecraft-Username", this.minecraft.session.username);
        var3.put("X-Minecraft-Version", "13w07a");
        var3.put("X-Minecraft-Supported-Resolutions", "16");
        this.hasServerTextures = true;
        this.minecraft.openScreen(var4);
        HttpUtil.downloadTexturePack(var2, var1, new TexturePacks__1(this), var3, 10000000, var4);
    }

    public boolean hasServerTextures() {
        return this.hasServerTextures;
    }

    public void removeServerTextures() {
        this.hasServerTextures = false;
        this.reload();
        this.minecraft.markTexturesDirty();
    }

    public void reload() {
        ArrayList var1 = new ArrayList();
        this.selected = DEFAULT_PACK;
        var1.add(DEFAULT_PACK);

        for (File var3 : this.getAvailableFiles()) {
            String var4 = this.getKey(var3);
            if (var4 != null) {
                TexturePack var5 = this.availablePacksByKey.get(var4);
                if (var5 == null) {
                    var5 = var3.isDirectory() ? new DirectoryTexturePack(var4, var3) : new ZippedTexturePack(var4, var3);
                    this.availablePacksByKey.put(var4, var5);
                }

                if (var5.getName().equals(this.minecraft.options.skin)) {
                    this.selected = var5;
                }

                var1.add(var5);
            }
        }

        this.availablePacks.removeAll(var1);

        for (TexturePack var7 : this.availablePacks) {
            var7.unload(this.minecraft.textureManager);
            this.availablePacksByKey.remove(var7.getKey());
        }

        this.availablePacks = var1;
    }

    private String getKey(File var1) {
        if (var1.isFile() && var1.getName().toLowerCase().endsWith(".zip")) {
            return var1.getName() + ":" + var1.length() + ":" + var1.lastModified();
        } else {
            return var1.isDirectory() && new File(var1, "pack.txt").exists() ? var1.getName() + ":folder:" + var1.lastModified() : null;
        }
    }

    private List<File> getAvailableFiles() {
        return this.dir.exists() && this.dir.isDirectory() ? Arrays.asList(this.dir.listFiles()) : Collections.emptyList();
    }

    public List<TexturePack> getAvailable() {
        return Collections.unmodifiableList(this.availablePacks);
    }

    public TexturePack getSelected() {
        return this.selected;
    }

    public boolean mustAcceptTextures() {
        if (!this.minecraft.options.serverTextures) {
            return false;
        }

        ServerListEntry var1 = this.minecraft.getCurrentServerEntry();
        return var1 == null ? true : var1.mustAcceptTextures();
    }

    public boolean acceptTextures() {
        if (!this.minecraft.options.serverTextures) {
            return false;
        }

        ServerListEntry var1 = this.minecraft.getCurrentServerEntry();
        return var1 == null ? false : var1.acceptsTextures();
    }
}

