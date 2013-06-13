package net.minecraft.client.resource.pack;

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
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;

@Environment(EnvType.CLIENT)
public class ResourcePacks {
    protected static final FileFilter FILE_FILTER = new ResourcePacks__68040160();
    private final File dir;
    public final ResourcePack defaultPack;
    public final ResourceMetadataSerializerRegistry metadataSerializers;
    private List availablePacks = Lists.newArrayList();
    private List appliedPacks = Lists.newArrayList();

    public ResourcePacks(File var1, ResourcePack var2, ResourceMetadataSerializerRegistry var3, GameOptions var4) {
        this.dir = var1;
        this.defaultPack = var2;
        this.metadataSerializers = var3;
        this.mkdirs();
        this.load();

        for (ResourcePacks__Entry var6 : this.availablePacks) {
            if (var6.getName().equals(var4.skin)) {
                this.appliedPacks.add(var6);
            }
        }
    }

    private void mkdirs() {
        if (!this.dir.isDirectory()) {
            this.dir.delete();
            this.dir.mkdirs();
        }
    }

    private List collectAvailablePackFiles() {
        return this.dir.isDirectory() ? Arrays.asList(this.dir.listFiles(FILE_FILTER)) : Collections.emptyList();
    }

    public void load() {
        ArrayList var1 = Lists.newArrayList();

        for (File var3 : this.collectAvailablePackFiles()) {
            ResourcePacks__Entry var4 = new ResourcePacks__Entry(this, var3, null);
            if (!this.availablePacks.contains(var4)) {
                try {
                    var4.load();
                    var1.add(var4);
                } catch (Exception var6) {
                    var1.remove(var4);
                }
            } else {
                var1.add(this.availablePacks.get(this.availablePacks.indexOf(var4)));
            }
        }

        this.availablePacks.removeAll(var1);

        for (ResourcePacks__Entry var8 : this.availablePacks) {
            var8.close();
        }

        this.availablePacks = var1;
    }

    public List getAvailable() {
        return ImmutableList.copyOf(this.availablePacks);
    }

    public List getApplied() {
        return ImmutableList.copyOf(this.appliedPacks);
    }

    public String getTopAppliedName() {
        return this.appliedPacks.isEmpty() ? "Default" : ((ResourcePacks__Entry)this.appliedPacks.get(0)).getName();
    }

    public void apply(ResourcePacks__Entry... var1) {
        this.appliedPacks.clear();
        Collections.addAll(this.appliedPacks, var1);
    }

    public File getDirectory() {
        return this.dir;
    }
}

