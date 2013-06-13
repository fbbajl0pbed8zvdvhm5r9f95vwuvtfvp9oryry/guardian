package net.minecraft.client.resource.pack;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DirectoryResourcePack extends CustomResourcePack {
    private static final FileFilter DIRECTORY_FILTER = new DirectoryResourcePack__13202066();

    public DirectoryResourcePack(File var1) {
        super(var1);
    }

    @Override
    protected InputStream openResource(String var1) {
        return new BufferedInputStream(new FileInputStream(new File(this.file, var1)));
    }

    @Override
    protected boolean hasResource(String var1) {
        return new File(this.file, var1).isFile();
    }

    @Override
    public List getNamespaces() {
        ArrayList var1 = Lists.newArrayList();
        File var2 = new File(this.file, "assets/");
        if (var2.isDirectory()) {
            for (File var6 : var2.listFiles(DIRECTORY_FILTER)) {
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

