package net.minecraft.world.chunk;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import gnu.trove.map.hash.TIntObjectHashMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.Entity;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.ClassUtils.Interfaces;

public class EntityList extends AbstractSet {
    private final Map byUuid = Maps.newHashMap();
    private final Multimap byType = HashMultimap.create();
    private final TIntObjectHashMap byId = new TIntObjectHashMap();
    private final Set types = Sets.newIdentityHashSet();

    public EntityList() {
        this.addType(Entity.class);
    }

    public void addType(Class var1) {
        this.types.add(var1);

        for (Entity var3 : this) {
            if (var1.isAssignableFrom(var3.getClass())) {
                this.byType.put(var1, var3);
            }
        }
    }

    protected Class findOrThrow(Class var1) {
        for (Class var3 : ClassUtils.hierarchy(var1, Interfaces.INCLUDE)) {
            if (this.types.contains(var3)) {
                if (var3 == Entity.class) {
                    this.addType(var1);
                }

                return var3;
            }
        }

        throw new IllegalArgumentException("Don't know how to search for " + var1);
    }

    public boolean add(Entity var1) {
        this.byUuid.put(var1.getUuid(), var1);
        this.byId.put(var1.getNetworkId(), var1);

        for (Class var3 : this.types) {
            if (var3.isAssignableFrom(var1.getClass())) {
                this.byType.put(var3, var1);
            }
        }

        return true;
    }

    @Override
    public boolean remove(Object var1) {
        if (var1 instanceof Entity) {
            Entity var2 = (Entity)var1;
            boolean var3 = this.byUuid.remove(var2.getUuid()) != null;
            if (var3) {
                this.byId.remove(var2.getNetworkId());

                for (Class var5 : this.types) {
                    if (var5.isAssignableFrom(var2.getClass())) {
                        this.byType.remove(var5, var2);
                    }
                }
            }

            return var3;
        } else {
            throw new IllegalArgumentException("Object " + var1 + " is not an Entity");
        }
    }

    public Iterable find(Class var1) {
        return new EntityList__59550651(this, var1);
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = this.byType.get(Entity.class).iterator();
        return new EntityList__97336359(this, var1);
    }

    @Override
    public int size() {
        return this.byType.get(Entity.class).size();
    }
}

