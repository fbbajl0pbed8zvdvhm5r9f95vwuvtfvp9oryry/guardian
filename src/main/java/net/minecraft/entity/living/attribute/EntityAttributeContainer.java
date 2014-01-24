package net.minecraft.entity.living.attribute;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.LowercaseMap;

public class EntityAttributeContainer extends AbstractEntityAttributeContainer {
    private final Set tracked = Sets.newHashSet();
    protected final Map byName = new LowercaseMap();

    public ModifiableEntityAttributeInstance get(EntityAttribute var1) {
        return (ModifiableEntityAttributeInstance)super.get(var1);
    }

    public ModifiableEntityAttributeInstance get(String var1) {
        EntityAttributeInstance var2 = super.get(var1);
        if (var2 == null) {
            var2 = (EntityAttributeInstance)this.byName.get(var1);
        }

        return (ModifiableEntityAttributeInstance)var2;
    }

    @Override
    public EntityAttributeInstance register(EntityAttribute var1) {
        if (this.byName.containsKey(var1.getName())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        ModifiableEntityAttributeInstance var2 = new ModifiableEntityAttributeInstance(this, var1);
        this.byName.put(var1.getName(), var2);
        if (var1 instanceof RangedEntityAttribute && ((RangedEntityAttribute)var1).getDisplayName() != null) {
            this.byName.put(((RangedEntityAttribute)var1).getDisplayName(), var2);
        }

        this.byType.put(var1, var2);
        return var2;
    }

    @Override
    public void track(ModifiableEntityAttributeInstance var1) {
        if (var1.getAttribute().isTrackable()) {
            this.tracked.add(var1);
        }
    }

    public Set getTracked() {
        return this.tracked;
    }

    public Collection getTrackable() {
        HashSet var1 = Sets.newHashSet();

        for (EntityAttributeInstance var3 : this.getAll()) {
            if (var3.getAttribute().isTrackable()) {
                var1.add(var3);
            }
        }

        return var1;
    }
}

