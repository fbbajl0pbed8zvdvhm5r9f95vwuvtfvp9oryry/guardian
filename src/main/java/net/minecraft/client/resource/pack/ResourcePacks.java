package net.minecraft.client.resource.pack;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.PackCompatibility;
import net.minecraft.resource.pack.ZippedPack;
import net.minecraft.resource.pack.metadata.PackMetadataSection;
import net.minecraft.resource.pack.repository.RepositorySource;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.HttpUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourcePacks implements RepositorySource {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private final BuiltInPack defaultPack;
    private final File serverPackDir;
    private final ReentrantLock lock = new ReentrantLock();
    private final AssetIndex f_83040479;
    @Nullable
    private CompletableFuture<?> serverPackFuture;
    @Nullable
    private UnopenedResourcePack serverPack;

    public ResourcePacks(File file, AssetIndex assetIndex) {
        this.serverPackDir = file;
        this.f_83040479 = assetIndex;
        this.defaultPack = new BuiltInResourcePack(assetIndex);
    }

    @Override
    public <T extends UnopenedPack> void loadPacks(Map<String, T> map, UnopenedPack.Factory<T> factory) {
        T unopenedPack = UnopenedPack.create("vanilla", true, () -> this.defaultPack, factory, UnopenedPack.Position.BOTTOM);
        if (unopenedPack != null) {
            map.put("vanilla", unopenedPack);
        }

        if (this.serverPack != null) {
            map.put("server", (T)this.serverPack);
        }

        File file = this.f_83040479.getFile(new Identifier("resourcepacks/programmer_art.zip"));
        if (file != null && file.isFile()) {
            T unopenedPack2 = UnopenedPack.create("programer_art", false, () -> new ZippedPack(file) {
                @Override
                public String getName() {
                    return "Programmer Art";
                }
            }, factory, UnopenedPack.Position.TOP);
            if (unopenedPack2 != null) {
                map.put("programer_art", unopenedPack2);
            }
        }
    }

    public BuiltInPack getDefaultPack() {
        return this.defaultPack;
    }

    public static Map<String, String> getDownloadHeaders() {
        Map<String, String> map = Maps.newHashMap();
        map.put("X-Minecraft-Username", Minecraft.getInstance().getSession().getUsername());
        map.put("X-Minecraft-UUID", Minecraft.getInstance().getSession().getUuid());
        map.put("X-Minecraft-Version", SharedConstants.m_66841122().m_95938431());
        map.put("X-Minecraft-Pack-Format", String.valueOf(SharedConstants.m_66841122().m_68482527()));
        map.put("User-Agent", "Minecraft Java/" + SharedConstants.m_66841122().m_95938431());
        return map;
    }

    public CompletableFuture<?> downloadServerPack(String string, String string2) {
        String string3 = DigestUtils.sha1Hex(string);
        String string4 = SHA1.matcher(string2).matches() ? string2 : "";
        File file = new File(this.serverPackDir, string3);
        this.lock.lock();

        try {
            this.removeServerPack();
            if (file.exists()) {
                if (this.checkHash(string4, file)) {
                    return this.applyServerPack(file);
                }

                LOGGER.warn("Deleting file {}", file);
                FileUtils.deleteQuietly(file);
            }

            this.clearOldDownloads();
            ProgressScreen progressScreen = new ProgressScreen();
            Map<String, String> map = getDownloadHeaders();
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.submitAsync(() -> minecraft.openScreen(progressScreen)).join();
            this.serverPackFuture = HttpUtil.downloadServerResourcePack(file, string, map, 52428800, progressScreen, minecraft.getNetworkProxy())
                .whenComplete((object, throwable) -> {
                    if (throwable == null) {
                        if (this.checkHash(string4, file)) {
                            this.applyServerPack(file);
                        } else {
                            LOGGER.warn("Deleting file {}", file);
                            FileUtils.deleteQuietly(file);
                        }
                    } else {
                        FileUtils.deleteQuietly(file);
                    }
                });
            return this.serverPackFuture;
        } finally {
            this.lock.unlock();
        }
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

    private boolean checkHash(String string, File file) {
        try {
            String string2 = DigestUtils.sha1Hex(new FileInputStream(file));
            if (string.isEmpty()) {
                LOGGER.info("Found file {} without verification hash", file);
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

    private void clearOldDownloads() {
        try {
            List<File> list = Lists.newArrayList(FileUtils.listFiles(this.serverPackDir, TrueFileFilter.TRUE, null));
            list.sort(LastModifiedFileComparator.LASTMODIFIED_REVERSE);
            int i = 0;

            for (File file : list) {
                if (i++ >= 10) {
                    LOGGER.info("Deleting old server resource pack {}", file.getName());
                    FileUtils.deleteQuietly(file);
                }
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.error("Error while deleting old server resource pack : {}", illegalArgumentException.getMessage());
        }
    }

    public CompletableFuture<Object> applyServerPack(File file) {
        PackMetadataSection packMetadataSection = null;
        NativeImage nativeImage = null;

        try (ZippedPack zippedPack = new ZippedPack(file)) {
            packMetadataSection = zippedPack.getMetadataSection(PackMetadataSection.SERIALIZER);

            try (InputStream inputStream = zippedPack.getRootResource("pack.png")) {
                nativeImage = NativeImage.read(inputStream);
            } catch (IOException | IllegalArgumentException var36) {
            }
        } catch (IOException var39) {
        }

        if (packMetadataSection == null) {
            CompletableFuture<Object> completableFuture = new CompletableFuture<>();
            completableFuture.completeExceptionally(new RuntimeException("Invalid resourcepack"));
            return completableFuture;
        } else {
            this.serverPack = new UnopenedResourcePack(
                "server",
                true,
                () -> new ZippedPack(file),
                new TranslatableText("resourcePack.server.name"),
                packMetadataSection.getDescription(),
                PackCompatibility.of(packMetadataSection.getFormat()),
                UnopenedPack.Position.TOP,
                true,
                nativeImage
            );
            return Minecraft.getInstance().reloadResourcesAsync();
        }
    }
}

