package net.minecraft.client.resource.pack;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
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
import net.minecraft.util.Utils;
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
        map.put("X-Minecraft-Version", SharedConstants.m_66841122().getName());
        map.put("X-Minecraft-Version-ID", SharedConstants.m_66841122().getId());
        map.put("X-Minecraft-Pack-Format", String.valueOf(SharedConstants.m_66841122().getPackVersion()));
        map.put("User-Agent", "Minecraft Java/" + SharedConstants.m_66841122().getName());
        return map;
    }

    public CompletableFuture<?> downloadServerPack(String string, String string2) {
        String string3 = DigestUtils.sha1Hex(string);
        String string4 = SHA1.matcher(string2).matches() ? string2 : "";
        this.lock.lock();

        try {
            this.removeServerPack();
            this.clearOldDownloads();
            File file = new File(this.serverPackDir, string3);
            CompletableFuture<?> completableFuture;
            if (file.exists()) {
                completableFuture = CompletableFuture.completedFuture("");
            } else {
                ProgressScreen progressScreen = new ProgressScreen();
                Map<String, String> map = getDownloadHeaders();
                Minecraft minecraft = Minecraft.getInstance();
                minecraft.executeBlocking(() -> minecraft.openScreen(progressScreen));
                completableFuture = HttpUtil.downloadServerResourcePack(file, string, map, 52428800, progressScreen, minecraft.getNetworkProxy());
            }

            this.serverPackFuture = completableFuture.<Void>thenCompose(
                    object -> !this.checkHash(string4, file)
                        ? Utils.m_36221414(new RuntimeException("Hash check failure for file " + file + ", see log"))
                        : this.applyServerPack(file)
                )
                .whenComplete((void_, throwable) -> {
                    if (throwable != null) {
                        LOGGER.warn("Pack application failed: {}, deleting file {}", throwable.getMessage(), file);
                        m_11649395(file);
                    }
                });
            return this.serverPackFuture;
        } finally {
            this.lock.unlock();
        }
    }

    private static void m_11649395(File file) {
        try {
            Files.delete(file.toPath());
        } catch (IOException iOException) {
            LOGGER.warn("Failed to delete file {}: {}", file, iOException.getMessage());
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
            String string2;
            try (FileInputStream fileInputStream = new FileInputStream(file)) {
                string2 = DigestUtils.sha1Hex(fileInputStream);
            }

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

    public CompletableFuture<Void> applyServerPack(File file) {
        PackMetadataSection packMetadataSection = null;
        NativeImage nativeImage = null;
        String string = null;

        try (ZippedPack zippedPack = new ZippedPack(file)) {
            packMetadataSection = zippedPack.getMetadataSection(PackMetadataSection.SERIALIZER);

            try (InputStream inputStream = zippedPack.getRootResource("pack.png")) {
                nativeImage = NativeImage.read(inputStream);
            } catch (IOException | IllegalArgumentException exception) {
                LOGGER.info("Could not read pack.png: {}", exception.getMessage());
            }
        } catch (IOException iOException) {
            string = iOException.getMessage();
        }

        if (string != null) {
            return Utils.m_36221414(new RuntimeException(String.format("Invalid resourcepack at %s: %s", file, string)));
        }

        LOGGER.info("Applying server pack {}", file);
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

