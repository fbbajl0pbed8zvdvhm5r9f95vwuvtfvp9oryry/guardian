package net.minecraft.world.chunk;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.entity.Entity;

class EntityList__97336359 extends AbstractIterator {
    EntityList__97336359(EntityList var1, Iterator var2) {
        this.f_42623029 = var1;
        this.f_65614750 = var2;
    }

    protected Entity computeNext() {
        return !this.f_65614750.hasNext() ? (Entity)this.endOfData() : (Entity)this.f_65614750.next();
    }
}

