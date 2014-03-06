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
        EntityAttributeInstance var2 = super.register(var1);
        if (var1 instanceof RangedEntityAttribute && ((RangedEntityAttribute)var1).getDisplayName() != null) {
            this.byName.put(((RangedEntityAttribute)var1).getDisplayName(), var2);
        }

        return var2;
    }

    @Override
    protected EntityAttributeInstance newInstance(EntityAttribute var1) {
        return new ModifiableEntityAttributeInstance(this, var1);
    }

    @Override
    public void track(EntityAttributeInstance var1) {
        if (var1.getAttribute().isTrackable()) {
            this.tracked.add(var1);
        }

        for (EntityAttribute var3 : this.byParent.get(var1.getAttribute())) {
            ModifiableEntityAttributeInstance var4 = this.get(var3);
            if (var4 != null) {
                var4.markDirty();
            }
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

