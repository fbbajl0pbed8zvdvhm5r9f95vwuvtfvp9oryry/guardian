package net.minecraft.client.resource.pack;

import com.google.common.base.CharMatcher;
import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceNotFoundException;
import net.minecraft.util.Utils;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

@Environment(EnvType.CLIENT)
public class DirectoryResourcePack extends CustomResourcePack {
    private static final boolean IS_WINDOWS = Utils.getOS() == Utils.OS.WINDOWS;
    private static final CharMatcher BACKSLASH_MATCHER = CharMatcher.is('\\');

    public DirectoryResourcePack(File file) {
        super(file);
    }

    protected static boolean isValidPath(File file, String string) throws IOException {
        String string2 = file.getCanonicalPath();
        if (IS_WINDOWS) {
            string2 = BACKSLASH_MATCHER.replaceFrom(string2, '/');
        }

        return string2.endsWith(string);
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
            if (file.isFile() && isValidPath(file, string)) {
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
                if (string.equals(string.toLowerCase(Locale.ROOT))) {
                    set.add(string.substring(0, string.length() - 1));
                } else {
                    this.warnNonLowercaseNamespace(string);
                }
            }
        }

        return set;
    }
}

