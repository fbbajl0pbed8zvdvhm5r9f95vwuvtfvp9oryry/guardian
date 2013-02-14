package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ExternalTypeHandler {
    private final ExternalTypeHandler$ExtTypedProperty[] _properties;
    private final HashMap<String, Integer> _nameToPropertyIndex;
    private final String[] _typeIds;
    private final TokenBuffer[] _tokens;

    protected ExternalTypeHandler(ExternalTypeHandler$ExtTypedProperty[] var1, HashMap<String, Integer> var2, String[] var3, TokenBuffer[] var4) {
        this._properties = var1;
        this._nameToPropertyIndex = var2;
        this._typeIds = var3;
        this._tokens = var4;
    }

    protected ExternalTypeHandler(ExternalTypeHandler var1) {
        this._properties = var1._properties;
        this._nameToPropertyIndex = var1._nameToPropertyIndex;
        int var2 = this._properties.length;
        this._typeIds = new String[var2];
        this._tokens = new TokenBuffer[var2];
    }

    public ExternalTypeHandler start() {
        return new ExternalTypeHandler(this);
    }

    public boolean handleTypePropertyValue(JsonParser var1, DeserializationContext var2, String var3, Object var4) {
        Integer var5 = this._nameToPropertyIndex.get(var3);
        if (var5 == null) {
            return false;
        }

        int var6 = var5;
        ExternalTypeHandler$ExtTypedProperty var7 = this._properties[var6];
        if (!var7.hasTypePropertyName(var3)) {
            return false;
        }

        this._typeIds[var6] = var1.getText();
        boolean var8 = var4 != null && this._tokens[var6] != null;
        if (var8) {
            this._deserializeAndSet(var1, var2, var4, var6);
            this._typeIds[var6] = null;
            this._tokens[var6] = null;
        }

        return true;
    }

    public boolean handlePropertyValue(JsonParser var1, DeserializationContext var2, String var3, Object var4) {
        Integer var5 = this._nameToPropertyIndex.get(var3);
        if (var5 == null) {
            return false;
        }

        int var6 = var5;
        ExternalTypeHandler$ExtTypedProperty var7 = this._properties[var6];
        boolean var8;
        if (var7.hasTypePropertyName(var3)) {
            this._typeIds[var6] = var1.getText();
            var1.skipChildren();
            var8 = var4 != null && this._tokens[var6] != null;
        } else {
            TokenBuffer var9 = new TokenBuffer(var1.getCodec());
            var9.copyCurrentStructure(var1);
            this._tokens[var6] = var9;
            var8 = var4 != null && this._typeIds[var6] != null;
        }

        if (var8) {
            this._deserializeAndSet(var1, var2, var4, var6);
            this._typeIds[var6] = null;
            this._tokens[var6] = null;
        }

        return true;
    }

    public Object complete(JsonParser var1, DeserializationContext var2, Object var3) {
        int var4 = 0;

        for (int var5 = this._properties.length; var4 < var5; var4++) {
            if (this._typeIds[var4] == null) {
                if (this._tokens[var4] != null) {
                    throw var2.mappingException("Missing external type id property '" + this._properties[var4].getTypePropertyName());
                }
            } else {
                if (this._tokens[var4] == null) {
                    SettableBeanProperty var6 = this._properties[var4].getProperty();
                    throw var2.mappingException(
                        "Missing property '" + var6.getName() + "' for external type id '" + this._properties[var4].getTypePropertyName()
                    );
                }

                this._deserializeAndSet(var1, var2, var3, var4);
            }
        }

        return var3;
    }

    public Object complete(JsonParser var1, DeserializationContext var2, PropertyValueBuffer var3, PropertyBasedCreator var4) {
        int var5 = this._properties.length;
        Object[] var6 = new Object[var5];

        for (int var7 = 0; var7 < var5; var7++) {
            if (this._typeIds[var7] == null) {
                if (this._tokens[var7] != null) {
                    throw var2.mappingException("Missing external type id property '" + this._properties[var7].getTypePropertyName());
                }
            } else {
                if (this._tokens[var7] == null) {
                    SettableBeanProperty var8 = this._properties[var7].getProperty();
                    throw var2.mappingException(
                        "Missing property '" + var8.getName() + "' for external type id '" + this._properties[var7].getTypePropertyName()
                    );
                }

                var6[var7] = this._deserialize(var1, var2, var7);
            }
        }

        for (int var10 = 0; var10 < var5; var10++) {
            SettableBeanProperty var12 = this._properties[var10].getProperty();
            if (var4.findCreatorProperty(var12.getName()) != null) {
                var3.assignParameter(var12.getPropertyIndex(), var6[var10]);
            }
        }

        Object var11 = var4.build(var2, var3);

        for (int var13 = 0; var13 < var5; var13++) {
            SettableBeanProperty var9 = this._properties[var13].getProperty();
            if (var4.findCreatorProperty(var9.getName()) == null) {
                var9.set(var11, var6[var13]);
            }
        }

        return var11;
    }

    protected final Object _deserialize(JsonParser var1, DeserializationContext var2, int var3) {
        TokenBuffer var4 = new TokenBuffer(var1.getCodec());
        var4.writeStartArray();
        var4.writeString(this._typeIds[var3]);
        JsonParser var5 = this._tokens[var3].asParser(var1);
        var5.nextToken();
        var4.copyCurrentStructure(var5);
        var4.writeEndArray();
        var5 = var4.asParser(var1);
        var5.nextToken();
        return this._properties[var3].getProperty().deserialize(var5, var2);
    }

    protected final void _deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3, int var4) {
        TokenBuffer var5 = new TokenBuffer(var1.getCodec());
        var5.writeStartArray();
        var5.writeString(this._typeIds[var4]);
        JsonParser var6 = this._tokens[var4].asParser(var1);
        var6.nextToken();
        var5.copyCurrentStructure(var6);
        var5.writeEndArray();
        var6 = var5.asParser(var1);
        var6.nextToken();
        this._properties[var4].getProperty().deserializeAndSet(var6, var2, var3);
    }
}

