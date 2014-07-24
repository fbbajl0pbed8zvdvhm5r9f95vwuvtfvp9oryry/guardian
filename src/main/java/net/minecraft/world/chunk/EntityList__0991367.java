package net.minecraft.world.chunk;

import com.google.common.collect.Iterators;
import java.util.Iterator;

class EntityList__0991367 implements Iterable {
    EntityList__0991367(EntityList var1, Class var2) {
        this.f_0803954 = var1;
        this.f_5643197 = var2;
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = EntityList.m_0794911(this.f_0803954).get(this.f_0803954.findOrThrow(this.f_5643197)).iterator();
        return Iterators.filter(var1, this.f_5643197);
    }
}

