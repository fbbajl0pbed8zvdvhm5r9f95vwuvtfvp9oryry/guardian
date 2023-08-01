package net.minecraft.server.packs;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

public class CompositePackResources implements PackResources {
    private final PackResources primaryPackResources;
    private final List<PackResources> packResourcesStack;

    public CompositePackResources(PackResources packResources, List<PackResources> list) {
        this.primaryPackResources = packResources;
        List<PackResources> list2 = new ArrayList(list.size() + 1);
        list2.addAll(Lists.reverse(list));
        list2.add(packResources);
        this.packResourcesStack = List.copyOf(list2);
    }

    @Nullable
    public IoSupplier<InputStream> getRootResource(String... strings) {
        return this.primaryPackResources.getRootResource(strings);
    }

    @Nullable
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation resourceLocation) {
        Iterator var3 = this.packResourcesStack.iterator();

        IoSupplier ioSupplier;
        do {
            if (!var3.hasNext()) {
                return null;
            }

            PackResources packResources = (PackResources)var3.next();
            ioSupplier = packResources.getResource(packType, resourceLocation);
        } while(ioSupplier == null);

        return ioSupplier;
    }

    public void listResources(PackType packType, String string, String string2, PackResources.ResourceOutput resourceOutput) {
        Map<ResourceLocation, IoSupplier<InputStream>> map = new HashMap();
        Iterator var6 = this.packResourcesStack.iterator();

        while(var6.hasNext()) {
            PackResources packResources = (PackResources)var6.next();
            Objects.requireNonNull(map);
            packResources.listResources(packType, string, string2, map::putIfAbsent);
        }

        map.forEach(resourceOutput);
    }

    public Set<String> getNamespaces(PackType packType) {
        Set<String> set = new HashSet();
        Iterator var3 = this.packResourcesStack.iterator();

        while(var3.hasNext()) {
            PackResources packResources = (PackResources)var3.next();
            set.addAll(packResources.getNamespaces(packType));
        }

        return set;
    }

    @Nullable
    public <T> T getMetadataSection(MetadataSectionSerializer<T> metadataSectionSerializer) throws IOException {
        return this.primaryPackResources.getMetadataSection(metadataSectionSerializer);
    }

    public String packId() {
        return this.primaryPackResources.packId();
    }

    public boolean isBuiltin() {
        return this.primaryPackResources.isBuiltin();
    }

    public void close() {
        this.packResourcesStack.forEach(PackResources::close);
    }
}

