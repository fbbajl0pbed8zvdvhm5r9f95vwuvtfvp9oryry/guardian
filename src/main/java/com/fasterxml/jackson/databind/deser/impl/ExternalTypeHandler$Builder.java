package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import java.util.ArrayList;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ExternalTypeHandler$Builder {
    private final ArrayList<ExternalTypeHandler$ExtTypedProperty> _properties = new ArrayList<>();
    private final HashMap<String, Integer> _nameToPropertyIndex = new HashMap<>();

    public void addExternal(SettableBeanProperty var1, String var2) {
        Integer var3 = this._properties.size();
        this._properties.add(new ExternalTypeHandler$ExtTypedProperty(var1, var2));
        this._nameToPropertyIndex.put(var1.getName(), var3);
        this._nameToPropertyIndex.put(var2, var3);
    }

    public ExternalTypeHandler build() {
        return new ExternalTypeHandler(
            this._properties.toArray(new ExternalTypeHandler$ExtTypedProperty[this._properties.size()]), this._nameToPropertyIndex, null, null
        );
    }
}

