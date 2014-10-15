package net.minecraft.client.resource;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4836;
import net.minecraft.class_4837;
import net.minecraft.class_4838;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1659;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ZipResourcePack;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourcePackLoader {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final FileFilter FILE_FILTER = new class_4836();
    private final File resourcePackDir;
    public final ResourcePack defaultResourcePack;
    private final File serverResourcePackDir;
    public final net.minecraft.util.MetadataSerializer metadataSerializer;
    private ResourcePack serverContainer;
    private final ReentrantLock lock = new ReentrantLock();
    private ListenableFuture downloadTask;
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
        if (this.resourcePackDir.exists()) {
            if (!this.resourcePackDir.isDirectory() && (!this.resourcePackDir.delete() || !this.resourcePackDir.mkdirs())) {
                LOGGER.warn("Unable to recreate resourcepack folder, it exists but is not a directory: " + this.resourcePackDir);
            }
        } else if (!this.resourcePackDir.mkdirs()) {
            LOGGER.warn("Unable to create resourcepack folder: " + this.resourcePackDir);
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

    public ListenableFuture downloadResourcePack(String var1, String var2) {
        String var3;
        if (var2.matches("^[a-f0-9]{40}$")) {
            var3 = var2;
        } else {
            var3 = var1.substring(var1.lastIndexOf("/") + 1);
            if (var3.contains("?")) {
                var3 = var3.substring(0, var3.indexOf("?"));
            }

            if (!var3.endsWith(".zip")) {
                return Futures.immediateFailedFuture(new IllegalArgumentException("Invalid filename; must end in .zip"));
            }

            var3 = "legacy_" + var3.replaceAll("\\W", "");
        }

        File var4 = new File(this.serverResourcePackDir, var3);
        this.lock.lock();

        try {
            this.clear();
            if (var4.exists() && var2.length() == 40) {
                try {
                    String var5 = Hashing.sha1().hashBytes(Files.toByteArray(var4)).toString();
                    if (var5.equals(var2)) {
                        return this.loadServerPack(var4);
                    }

                    LOGGER.warn("File " + var4 + " had wrong hash (expected " + var2 + ", found " + var5 + "). Deleting it.");
                    FileUtils.deleteQuietly(var4);
                } catch (IOException var13) {
                    LOGGER.warn("File " + var4 + " couldn't be hashed. Deleting it.", var13);
                    FileUtils.deleteQuietly(var4);
                }
            }

            ProgressScreen var16 = new ProgressScreen();
            Map var6 = MinecraftClient.getSessionInfoMap();
            MinecraftClient var7 = MinecraftClient.getInstance();
            Futures.getUnchecked(var7.submit(new class_4837(this, var7, var16)));
            SettableFuture var8 = SettableFuture.create();
            this.downloadTask = NetworkUtils.downloadResourcePack(var4, var1, var6, 52428800, var16, var7.getNetworkProxy());
            Futures.addCallback(this.downloadTask, new class_4838(this, var4, var8));
            return this.downloadTask;
        } finally {
            this.lock.unlock();
        }
    }

    public ListenableFuture loadServerPack(File var1) {
        this.serverContainer = new ZipResourcePack(var1);
        return MinecraftClient.getInstance().reloadResourcesConcurrently();
    }

    public ResourcePack getServerContainer() {
        return this.serverContainer;
    }

    public void clear() {
        this.lock.lock();

        try {
            if (this.downloadTask != null) {
                this.downloadTask.cancel(true);
            }

            this.downloadTask = null;
            this.serverContainer = null;
        } finally {
            this.lock.unlock();
        }
    }
}

