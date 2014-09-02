package net.minecraft.entity.attribute;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.collection.LowercaseMap;

public class EntityAttributeContainer extends AbstractEntityAttributeContainer {
    private final Set trackedAttributes = Sets.newHashSet();
    protected final Map instancesByName = new LowercaseMap();

    public EntityAttributeInstanceImpl get(EntityAttribute var1) {
        return (EntityAttributeInstanceImpl)super.get(var1);
    }

    public EntityAttributeInstanceImpl get(String var1) {
        EntityAttributeInstance var2 = super.get(var1);
        if (var2 == null) {
            var2 = (EntityAttributeInstance)this.instancesByName.get(var1);
        }

        return (EntityAttributeInstanceImpl)var2;
    }

    @Override
    public EntityAttributeInstance register(EntityAttribute var1) {
        EntityAttributeInstance var2 = super.register(var1);
        if (var1 instanceof ClampedEntityAttribute && ((ClampedEntityAttribute)var1).getName() != null) {
            this.instancesByName.put(((ClampedEntityAttribute)var1).getName(), var2);
        }

        return var2;
    }

    @Override
    protected EntityAttributeInstance createInstance(EntityAttribute var1) {
        return new EntityAttributeInstanceImpl(this, var1);
    }

    @Override
    public void add(EntityAttributeInstance var1) {
        if (var1.getAttribute().isTracked()) {
            this.trackedAttributes.add(var1);
        }

        for (EntityAttribute var3 : this.attributeHierarchy.get(var1.getAttribute())) {
            EntityAttributeInstanceImpl var4 = this.get(var3);
            if (var4 != null) {
                var4.invalidateCache();
            }
        }
    }

    public Set getTrackedAttributes() {
        return this.trackedAttributes;
    }

    public Collection buildTrackedAttributesCollection() {
        HashSet var1 = Sets.newHashSet();

        for (EntityAttributeInstance var3 : this.values()) {
            if (var3.getAttribute().isTracked()) {
                var1.add(var3);
            }
        }

        return var1;
    }
}

