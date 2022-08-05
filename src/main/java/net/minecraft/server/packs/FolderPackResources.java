package net.minecraft.server.packs;

import com.google.common.base.CharMatcher;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ResourceLocationException;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.io.filefilter.DirectoryFileFilter;
import org.slf4j.Logger;

public class FolderPackResources extends AbstractPackResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean ON_WINDOWS = Util.getPlatform() == Util.OS.WINDOWS;
    private static final CharMatcher BACKSLASH_MATCHER = CharMatcher.is('\\');

    public FolderPackResources(File file) {
        super(file);
    }

    public static boolean validatePath(File path, String filename) throws IOException {
        String string = path.getCanonicalPath();
        if (ON_WINDOWS) {
            string = BACKSLASH_MATCHER.replaceFrom(string, '/');
        }

        return string.endsWith(filename);
    }

    @Override
    protected InputStream getResource(String resourcePath) throws IOException {
        File file = this.getFile(resourcePath);
        if (file == null) {
            throw new ResourcePackFileNotFoundException(this.file, resourcePath);
        } else {
            return new FileInputStream(file);
        }
    }

    @Override
    protected boolean hasResource(String resourcePath) {
        return this.getFile(resourcePath) != null;
    }

    @Nullable
    private File getFile(String filename) {
        try {
            File file = new File(this.file, filename);
            if (file.isFile() && validatePath(file, filename)) {
                return file;
            }
        } catch (IOException var3) {
        }

        return null;
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        Set<String> set = Sets.newHashSet();
        File file = new File(this.file, type.getDirectory());
        File[] files = file.listFiles(DirectoryFileFilter.DIRECTORY);
        if (files != null) {
            for (File file2 : files) {
                String string = getRelativePath(file, file2);
                if (string.equals(string.toLowerCase(Locale.ROOT))) {
                    set.add(string.substring(0, string.length() - 1));
                } else {
                    this.logWarning(string);
                }
            }
        }

        return set;
    }

    @Override
    public void close() {
    }

    @Override
    public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, Predicate<ResourceLocation> filter) {
        File file = new File(this.file, type.getDirectory());
        List<ResourceLocation> list = Lists.newArrayList();
        this.listResources(new File(new File(file, namespace), path), namespace, list, path + "/", filter);
        return list;
    }

    private void listResources(File directory, String namespace, List<ResourceLocation> list, String string, Predicate<ResourceLocation> predicate) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    this.listResources(file, namespace, list, string + file.getName() + "/", predicate);
                } else if (!file.getName().endsWith(".mcmeta")) {
                    try {
                        String string2 = string + file.getName();
                        ResourceLocation resourceLocation = ResourceLocation.tryBuild(namespace, string2);
                        if (resourceLocation == null) {
                            LOGGER.warn("Invalid path in datapack: {}:{}, ignoring", namespace, string2);
                        } else if (predicate.test(resourceLocation)) {
                            list.add(resourceLocation);
                        }
                    } catch (ResourceLocationException resourceLocationException) {
                        LOGGER.error(resourceLocationException.getMessage());
                    }
                }
            }
        }
    }
}

