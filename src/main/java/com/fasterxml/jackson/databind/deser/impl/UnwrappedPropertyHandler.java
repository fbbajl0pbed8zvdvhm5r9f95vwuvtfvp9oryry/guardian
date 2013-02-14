package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.util.NameTransformer;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnwrappedPropertyHandler {
    protected final ArrayList<SettableBeanProperty> _properties = new ArrayList<>();

    public void addProperty(SettableBeanProperty var1) {
        this._properties.add(var1);
    }

    public void renameAll(NameTransformer var1) {
        ArrayList var2 = new ArrayList<>(this._properties);
        Iterator var3 = var2.iterator();
        this._properties.clear();

        while (var3.hasNext()) {
            SettableBeanProperty var4 = (SettableBeanProperty)var3.next();
            String var5 = var1.transform(var4.getName());
            var4 = var4.withName(var5);
            JsonDeserializer var6 = var4.getValueDeserializer();
            if (var6 != null) {
                JsonDeserializer var7 = var6.unwrappingDeserializer(var1);
                if (var7 != var6) {
                    var4 = var4.withValueDeserializer(var7);
                }
            }

            this._properties.add(var4);
        }
    }

    public Object processUnwrapped(JsonParser var1, DeserializationContext var2, Object var3, TokenBuffer var4) {
        int var5 = 0;

        for (int var6 = this._properties.size(); var5 < var6; var5++) {
            SettableBeanProperty var7 = this._properties.get(var5);
            JsonParser var8 = var4.asParser();
            var8.nextToken();
            var7.deserializeAndSet(var8, var2, var3);
        }

        return var3;
    }
}

