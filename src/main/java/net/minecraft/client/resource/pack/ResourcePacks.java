package net.minecraft.client.resource.pack;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.util.HttpUtil;
import org.apache.commons.io.FileUtils;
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
    private final ReentrantLock lock = new ReentrantLock();
    private ListenableFuture serverPackFuture;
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
        if (this.dir.exists()) {
            if (!this.dir.isDirectory() && (!this.dir.delete() || !this.dir.mkdirs())) {
                LOGGER.warn("Unable to recreate resourcepack folder, it exists but is not a directory: " + this.dir);
            }
        } else if (!this.dir.mkdirs()) {
            LOGGER.warn("Unable to create resourcepack folder: " + this.dir);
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

    public ListenableFuture downloadServerPack(String var1, String var2) {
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

        File var4 = new File(this.serverPackDir, var3);
        this.lock.lock();

        try {
            this.removeServerPack();
            if (var4.exists() && var2.length() == 40) {
                try {
                    String var5 = Hashing.sha1().hashBytes(Files.toByteArray(var4)).toString();
                    if (var5.equals(var2)) {
                        return this.applyServerPack(var4);
                    }

                    LOGGER.warn("File " + var4 + " had wrong hash (expected " + var2 + ", found " + var5 + "). Deleting it.");
                    FileUtils.deleteQuietly(var4);
                } catch (IOException var13) {
                    LOGGER.warn("File " + var4 + " couldn't be hashed. Deleting it.", var13);
                    FileUtils.deleteQuietly(var4);
                }
            }

            ProgressScreen var16 = new ProgressScreen();
            Map var6 = Minecraft.getHttpRequestProperties();
            Minecraft var7 = Minecraft.getInstance();
            Futures.getUnchecked(var7.executeTask(new ResourcePacks__80650225(this, var7, var16)));
            SettableFuture var8 = SettableFuture.create();
            this.serverPackFuture = HttpUtil.downloadServerResourcePack(var4, var1, var6, 52428800, var16, var7.getNetworkProxy());
            Futures.addCallback(this.serverPackFuture, new ResourcePacks__71798939(this, var4, var8));
            return this.serverPackFuture;
        } finally {
            this.lock.unlock();
        }
    }

    public ListenableFuture applyServerPack(File var1) {
        this.serverPack = new ZippedResourcePack(var1);
        return Minecraft.getInstance().reloadResourcesAsync();
    }

    public ResourcePack getServerPack() {
        return this.serverPack;
    }

    public void removeServerPack() {
        this.lock.lock();

        try {
            if (this.serverPackFuture != null) {
                this.serverPackFuture.cancel(true);
            }

            this.serverPackFuture = null;
            this.serverPack = null;
        } finally {
            this.lock.unlock();
        }
    }
}

