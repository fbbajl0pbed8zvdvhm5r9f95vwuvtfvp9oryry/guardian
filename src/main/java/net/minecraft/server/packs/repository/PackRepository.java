package net.minecraft.server.packs.repository;

import com.google.common.base.Functions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;

public class PackRepository implements AutoCloseable {
    private final Set<RepositorySource> sources;
    private Map<String, Pack> available;
    private List<Pack> selected;
    private final Pack.PackConstructor constructor;

    public PackRepository(Pack.PackConstructor packConstructor, RepositorySource... repositorySources) {
        this.available = ImmutableMap.of();
        this.selected = ImmutableList.of();
        this.constructor = packConstructor;
        this.sources = ImmutableSet.copyOf((Object[])repositorySources);
    }

    public PackRepository(PackType packType, RepositorySource... repositorySources) {
        this((string, component, bl, supplier, packMetadataSection, position, packSource) -> {
            return new Pack(string, component, bl, supplier, packMetadataSection, packType, position, packSource);
        }, repositorySources);
    }

    public void reload() {
        List<String> list = (List)this.selected.stream().map(Pack::getId).collect(ImmutableList.toImmutableList());
        this.close();
        this.available = this.discoverAvailable();
        this.selected = this.rebuildSelected(list);
    }

    private Map<String, Pack> discoverAvailable() {
        Map<String, Pack> map = Maps.newTreeMap();
        Iterator var2 = this.sources.iterator();

        while(var2.hasNext()) {
            RepositorySource repositorySource = (RepositorySource)var2.next();
            repositorySource.loadPacks((pack) -> {
                Pack var10000 = (Pack)map.put(pack.getId(), pack);
            }, this.constructor);
        }

        return ImmutableMap.copyOf((Map)map);
    }

    public void setSelected(Collection<String> collection) {
        this.selected = this.rebuildSelected(collection);
    }

    private List<Pack> rebuildSelected(Collection<String> collection) {
        List<Pack> list = (List)this.getAvailablePacks(collection).collect(Collectors.toList());
        Iterator var3 = this.available.values().iterator();

        while(var3.hasNext()) {
            Pack pack = (Pack)var3.next();
            if (pack.isRequired() && !list.contains(pack)) {
                pack.getDefaultPosition().insert(list, pack, Functions.identity(), false);
            }
        }

        return ImmutableList.copyOf((Collection)list);
    }

    private Stream<Pack> getAvailablePacks(Collection<String> collection) {
        Stream var10000 = collection.stream();
        Map var10001 = this.available;
        var10001.getClass();
        return var10000.map(var10001::get).filter(Objects::nonNull);
    }

    public Collection<String> getAvailableIds() {
        return this.available.keySet();
    }

    public Collection<Pack> getAvailablePacks() {
        return this.available.values();
    }

    public Collection<String> getSelectedIds() {
        return (Collection)this.selected.stream().map(Pack::getId).collect(ImmutableSet.toImmutableSet());
    }

    public Collection<Pack> getSelectedPacks() {
        return this.selected;
    }

    @Nullable
    public Pack getPack(String string) {
        return (Pack)this.available.get(string);
    }

    public void close() {
        this.available.values().forEach(Pack::close);
    }

    public boolean isAvailable(String string) {
        return this.available.containsKey(string);
    }

    public List<PackResources> openAllSelected() {
        return (List)this.selected.stream().map(Pack::open).collect(ImmutableList.toImmutableList());
    }
}

