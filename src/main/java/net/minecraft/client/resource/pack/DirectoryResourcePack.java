package net.minecraft.client.resource.pack;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceNotFoundException;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

@Environment(EnvType.CLIENT)
public class DirectoryResourcePack extends CustomResourcePack {
    public DirectoryResourcePack(File file) {
        super(file);
    }

    @Override
    protected InputStream openResource(String string) throws IOException {
        File file = this.getFile(string);
        if (file == null) {
            throw new ResourceNotFoundException(this.file, string);
        } else {
            return new BufferedInputStream(new FileInputStream(file));
        }
    }

    @Override
    protected boolean hasResource(String string) {
        return this.getFile(string) != null;
    }

    @Nullable
    private File getFile(String string) {
        try {
            File file = new File(this.file, string);
            if (file.getCanonicalPath().endsWith(string) && file.isFile()) {
                return file;
            }
        } catch (IOException var3) {
        }

        return null;
    }

    @Override
    public Set<String> getNamespaces() {
        Set<String> set = Sets.newHashSet();
        File file = new File(this.file, "assets/");
        if (file.isDirectory()) {
            for (File file2 : file.listFiles(DirectoryFileFilter.DIRECTORY)) {
                String string = relativize(file, file2);
                if (string.equals(string.toLowerCase())) {
                    set.add(string.substring(0, string.length() - 1));
                } else {
                    this.warnNonLowercaseNamespace(string);
                }
            }
        }

        return set;
    }
}

