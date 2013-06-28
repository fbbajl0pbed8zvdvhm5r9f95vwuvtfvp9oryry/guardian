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
        if (this.instancesById.containsKey(var1.getId())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        EntityAttributeInstanceImpl var2 = new EntityAttributeInstanceImpl(this, var1);
        this.instancesById.put(var1.getId(), var2);
        if (var1 instanceof ClampedEntityAttribute && ((ClampedEntityAttribute)var1).getName() != null) {
            this.instancesByName.put(((ClampedEntityAttribute)var1).getName(), var2);
        }

        this.instancesByKey.put(var1, var2);
        return var2;
    }

    @Override
    public void method_6208(EntityAttributeInstanceImpl var1) {
        if (var1.getAttribute().isTracked()) {
            this.trackedAttributes.add(var1);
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

