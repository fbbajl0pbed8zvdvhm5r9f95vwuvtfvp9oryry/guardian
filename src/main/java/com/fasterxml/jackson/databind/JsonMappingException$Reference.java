package com.fasterxml.jackson.databind;

import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonMappingException$Reference implements Serializable {
    private static final long serialVersionUID = 1L;
    protected Object _from;
    protected String _fieldName;
    protected int _index = -1;

    protected JsonMappingException$Reference() {
    }

    public JsonMappingException$Reference(Object var1) {
        this._from = var1;
    }

    public JsonMappingException$Reference(Object var1, String var2) {
        this._from = var1;
        if (var2 == null) {
            throw new NullPointerException("Can not pass null fieldName");
        }

        this._fieldName = var2;
    }

    public JsonMappingException$Reference(Object var1, int var2) {
        this._from = var1;
        this._index = var2;
    }

    public void setFrom(Object var1) {
        this._from = var1;
    }

    public void setFieldName(String var1) {
        this._fieldName = var1;
    }

    public void setIndex(int var1) {
        this._index = var1;
    }

    public Object getFrom() {
        return this._from;
    }

    public String getFieldName() {
        return this._fieldName;
    }

    public int getIndex() {
        return this._index;
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        Class var2 = this._from instanceof Class ? (Class)this._from : this._from.getClass();
        Package var3 = var2.getPackage();
        if (var3 != null) {
            var1.append(var3.getName());
            var1.append('.');
        }

        var1.append(var2.getSimpleName());
        var1.append('[');
        if (this._fieldName != null) {
            var1.append('"');
            var1.append(this._fieldName);
            var1.append('"');
        } else if (this._index >= 0) {
            var1.append(this._index);
        } else {
            var1.append('?');
        }

        var1.append(']');
        return var1.toString();
    }
}

