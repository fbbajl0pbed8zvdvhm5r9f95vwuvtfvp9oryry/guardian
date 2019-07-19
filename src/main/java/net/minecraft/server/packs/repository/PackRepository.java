package net.minecraft.server.packs.repository;

import com.google.common.base.Functions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class PackRepository<T extends UnopenedPack> implements AutoCloseable {
    private final Set<RepositorySource> sources = Sets.newHashSet();
    private final Map<String, T> available = Maps.newLinkedHashMap();
    private final List<T> selected = Lists.newLinkedList();
    private final UnopenedPack.UnopenedPackConstructor<T> constructor;

    public PackRepository(UnopenedPack.UnopenedPackConstructor<T> unopenedPackConstructor) {
        this.constructor = unopenedPackConstructor;
    }

    public void reload() {
        this.close();
        Set<String> set = (Set)this.selected.stream().map(UnopenedPack::getId).collect(Collectors.toCollection(LinkedHashSet::new));
        this.available.clear();
        this.selected.clear();
        Iterator var2 = this.sources.iterator();

        while(var2.hasNext()) {
            RepositorySource repositorySource = (RepositorySource)var2.next();
            repositorySource.loadPacks(this.available, this.constructor);
        }

        this.sortAvailable();
        List var10000 = this.selected;
        Stream var10001 = set.stream();
        Map var10002 = this.available;
        var10002.getClass();
        var10000.addAll((Collection)var10001.map(var10002::get).filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new)));
        var2 = this.available.values().iterator();

        while(var2.hasNext()) {
            T unopenedPack = (UnopenedPack)var2.next();
            if (unopenedPack.isRequired() && !this.selected.contains(unopenedPack)) {
                unopenedPack.getDefaultPosition().insert(this.selected, unopenedPack, Functions.identity(), false);
            }
        }

    }

    private void sortAvailable() {
        List<Map.Entry<String, T>> list = Lists.newArrayList((Iterable)this.available.entrySet());
        this.available.clear();
        list.stream().sorted(Entry.comparingByKey()).forEachOrdered((entry) -> {
            UnopenedPack var10000 = (UnopenedPack)this.available.put(entry.getKey(), entry.getValue());
        });
    }

    public void setSelected(Collection<T> collection) {
        this.selected.clear();
        this.selected.addAll(collection);
        Iterator var2 = this.available.values().iterator();

        while(var2.hasNext()) {
            T unopenedPack = (UnopenedPack)var2.next();
            if (unopenedPack.isRequired() && !this.selected.contains(unopenedPack)) {
                unopenedPack.getDefaultPosition().insert(this.selected, unopenedPack, Functions.identity(), false);
            }
        }

    }

    public Collection<T> getAvailable() {
        return this.available.values();
    }

    public Collection<T> getUnselected() {
        Collection<T> collection = Lists.newArrayList((Iterable)this.available.values());
        collection.removeAll(this.selected);
        return collection;
    }

    public Collection<T> getSelected() {
        return this.selected;
    }

    @Nullable
    public T getPack(String string) {
        return (UnopenedPack)this.available.get(string);
    }

    public void addSource(RepositorySource repositorySource) {
        this.sources.add(repositorySource);
    }

    public void close() {
        this.available.values().forEach(UnopenedPack::close);
    }
}

