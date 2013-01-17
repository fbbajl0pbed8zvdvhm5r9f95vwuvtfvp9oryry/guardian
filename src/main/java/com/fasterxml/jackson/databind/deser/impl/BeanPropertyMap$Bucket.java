package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BeanPropertyMap$Bucket {
    public final BeanPropertyMap$Bucket next;
    public final String key;
    public final SettableBeanProperty value;

    public BeanPropertyMap$Bucket(BeanPropertyMap$Bucket var1, String var2, SettableBeanProperty var3) {
        this.next = var1;
        this.key = var2;
        this.value = var3;
    }
}

