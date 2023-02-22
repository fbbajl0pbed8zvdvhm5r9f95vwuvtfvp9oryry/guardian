package net.minecraft.server.packs.repository;

import com.google.common.base.Functions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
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
import net.minecraft.world.flag.FeatureFlagSet;

public class PackRepository {
    private final Set<RepositorySource> sources;
    private Map<String, Pack> available = ImmutableMap.of();
    private List<Pack> selected = ImmutableList.of();

    public PackRepository(RepositorySource... repositorySources) {
        this.sources = ImmutableSet.copyOf((Object[])repositorySources);
    }

    public void reload() {
        List<String> list = (List)this.selected.stream().map(Pack::getId).collect(ImmutableList.toImmutableList());
        this.available = this.discoverAvailable();
        this.selected = this.rebuildSelected(list);
    }

    private Map<String, Pack> discoverAvailable() {
        Map<String, Pack> map = Maps.newTreeMap();
        Iterator var2 = this.sources.iterator();

        while(var2.hasNext()) {
            RepositorySource repositorySource = (RepositorySource)var2.next();
            repositorySource.loadPacks((pack) -> {
                map.put(pack.getId(), pack);
            });
        }

        return ImmutableMap.copyOf((Map)map);
    }

    public void setSelected(Collection<String> collection) {
        this.selected = this.rebuildSelected(collection);
    }

    public void addPack(String string) {
        List<Pack> list = Lists.newArrayList((Iterable)this.selected);
        list.add((Pack)this.available.get(string));
        this.selected = list;
    }

    public void removePack(String string) {
        List<Pack> list = Lists.newArrayList((Iterable)this.selected);
        list.remove(this.available.get(string));
        this.selected = list;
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
        Objects.requireNonNull(var10001);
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

    public FeatureFlagSet getRequestedFeatureFlags() {
        return (FeatureFlagSet)this.getSelectedPacks().stream().map(Pack::getRequestedFeatures).reduce(FeatureFlagSet::join).orElse(FeatureFlagSet.of());
    }

    public Collection<Pack> getSelectedPacks() {
        return this.selected;
    }

    @Nullable
    public Pack getPack(String string) {
        return (Pack)this.available.get(string);
    }

    public boolean isAvailable(String string) {
        return this.available.containsKey(string);
    }

    public List<PackResources> openAllSelected() {
        return (List)this.selected.stream().map(Pack::open).collect(ImmutableList.toImmutableList());
    }
}

