package net.minecraft.entity.attribute;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class EntityAttributeInstanceImpl implements EntityAttributeInstance {
    private final AbstractEntityAttributeContainer field_6822;
    private final EntityAttribute field_6823;
    private final Map field_6824 = Maps.newHashMap();
    private final Map modifiersByName = Maps.newHashMap();
    private final Map modifiersByUuid = Maps.newHashMap();
    private double baseValue;
    private boolean needsRefresh = true;
    private double cachedValue;

    public EntityAttributeInstanceImpl(AbstractEntityAttributeContainer var1, EntityAttribute var2) {
        this.field_6822 = var1;
        this.field_6823 = var2;
        this.baseValue = var2.getDefaultValue();

        for (int var3 = 0; var3 < 3; var3++) {
            this.field_6824.put(var3, Sets.newHashSet());
        }
    }

    @Override
    public EntityAttribute getAttribute() {
        return this.field_6823;
    }

    @Override
    public double getBaseValue() {
        return this.baseValue;
    }

    @Override
    public void setBaseValue(double var1) {
        if (var1 != this.getBaseValue()) {
            this.baseValue = var1;
            this.invalidateCache();
        }
    }

    @Override
    public Collection getModifiers(int var1) {
        return (Collection)this.field_6824.get(var1);
    }

    @Override
    public Collection getModifiers() {
        HashSet var1 = Sets.newHashSet();

        for (int var2 = 0; var2 < 3; var2++) {
            var1.addAll(this.getModifiers(var2));
        }

        return var1;
    }

    @Override
    public AttributeModifier getByUuid(UUID var1) {
        return (AttributeModifier)this.modifiersByUuid.get(var1);
    }

    @Override
    public boolean hasModifier(AttributeModifier var1) {
        return this.modifiersByUuid.get(var1.getId()) != null;
    }

    @Override
    public void addModifier(AttributeModifier var1) {
        if (this.getByUuid(var1.getId()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }

        Set var2 = (Set)this.modifiersByName.get(var1.getName());
        if (var2 == null) {
            var2 = Sets.newHashSet();
            this.modifiersByName.put(var1.getName(), var2);
        }

        ((Set)this.field_6824.get(var1.getOperation())).add(var1);
        var2.add(var1);
        this.modifiersByUuid.put(var1.getId(), var1);
        this.invalidateCache();
    }

    protected void invalidateCache() {
        this.needsRefresh = true;
        this.field_6822.add(this);
    }

    @Override
    public void method_6193(AttributeModifier var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            Set var3 = (Set)this.field_6824.get(var2);
            var3.remove(var1);
        }

        Set var4 = (Set)this.modifiersByName.get(var1.getName());
        if (var4 != null) {
            var4.remove(var1);
            if (var4.isEmpty()) {
                this.modifiersByName.remove(var1.getName());
            }
        }

        this.modifiersByUuid.remove(var1.getId());
        this.invalidateCache();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void clearModifiers() {
        Collection var1 = this.getModifiers();
        if (var1 != null) {
            for (AttributeModifier var3 : Lists.newArrayList(var1)) {
                this.method_6193(var3);
            }
        }
    }

    @Override
    public double getValue() {
        if (this.needsRefresh) {
            this.cachedValue = this.computeValue();
            this.needsRefresh = false;
        }

        return this.cachedValue;
    }

    private double computeValue() {
        double var1 = this.getBaseValue();

        for (AttributeModifier var4 : this.method_10998(0)) {
            var1 += var4.getAmount();
        }

        double var7 = var1;

        for (AttributeModifier var6 : this.method_10998(1)) {
            var7 += var1 * var6.getAmount();
        }

        for (AttributeModifier var9 : this.method_10998(2)) {
            var7 *= 1.0 + var9.getAmount();
        }

        return this.field_6823.clamp(var7);
    }

    private Collection method_10998(int var1) {
        HashSet var2 = Sets.newHashSet(this.getModifiers(var1));

        for (EntityAttribute var3 = this.field_6823.getParent(); var3 != null; var3 = var3.getParent()) {
            EntityAttributeInstance var4 = this.field_6822.get(var3);
            if (var4 != null) {
                var2.addAll(var4.getModifiers(var1));
            }
        }

        return var2;
    }
}

