package com.fasterxml.jackson.databind.deser.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ReadableObjectId {
    public final Object id;
    public Object item;

    public ReadableObjectId(Object var1) {
        this.id = var1;
    }

    public void bindItem(Object var1) {
        if (this.item != null) {
            throw new IllegalStateException("Already had POJO for id (" + this.id.getClass().getName() + ") [" + this.id + "]");
        }

        this.item = var1;
    }
}

