package net.minecraft.client.resource.pack;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceNotFoundException;

@Environment(EnvType.CLIENT)
public class ZippedResourcePack extends CustomResourcePack implements Closeable {
    public static final Splitter TYPE_NAMESPACE_SPLITTER = Splitter.on('/').omitEmptyStrings().limit(3);
    private ZipFile zip;

    public ZippedResourcePack(File file) {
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
    public Set<String> getNamespaces() {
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
            if (string.startsWith("assets/")) {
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
    public void close() throws IOException {
        if (this.zip != null) {
            this.zip.close();
            this.zip = null;
        }
    }
}

