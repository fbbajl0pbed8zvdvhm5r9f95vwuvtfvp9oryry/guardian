package com.fasterxml.jackson.databind.util;

import java.util.IdentityHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectIdMap extends IdentityHashMap<Object, Object> {
    public ObjectIdMap() {
        super(16);
    }

    public Object findId(Object var1) {
        return this.get(var1);
    }

    public void insertId(Object var1, Object var2) {
        this.put(var1, var2);
    }
}

