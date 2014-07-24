package net.minecraft.world.chunk;

import com.google.common.collect.Iterators;
import java.util.Iterator;

class EntityList__59550651 implements Iterable {
    EntityList__59550651(EntityList var1, Class var2) {
        this.f_51094267 = var1;
        this.f_85085896 = var2;
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = EntityList.m_82773531(this.f_51094267).get(this.f_51094267.findOrThrow(this.f_85085896)).iterator();
        return Iterators.filter(var1, this.f_85085896);
    }
}

