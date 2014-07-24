package net.minecraft.world.chunk;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.entity.Entity;

class EntityList__9549422 extends AbstractIterator {
    EntityList__9549422(EntityList var1, Iterator var2) {
        this.f_3146973 = var1;
        this.f_1787663 = var2;
    }

    protected Entity computeNext() {
        return !this.f_1787663.hasNext() ? (Entity)this.endOfData() : (Entity)this.f_1787663.next();
    }
}

