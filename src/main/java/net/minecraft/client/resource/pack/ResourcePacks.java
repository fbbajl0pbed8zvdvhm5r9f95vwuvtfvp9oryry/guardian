package net.minecraft.client.resource.pack;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.SettableFuture;
import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.HttpUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourcePacks {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final FileFilter FILE_FILTER = new FileFilter() {
        @Override
        public boolean accept(File file) {
            boolean bl = file.isFile() && file.getName().endsWith(".zip");
            boolean bl2 = file.isDirectory() && new File(file, "pack.mcmeta").isFile();
            return bl || bl2;
        }
    };
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private static final Identifier UNKNOWN_PACK_ICON_ID = new Identifier("textures/misc/unknown_pack.png");
    private final File dir;
    public final ResourcePack defaultPack;
    private final File serverPackDir;
    public final ResourceMetadataSerializerRegistry metadataSerializers;
    private ResourcePack serverPack;
    private final ReentrantLock lock = new ReentrantLock();
    private ListenableFuture<Object> serverPackFuture;
    private List<ResourcePacks.Entry> availablePacks = Lists.newArrayList();
    private final List<ResourcePacks.Entry> appliedPacks = Lists.newArrayList();

    public ResourcePacks(
        File file, File file2, ResourcePack resourcePack, ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, GameOptions gameOptions
    ) {
        this.dir = file;
        this.serverPackDir = file2;
        this.defaultPack = resourcePack;
        this.metadataSerializers = resourceMetadataSerializerRegistry;
        this.mkdirs();
        this.load();
        Iterator<String> iterator = gameOptions.resourcePacks.iterator();

        while (iterator.hasNext()) {
            String string = iterator.next();

            for (ResourcePacks.Entry entry : this.availablePacks) {
                if (entry.getName().equals(string)) {
                    if (entry.getFormat() == 3 || gameOptions.incompatibleResourcePacks.contains(entry.getName())) {
                        this.appliedPacks.add(entry);
                        break;
                    }

                    iterator.remove();
                    LOGGER.warn("Removed selected resource pack {} because it's no longer compatible", new Object[]{entry.getName()});
                }
            }
        }
    }

    public static Map<String, String> getDownloadHeaders() {
        Map<String, String> map = Maps.newHashMap();
        map.put("X-Minecraft-Username", Minecraft.getInstance().getSession().getUsername());
        map.put("X-Minecraft-UUID", Minecraft.getInstance().getSession().getUuid());
        map.put("X-Minecraft-Version", "1.11-pre1");
        return map;
    }

    private void mkdirs() {
        if (this.dir.exists()) {
            if (!this.dir.isDirectory() && (!this.dir.delete() || !this.dir.mkdirs())) {
                LOGGER.warn("Unable to recreate resourcepack folder, it exists but is not a directory: {}", new Object[]{this.dir});
            }
        } else if (!this.dir.mkdirs()) {
            LOGGER.warn("Unable to create resourcepack folder: {}", new Object[]{this.dir});
        }
    }

    private List<File> collectAvailablePackFiles() {
        return this.dir.isDirectory() ? Arrays.asList(this.dir.listFiles(FILE_FILTER)) : Collections.emptyList();
    }

    private ResourcePack loadPack(File file) {
        ResourcePack resourcePack;
        if (file.isDirectory()) {
            resourcePack = new DirectoryResourcePack(file);
        } else {
            resourcePack = new ZippedResourcePack(file);
        }

        try {
            ResourcePackMetadata resourcePackMetadata = resourcePack.getMetadataSection(this.metadataSerializers, "pack");
            if (resourcePackMetadata != null && resourcePackMetadata.getFormat() == 2) {
                return new LegacyResourcePack(resourcePack);
            }
        } catch (Exception var4) {
        }

        return resourcePack;
    }

    public void load() {
        List<ResourcePacks.Entry> list = Lists.newArrayList();

        for (File file : this.collectAvailablePackFiles()) {
            ResourcePacks.Entry entry = new ResourcePacks.Entry(file);
            if (this.availablePacks.contains(entry)) {
                int i = this.availablePacks.indexOf(entry);
                if (i > -1 && i < this.availablePacks.size()) {
                    list.add(this.availablePacks.get(i));
                }
            } else {
                try {
                    entry.load();
                    list.add(entry);
                } catch (Exception exception) {
                    list.remove(entry);
                }
            }
        }

        this.availablePacks.removeAll(list);

        for (ResourcePacks.Entry entry2 : this.availablePacks) {
            entry2.close();
        }

        this.availablePacks = list;
    }

    @Nullable
    public ResourcePacks.Entry getServerResourcePack() {
        if (this.serverPack != null) {
            ResourcePacks.Entry entry = new ResourcePacks.Entry(this.serverPack);

            try {
                entry.load();
                return entry;
            } catch (IOException var3) {
            }
        }

        return null;
    }

    public List<ResourcePacks.Entry> getAvailable() {
        return ImmutableList.copyOf(this.availablePacks);
    }

    public List<ResourcePacks.Entry> getApplied() {
        return ImmutableList.copyOf(this.appliedPacks);
    }

    public void apply(List<ResourcePacks.Entry> list) {
        this.appliedPacks.clear();
        this.appliedPacks.addAll(list);
    }

    public File getDirectory() {
        return this.dir;
    }

    public ListenableFuture<Object> downloadServerPack(String string, String string2) {
        String string3 = DigestUtils.sha1Hex(string);
        final String string4 = SHA1.matcher(string2).matches() ? string2 : "";
        final File file = new File(this.serverPackDir, string3);
        this.lock.lock();

        try {
            this.removeServerPack();
            if (file.exists()) {
                if (this.checkHash(string4, file)) {
                    return this.applyServerPack(file);
                }

                LOGGER.warn("Deleting file {}", new Object[]{file});
                FileUtils.deleteQuietly(file);
            }

            this.clearOldDownloads();
            final ProgressScreen progressScreen = new ProgressScreen();
            Map<String, String> map = getDownloadHeaders();
            final Minecraft minecraft = Minecraft.getInstance();
            Futures.getUnchecked(minecraft.executeTask(new Runnable() {
                @Override
                public void run() {
                    minecraft.openScreen(progressScreen);
                }
            }));
            final SettableFuture<Object> settableFuture = SettableFuture.create();
            this.serverPackFuture = HttpUtil.downloadServerResourcePack(file, string, map, 52428800, progressScreen, minecraft.getNetworkProxy());
            Futures.addCallback(this.serverPackFuture, new FutureCallback<Object>() {
                @Override
                public void onSuccess(@Nullable Object object) {
                    if (ResourcePacks.this.checkHash(string4, file)) {
                        ResourcePacks.this.applyServerPack(file);
                        settableFuture.set(null);
                    } else {
                        ResourcePacks.LOGGER.warn("Deleting file {}", new Object[]{file});
                        FileUtils.deleteQuietly(file);
                    }
                }

                @Override
                public void onFailure(Throwable throwable) {
                    FileUtils.deleteQuietly(file);
                    settableFuture.setException(throwable);
                }
            });
            return this.serverPackFuture;
        } finally {
            this.lock.unlock();
        }
    }

    private boolean checkHash(String string, File file) {
        try {
            String string2 = DigestUtils.sha1Hex(new FileInputStream(file));
            if (string.isEmpty()) {
                LOGGER.info("Found file {} without verification hash", new Object[]{file});
                return true;
            }

            if (string2.toLowerCase(Locale.ROOT).equals(string.toLowerCase(Locale.ROOT))) {
                LOGGER.info("Found file {} matching requested hash {}", file, string);
                return true;
            }

            LOGGER.warn("File {} had wrong hash (expected {}, found {}).", file, string, string2);
        } catch (IOException iOException) {
            LOGGER.warn("File {} couldn't be hashed.", file, iOException);
        }

        return false;
    }

    private boolean loadServerPack(File file) {
        ResourcePacks.Entry entry = new ResourcePacks.Entry(file);

        try {
            entry.load();
            return true;
        } catch (Exception exception) {
            LOGGER.warn("Server resourcepack is invalid, ignoring it", exception);
            return false;
        }
    }

    private void clearOldDownloads() {
        try {
            List<File> list = Lists.newArrayList(FileUtils.listFiles(this.serverPackDir, TrueFileFilter.TRUE, null));
            Collections.sort(list, LastModifiedFileComparator.LASTMODIFIED_REVERSE);
            int i = 0;

            for (File file : list) {
                if (i++ >= 10) {
                    LOGGER.info("Deleting old server resource pack {}", new Object[]{file.getName()});
                    FileUtils.deleteQuietly(file);
                }
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.error("Error while deleting old server resource pack : {}", new Object[]{illegalArgumentException.getMessage()});
        }
    }

    public ListenableFuture<Object> applyServerPack(File file) {
        if (!this.loadServerPack(file)) {
            return Futures.immediateFailedFuture(new RuntimeException("Invalid resourcepack"));
        }

        this.serverPack = new ZippedResourcePack(file);
        return Minecraft.getInstance().reloadResourcesAsync();
    }

    @Nullable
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
            if (this.serverPack != null) {
                this.serverPack = null;
                Minecraft.getInstance().reloadResourcesAsync();
            }
        } finally {
            this.lock.unlock();
        }
    }

    @Environment(EnvType.CLIENT)
    public class Entry {
        private final ResourcePack pack;
        private ResourcePackMetadata metadata;
        private Identifier iconLocation;

        private Entry(File file) {
            this(ResourcePacks.this.loadPack(file));
        }

        private Entry(ResourcePack resourcePack) {
            this.pack = resourcePack;
        }

        public void load() throws IOException {
            this.metadata = this.pack.getMetadataSection(ResourcePacks.this.metadataSerializers, "pack");
            this.close();
        }

        public void bindIconTexture(TextureManager textureManager) {
            BufferedImage bufferedImage = null;

            try {
                bufferedImage = this.pack.getIcon();
            } catch (IOException var5) {
            }

            if (bufferedImage == null) {
                try {
                    bufferedImage = TextureUtil.readImage(
                        Minecraft.getInstance().getResourceManager().getResource(ResourcePacks.UNKNOWN_PACK_ICON_ID).asStream()
                    );
                } catch (IOException iOException) {
                    throw new Error("Couldn't bind resource pack icon", iOException);
                }
            }

            if (this.iconLocation == null) {
                this.iconLocation = textureManager.register("texturepackicon", new DynamicTexture(bufferedImage));
            }

            textureManager.bind(this.iconLocation);
        }

        public void close() {
            if (this.pack instanceof Closeable) {
                IOUtils.closeQuietly((Closeable)this.pack);
            }
        }

        public ResourcePack get() {
            return this.pack;
        }

        public String getName() {
            return this.pack.getName();
        }

        public String getDescription() {
            return this.metadata == null
                ? Formatting.RED + "Invalid pack.mcmeta (or missing 'pack' section)"
                : this.metadata.getDescription().getFormattedString();
        }

        public int getFormat() {
            return this.metadata == null ? 0 : this.metadata.getFormat();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else {
                return object instanceof ResourcePacks.Entry ? this.toString().equals(object.toString()) : false;
            }
        }

        @Override
        public int hashCode() {
            return this.toString().hashCode();
        }

        @Override
        public String toString() {
            return String.format("%s:%s", this.pack.getName(), this.pack instanceof DirectoryResourcePack ? "folder" : "zip");
        }
    }
}

