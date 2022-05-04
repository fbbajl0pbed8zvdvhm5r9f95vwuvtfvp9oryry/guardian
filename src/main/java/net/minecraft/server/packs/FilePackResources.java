package net.minecraft.server.packs;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class FilePackResources extends AbstractPackResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Splitter SPLITTER = Splitter.on('/').omitEmptyStrings().limit(3);
    @Nullable
    private ZipFile zipFile;

    public FilePackResources(File file) {
        super(file);
    }

    private ZipFile getOrCreateZipFile() throws IOException {
        if (this.zipFile == null) {
            this.zipFile = new ZipFile(this.file);
        }

        return this.zipFile;
    }

    protected InputStream getResource(String string) throws IOException {
        ZipFile zipFile = this.getOrCreateZipFile();
        ZipEntry zipEntry = zipFile.getEntry(string);
        if (zipEntry == null) {
            throw new ResourcePackFileNotFoundException(this.file, string);
        } else {
            return zipFile.getInputStream(zipEntry);
        }
    }

    public boolean hasResource(String string) {
        try {
            return this.getOrCreateZipFile().getEntry(string) != null;
        } catch (IOException var3) {
            return false;
        }
    }

    public Set<String> getNamespaces(PackType packType) {
        ZipFile zipFile2;
        try {
            zipFile2 = this.getOrCreateZipFile();
        } catch (IOException var9) {
            return Collections.emptySet();
        }

        Enumeration<? extends ZipEntry> enumeration = zipFile2.entries();
        Set<String> set = Sets.newHashSet();

        while(enumeration.hasMoreElements()) {
            ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
            String string = zipEntry.getName();
            if (string.startsWith(packType.getDirectory() + "/")) {
                List<String> list = Lists.newArrayList(SPLITTER.split(string));
                if (list.size() > 1) {
                    String string2 = (String)list.get(1);
                    if (string2.equals(string2.toLowerCase(Locale.ROOT))) {
                        set.add(string2);
                    } else {
                        this.logWarning(string2);
                    }
                }
            }
        }

        return set;
    }

    protected void finalize() throws Throwable {
        this.close();
        super.finalize();
    }

    public void close() {
        if (this.zipFile != null) {
            IOUtils.closeQuietly((Closeable)this.zipFile);
            this.zipFile = null;
        }

    }

    public Collection<ResourceLocation> getResources(PackType packType, String string, String string2, Predicate<ResourceLocation> predicate) {
        ZipFile zipFile2;
        try {
            zipFile2 = this.getOrCreateZipFile();
        } catch (IOException var14) {
            return Collections.emptySet();
        }

        Enumeration<? extends ZipEntry> enumeration = zipFile2.entries();
        List<ResourceLocation> list = Lists.newArrayList();
        String var10000 = packType.getDirectory();
        String string3 = var10000 + "/" + string + "/";
        String string4 = string3 + string2 + "/";

        while(enumeration.hasMoreElements()) {
            ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
            if (!zipEntry.isDirectory()) {
                String string5 = zipEntry.getName();
                if (!string5.endsWith(".mcmeta") && string5.startsWith(string4)) {
                    String string6 = string5.substring(string3.length());
                    ResourceLocation resourceLocation = ResourceLocation.tryBuild(string, string6);
                    if (resourceLocation == null) {
                        LOGGER.warn((String)"Invalid path in datapack: {}:{}, ignoring", (Object)string, (Object)string6);
                    } else if (predicate.test(resourceLocation)) {
                        list.add(resourceLocation);
                    }
                }
            }
        }

        return list;
    }
}

