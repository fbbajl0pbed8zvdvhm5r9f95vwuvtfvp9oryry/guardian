package net.minecraft.client.resource;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1658;
import net.minecraft.client.class_1659;
import net.minecraft.client.option.GameOptions;
import net.minecraft.resource.ResourcePack;

@Environment(EnvType.CLIENT)
public class ResourcePackLoader {
    protected static final FileFilter FILE_FILTER = new class_1658();
    private final File resourcePackDir;
    public final ResourcePack defaultResourcePack;
    public final net.minecraft.util.MetadataSerializer metadataSerializer;
    private List availableResourcePacks = Lists.newArrayList();
    private List selectedResourcePacks = Lists.newArrayList();

    public ResourcePackLoader(File var1, ResourcePack var2, net.minecraft.util.MetadataSerializer var3, GameOptions var4) {
        this.resourcePackDir = var1;
        this.defaultResourcePack = var2;
        this.metadataSerializer = var3;
        this.initResourcePackDir();
        this.initResourcePacks();

        for (class_1659 var6 : this.availableResourcePacks) {
            if (var6.method_5914().equals(var4.currentTexturePackName)) {
                this.selectedResourcePacks.add(var6);
            }
        }
    }

    private void initResourcePackDir() {
        if (!this.resourcePackDir.isDirectory()) {
            this.resourcePackDir.delete();
            this.resourcePackDir.mkdirs();
        }
    }

    private List getResourcePacks() {
        return this.resourcePackDir.isDirectory() ? Arrays.asList(this.resourcePackDir.listFiles(FILE_FILTER)) : Collections.emptyList();
    }

    public void initResourcePacks() {
        ArrayList var1 = Lists.newArrayList();

        for (File var3 : this.getResourcePacks()) {
            class_1659 var4 = new class_1659(this, var3, null);
            if (!this.availableResourcePacks.contains(var4)) {
                try {
                    var4.method_5910();
                    var1.add(var4);
                } catch (Exception var6) {
                    var1.remove(var4);
                }
            } else {
                var1.add(this.availableResourcePacks.get(this.availableResourcePacks.indexOf(var4)));
            }
        }

        this.availableResourcePacks.removeAll(var1);

        for (class_1659 var8 : this.availableResourcePacks) {
            var8.method_5912();
        }

        this.availableResourcePacks = var1;
    }

    public List getAvailableResourcePacks() {
        return ImmutableList.copyOf(this.availableResourcePacks);
    }

    public List getSelectedResourcePacks() {
        return ImmutableList.copyOf(this.selectedResourcePacks);
    }

    public String method_5906() {
        return this.selectedResourcePacks.isEmpty() ? "Default" : ((class_1659)this.selectedResourcePacks.get(0)).method_5914();
    }

    public void method_5903(class_1659... var1) {
        this.selectedResourcePacks.clear();
        Collections.addAll(this.selectedResourcePacks, var1);
    }

    public File getResourcePackDir() {
        return this.resourcePackDir;
    }
}

