package net.minecraft.client.resource;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1658;
import net.minecraft.client.class_1659;
import net.minecraft.client.class_1884;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.resource.ResourcePack;

@Environment(EnvType.CLIENT)
public class ResourcePackLoader {
    protected static final FileFilter FILE_FILTER = new class_1658();
    private final File resourcePackDir;
    public final ResourcePack defaultResourcePack;
    private final File serverResourcePackDir;
    public final net.minecraft.util.MetadataSerializer metadataSerializer;
    private ResourcePack serverContainer;
    private boolean field_8111;
    private List availableResourcePacks = Lists.newArrayList();
    private List selectedResourcePacks = Lists.newArrayList();

    public ResourcePackLoader(File var1, File var2, ResourcePack var3, net.minecraft.util.MetadataSerializer var4, GameOptions var5) {
        this.resourcePackDir = var1;
        this.serverResourcePackDir = var2;
        this.defaultResourcePack = var3;
        this.metadataSerializer = var4;
        this.initResourcePackDir();
        this.initResourcePacks();

        for (String var7 : var5.resourcePacks) {
            for (class_1659 var9 : this.availableResourcePacks) {
                if (var9.method_5914().equals(var7)) {
                    this.selectedResourcePacks.add(var9);
                    break;
                }
            }
        }
    }

    private void initResourcePackDir() {
        if (!this.resourcePackDir.isDirectory()) {
            this.resourcePackDir.delete();
            this.resourcePackDir.mkdirs();
        }
    }

    private List getResourcePacks() {
        return this.resourcePackDir.isDirectory() ? Arrays.asList(this.resourcePackDir.listFiles(FILE_FILTER)) : Collections.emptyList();
    }

    public void initResourcePacks() {
        ArrayList var1 = Lists.newArrayList();

        for (File var3 : this.getResourcePacks()) {
            class_1659 var4 = new class_1659(this, var3, null);
            if (!this.availableResourcePacks.contains(var4)) {
                try {
                    var4.method_5910();
                    var1.add(var4);
                } catch (Exception var6) {
                    var1.remove(var4);
                }
            } else {
                int var5 = this.availableResourcePacks.indexOf(var4);
                if (var5 > -1 && var5 < this.availableResourcePacks.size()) {
                    var1.add(this.availableResourcePacks.get(var5));
                }
            }
        }

        this.availableResourcePacks.removeAll(var1);

        for (class_1659 var8 : this.availableResourcePacks) {
            var8.method_5912();
        }

        this.availableResourcePacks = var1;
    }

    public List getAvailableResourcePacks() {
        return ImmutableList.copyOf(this.availableResourcePacks);
    }

    public List getSelectedResourcePacks() {
        return ImmutableList.copyOf(this.selectedResourcePacks);
    }

    public void setSelectedResourcePacks(List var1) {
        this.selectedResourcePacks.clear();
        this.selectedResourcePacks.addAll(var1);
    }

    public File getResourcePackDir() {
        return this.resourcePackDir;
    }

    public void method_7036(String var1) {
        String var2 = var1.substring(var1.lastIndexOf("/") + 1);
        if (var2.contains("?")) {
            var2 = var2.substring(0, var2.indexOf("?"));
        }

        if (var2.endsWith(".zip")) {
            File var3 = new File(this.serverResourcePackDir, var2.replaceAll("\\W", ""));
            this.clear();
            this.method_7037(var1, var3);
        }
    }

    private void method_7037(String var1, File var2) {
        HashMap var3 = Maps.newHashMap();
        ProgressScreen var4 = new ProgressScreen();
        var3.put("X-Minecraft-Username", MinecraftClient.getInstance().getSession().getUsername());
        var3.put("X-Minecraft-UUID", MinecraftClient.getInstance().getSession().getUuid());
        var3.put("X-Minecraft-Version", "1.7.10-pre4");
        this.field_8111 = true;
        MinecraftClient.getInstance().setScreen(var4);
        NetworkUtils.method_8329(var2, var1, new class_1884(this), var3, 52428800, var4, MinecraftClient.getInstance().getNetworkProxy());
    }

    public ResourcePack getServerContainer() {
        return this.serverContainer;
    }

    public void clear() {
        this.serverContainer = null;
        this.field_8111 = false;
    }
}

