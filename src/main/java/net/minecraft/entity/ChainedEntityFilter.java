package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

public class ChainedEntityFilter implements EntityFilter {
    private final BooleanOperation op;
    private final List filters = Lists.newArrayList();

    public ChainedEntityFilter(BooleanOperation var1, EntityFilter... var2) {
        this.op = var1;
        Collections.addAll(this.filters, var2);
    }

    @Override
    public boolean apply(Entity var1) {
        if (this.op == BooleanOperation.OR) {
            for (EntityFilter var5 : this.filters) {
                if (var5.apply(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            for (EntityFilter var3 : this.filters) {
                if (!var3.apply(var1)) {
                    return false;
                }
            }

            return true;
        }
    }

    public ChainedEntityFilter add(EntityFilter... var1) {
        Collections.addAll(this.filters, var1);
        return this;
    }

    public static EntityFilter and(EntityFilter var0, EntityFilter var1, EntityFilter... var2) {
        return new ChainedEntityFilter(BooleanOperation.AND, ArrayUtils.addAll(new EntityFilter[]{var0, var1}, var2));
    }
}

