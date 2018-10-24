package net.minecraft.entity.living.attribute;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.util.LowercaseMap;

public abstract class AbstractEntityAttributeContainer {
    protected final Map<EntityAttribute, EntityAttributeInstance> byType = Maps.newHashMap();
    protected final Map<String, EntityAttributeInstance> byName = new LowercaseMap<>();
    protected final Multimap<EntityAttribute, EntityAttribute> byParent = HashMultimap.create();

    @Nullable
    public EntityAttributeInstance get(EntityAttribute entityAttribute) {
        return this.byType.get(entityAttribute);
    }

    @Nullable
    public EntityAttributeInstance get(String string) {
        return this.byName.get(string);
    }

    public EntityAttributeInstance register(EntityAttribute entityAttribute) {
        if (this.byName.containsKey(entityAttribute.getName())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        EntityAttributeInstance entityAttributeInstance = this.newInstance(entityAttribute);
        this.byName.put(entityAttribute.getName(), entityAttributeInstance);
        this.byType.put(entityAttribute, entityAttributeInstance);

        for (EntityAttribute entityAttribute2 = entityAttribute.getParent(); entityAttribute2 != null; entityAttribute2 = entityAttribute2.getParent()) {
            this.byParent.put(entityAttribute2, entityAttribute);
        }

        return entityAttributeInstance;
    }

    protected abstract EntityAttributeInstance newInstance(EntityAttribute entityAttribute);

    public Collection<EntityAttributeInstance> getAll() {
        return this.byName.values();
    }

    public void track(EntityAttributeInstance entityAttributeInstance) {
    }

    public void removeModifiers(Multimap<String, AttributeModifier> multimap) {
        for (Entry<String, AttributeModifier> entry : multimap.entries()) {
            EntityAttributeInstance entityAttributeInstance = this.get(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier(entry.getValue());
            }
        }
    }

    public void addModifiers(Multimap<String, AttributeModifier> multimap) {
        for (Entry<String, AttributeModifier> entry : multimap.entries()) {
            EntityAttributeInstance entityAttributeInstance = this.get(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier(entry.getValue());
                entityAttributeInstance.addModifier(entry.getValue());
            }
        }
    }
}

