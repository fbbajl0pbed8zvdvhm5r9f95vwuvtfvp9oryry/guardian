package net.minecraft.client.resource.pack;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.util.HttpUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourcePacks {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final FileFilter FILE_FILTER = new ResourcePacks__68040160();
    private final File dir;
    public final ResourcePack defaultPack;
    private final File serverPackDir;
    public final ResourceMetadataSerializerRegistry metadataSerializers;
    private ResourcePack serverPack;
    private boolean awaitingServerResourcePack;
    private List availablePacks = Lists.newArrayList();
    private List appliedPacks = Lists.newArrayList();

    public ResourcePacks(File var1, File var2, ResourcePack var3, ResourceMetadataSerializerRegistry var4, GameOptions var5) {
        this.dir = var1;
        this.serverPackDir = var2;
        this.defaultPack = var3;
        this.metadataSerializers = var4;
        this.mkdirs();
        this.load();

        for (String var7 : var5.resourcePacks) {
            for (ResourcePacks__Entry var9 : this.availablePacks) {
                if (var9.getName().equals(var7)) {
                    this.appliedPacks.add(var9);
                    break;
                }
            }
        }
    }

    private void mkdirs() {
        if (!this.dir.isDirectory() && (!this.dir.delete() || !this.dir.mkdirs())) {
            LOGGER.debug("Unable to create resourcepack folder: " + this.dir);
        }
    }

    private List collectAvailablePackFiles() {
        return this.dir.isDirectory() ? Arrays.asList(this.dir.listFiles(FILE_FILTER)) : Collections.emptyList();
    }

    public void load() {
        ArrayList var1 = Lists.newArrayList();

        for (File var3 : this.collectAvailablePackFiles()) {
            ResourcePacks__Entry var4 = new ResourcePacks__Entry(this, var3, null);
            if (!this.availablePacks.contains(var4)) {
                try {
                    var4.load();
                    var1.add(var4);
                } catch (Exception var6) {
                    var1.remove(var4);
                }
            } else {
                int var5 = this.availablePacks.indexOf(var4);
                if (var5 > -1 && var5 < this.availablePacks.size()) {
                    var1.add(this.availablePacks.get(var5));
                }
            }
        }

        this.availablePacks.removeAll(var1);

        for (ResourcePacks__Entry var8 : this.availablePacks) {
            var8.close();
        }

        this.availablePacks = var1;
    }

    public List getAvailable() {
        return ImmutableList.copyOf(this.availablePacks);
    }

    public List getApplied() {
        return ImmutableList.copyOf(this.appliedPacks);
    }

    public void apply(List var1) {
        this.appliedPacks.clear();
        this.appliedPacks.addAll(var1);
    }

    public File getDirectory() {
        return this.dir;
    }

    public void downloadServerPack(String var1) {
        String var2 = var1.substring(var1.lastIndexOf("/") + 1);
        if (var2.contains("?")) {
            var2 = var2.substring(0, var2.indexOf("?"));
        }

        if (var2.endsWith(".zip")) {
            File var3 = new File(this.serverPackDir, var2.replaceAll("\\W", ""));
            this.removeServerPack();
            this.downloadServerPack(var1, var3);
        }
    }

    private void downloadServerPack(String var1, File var2) {
        HashMap var3 = Maps.newHashMap();
        ProgressScreen var4 = new ProgressScreen();
        var3.put("X-Minecraft-Username", Minecraft.getInstance().getSession().getUsername());
        var3.put("X-Minecraft-UUID", Minecraft.getInstance().getSession().getUuid());
        var3.put("X-Minecraft-Version", "14w30a");
        this.awaitingServerResourcePack = true;
        Minecraft.getInstance().openScreen(var4);
        HttpUtil.downloadServerResourcePack(var2, var1, new ResourcePacks__26596354(this), var3, 52428800, var4, Minecraft.getInstance().getNetworkProxy());
    }

    public void applyServerPack(File var1, boolean var2) {
        this.serverPack = new ZippedResourcePack(var1);
        if (var2) {
            Minecraft.getInstance().onApplyServerResourcePack();
        } else {
            Minecraft.getInstance().reloadResources();
        }
    }

    public ResourcePack getServerPack() {
        return this.serverPack;
    }

    public void removeServerPack() {
        this.serverPack = null;
        this.awaitingServerResourcePack = false;
    }
}

