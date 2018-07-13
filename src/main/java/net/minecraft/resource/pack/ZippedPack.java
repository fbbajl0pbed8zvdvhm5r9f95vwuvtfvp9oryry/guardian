package net.minecraft.resource.pack;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import net.minecraft.resource.Identifier;
import net.minecraft.resource.ResourceNotFoundException;
import org.apache.commons.io.IOUtils;

public class ZippedPack extends CustomPack {
    public static final Splitter TYPE_NAMESPACE_SPLITTER = Splitter.on('/').omitEmptyStrings().limit(3);
    private ZipFile zip;

    public ZippedPack(File file) {
        super(file);
    }

    private ZipFile openZip() throws IOException {
        if (this.zip == null) {
            this.zip = new ZipFile(this.file);
        }

        return this.zip;
    }

    @Override
    protected InputStream openResource(String string) throws IOException {
        ZipFile zipFile = this.openZip();
        ZipEntry zipEntry = zipFile.getEntry(string);
        if (zipEntry == null) {
            throw new ResourceNotFoundException(this.file, string);
        } else {
            return zipFile.getInputStream(zipEntry);
        }
    }

    @Override
    public boolean hasResource(String string) {
        try {
            return this.openZip().getEntry(string) != null;
        } catch (IOException iOException) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        ZipFile zipFile;
        try {
            zipFile = this.openZip();
        } catch (IOException iOException) {
            return Collections.emptySet();
        }

        Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
        Set<String> set = Sets.newHashSet();

        while (enumeration.hasMoreElements()) {
            ZipEntry zipEntry = enumeration.nextElement();
            String string = zipEntry.getName();
            if (string.startsWith(packType.getDirectory() + "/")) {
                List<String> list = Lists.newArrayList(TYPE_NAMESPACE_SPLITTER.split(string));
                if (list.size() > 1) {
                    String string2 = list.get(1);
                    if (string2.equals(string2.toLowerCase(Locale.ROOT))) {
                        set.add(string2);
                    } else {
                        this.warnNonLowercaseNamespace(string2);
                    }
                }
            }
        }

        return set;
    }

    @Override
    protected void finalize() throws Throwable {
        this.close();
        super.finalize();
    }

    @Override
    public void close() {
        if (this.zip != null) {
            IOUtils.closeQuietly(this.zip);
            this.zip = null;
        }
    }

    @Override
    public Collection<Identifier> findResources(PackType packType, String string, int i, Predicate<String> predicate) {
        ZipFile zipFile;
        try {
            zipFile = this.openZip();
        } catch (IOException iOException) {
            return Collections.emptySet();
        }

        Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
        List<Identifier> list = Lists.newArrayList();
        String string2 = packType.getDirectory() + "/";

        while (enumeration.hasMoreElements()) {
            ZipEntry zipEntry = enumeration.nextElement();
            if (!zipEntry.isDirectory() && zipEntry.getName().startsWith(string2)) {
                String string3 = zipEntry.getName().substring(string2.length());
                if (!string3.endsWith(".mcmeta")) {
                    int j = string3.indexOf(47);
                    if (j >= 0) {
                        String string4 = string3.substring(j + 1);
                        if (string4.startsWith(string + "/")) {
                            String[] strings = string4.substring(string.length() + 2).split("/");
                            if (strings.length >= i + 1 && predicate.test(string4)) {
                                String string5 = string3.substring(0, j);
                                list.add(new Identifier(string5, string4));
                            }
                        }
                    }
                }
            }
        }

        return list;
    }
}

