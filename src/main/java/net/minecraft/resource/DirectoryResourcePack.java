package net.minecraft.resource;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

@Environment(EnvType.CLIENT)
public class DirectoryResourcePack extends AbstractFileResourcePack {
    public DirectoryResourcePack(File var1) {
        super(var1);
    }

    @Override
    protected InputStream openFile(String var1) {
        return new BufferedInputStream(new FileInputStream(new File(this.base, var1)));
    }

    @Override
    protected boolean containsFile(String var1) {
        return new File(this.base, var1).isFile();
    }

    @Override
    public Set getNamespaces() {
        HashSet var1 = Sets.newHashSet();
        File var2 = new File(this.base, "assets/");
        if (var2.isDirectory()) {
            for (File var6 : var2.listFiles(DirectoryFileFilter.DIRECTORY)) {
                String var7 = relativize(var2, var6);
                if (!var7.equals(var7.toLowerCase())) {
                    this.warnNonLowercaseNamespace(var7);
                } else {
                    var1.add(var7.substring(0, var7.length() - 1));
                }
            }
        }

        return var1;
    }
}

