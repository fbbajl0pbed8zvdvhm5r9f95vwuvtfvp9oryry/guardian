package net.minecraft.entity.living.attribute;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.LowercaseMap;

public class EntityAttributeContainer extends AbstractEntityAttributeContainer {
    private final Set<EntityAttributeInstance> tracked = Sets.newHashSet();
    protected final Map<String, EntityAttributeInstance> byName = new LowercaseMap<>();

    public ModifiableEntityAttributeInstance get(EntityAttribute entityAttribute) {
        return (ModifiableEntityAttributeInstance)super.get(entityAttribute);
    }

    public ModifiableEntityAttributeInstance get(String string) {
        EntityAttributeInstance entityAttributeInstance = super.get(string);
        if (entityAttributeInstance == null) {
            entityAttributeInstance = this.byName.get(string);
        }

        return (ModifiableEntityAttributeInstance)entityAttributeInstance;
    }

    @Override
    public EntityAttributeInstance register(EntityAttribute entityAttribute) {
        EntityAttributeInstance entityAttributeInstance = super.register(entityAttribute);
        if (entityAttribute instanceof RangedEntityAttribute && ((RangedEntityAttribute)entityAttribute).getDisplayName() != null) {
            this.byName.put(((RangedEntityAttribute)entityAttribute).getDisplayName(), entityAttributeInstance);
        }

        return entityAttributeInstance;
    }

    @Override
    protected EntityAttributeInstance newInstance(EntityAttribute entityAttribute) {
        return new ModifiableEntityAttributeInstance(this, entityAttribute);
    }

    @Override
    public void track(EntityAttributeInstance entityAttributeInstance) {
        if (entityAttributeInstance.getAttribute().isTrackable()) {
            this.tracked.add(entityAttributeInstance);
        }

        for (EntityAttribute entityAttribute : this.byParent.get(entityAttributeInstance.getAttribute())) {
            ModifiableEntityAttributeInstance modifiableEntityAttributeInstance = this.get(entityAttribute);
            if (modifiableEntityAttributeInstance != null) {
                modifiableEntityAttributeInstance.markDirty();
            }
        }
    }

    public Set<EntityAttributeInstance> getTracked() {
        return this.tracked;
    }

    public Collection<EntityAttributeInstance> getTrackable() {
        Set<EntityAttributeInstance> set = Sets.newHashSet();

        for (EntityAttributeInstance entityAttributeInstance : this.getAll()) {
            if (entityAttributeInstance.getAttribute().isTrackable()) {
                set.add(entityAttributeInstance);
            }
        }

        return set;
    }
}

