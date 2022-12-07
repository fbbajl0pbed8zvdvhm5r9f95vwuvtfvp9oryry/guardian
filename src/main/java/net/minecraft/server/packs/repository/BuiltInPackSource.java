package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

public abstract class BuiltInPackSource implements RepositorySource {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String VANILLA_ID = "vanilla";
    private final PackType packType;
    private final VanillaPackResources vanillaPack;
    private final ResourceLocation packDir;

    public BuiltInPackSource(PackType packType, VanillaPackResources vanillaType, ResourceLocation packDir) {
        this.packType = packType;
        this.vanillaPack = vanillaType;
        this.packDir = packDir;
    }

    @Override
    public void loadPacks(Consumer<Pack> onLoad) {
        Pack pack = this.createVanillaPack(this.vanillaPack);
        if (pack != null) {
            onLoad.accept(pack);
        }

        this.listBundledPacks(onLoad);
    }

    @Nullable
    protected abstract Pack createVanillaPack(PackResources resources);

    protected abstract Component getPackTitle(String id);

    public VanillaPackResources getVanillaPack() {
        return this.vanillaPack;
    }

    private void listBundledPacks(Consumer<Pack> consumer) {
        Map<String, Function<String, Pack>> map = new HashMap<>();
        this.populatePackList(map::put);
        map.forEach((string, function) -> {
            Pack pack = function.apply(string);
            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }

    protected void populatePackList(BiConsumer<String, Function<String, Pack>> biConsumer) {
        this.vanillaPack.listRawPaths(this.packType, this.packDir, path -> this.discoverPacksInPath(path, biConsumer));
    }

    protected void discoverPacksInPath(@Nullable Path directoryPath, BiConsumer<String, Function<String, Pack>> biConsumer) {
        if (directoryPath != null && Files.isDirectory(directoryPath)) {
            try {
                FolderRepositorySource.discoverPacks(
                    directoryPath,
                    true,
                    (path, resourcesSupplier) -> biConsumer.accept(
                        pathToId(path), string -> this.createBuiltinPack(string, resourcesSupplier, this.getPackTitle(string))
                    )
                );
            } catch (IOException iOException) {
                LOGGER.warn("Failed to discover packs in {}", directoryPath, iOException);
            }
        }
    }

    private static String pathToId(Path path) {
        return StringUtils.removeEnd(path.getFileName().toString(), ".zip");
    }

    @Nullable
    protected abstract Pack createBuiltinPack(String string, Pack.ResourcesSupplier resourcesSupplier, Component component);
}

