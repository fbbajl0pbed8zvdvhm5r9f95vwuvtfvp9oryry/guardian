package net.minecraft.resource.pack.repository;

import java.io.File;
import java.io.FileFilter;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resource.pack.DirectoryPack;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.ZippedPack;

public class DirectoryRepositorySource implements RepositorySource {
    private static final FileFilter FILTER = file -> {
        boolean bl = file.isFile() && file.getName().endsWith(".zip");
        boolean bl2 = file.isDirectory() && new File(file, "pack.mcmeta").isFile();
        return bl || bl2;
    };
    private final File directory;

    public DirectoryRepositorySource(File file) {
        this.directory = file;
    }

    @Override
    public <T extends UnopenedPack> void loadPacks(Map<String, T> map, UnopenedPack.Factory<T> factory) {
        if (!this.directory.isDirectory()) {
            this.directory.mkdirs();
        }

        File[] files = this.directory.listFiles(FILTER);
        if (files != null) {
            for (File file : files) {
                String string = "file/" + file.getName();
                T unopenedPack = UnopenedPack.create(string, false, this.getFactory(file), factory, UnopenedPack.Position.TOP);
                if (unopenedPack != null) {
                    map.put(string, unopenedPack);
                }
            }
        }
    }

    private Supplier<Pack> getFactory(File file) {
        return file.isDirectory() ? () -> new DirectoryPack(file) : () -> new ZippedPack(file);
    }
}

