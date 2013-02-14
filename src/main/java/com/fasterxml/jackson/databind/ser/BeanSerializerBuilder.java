package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.ser.impl.ObjectIdWriter;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanSerializerBuilder {
    private static final BeanPropertyWriter[] NO_PROPERTIES = new BeanPropertyWriter[0];
    protected final BeanDescription _beanDesc;
    protected List<BeanPropertyWriter> _properties;
    protected BeanPropertyWriter[] _filteredProperties;
    protected AnyGetterWriter _anyGetter;
    protected Object _filterId;
    protected AnnotatedMember _typeId;
    protected ObjectIdWriter _objectIdWriter;

    public BeanSerializerBuilder(BeanDescription var1) {
        this._beanDesc = var1;
    }

    protected BeanSerializerBuilder(BeanSerializerBuilder var1) {
        this._beanDesc = var1._beanDesc;
        this._properties = var1._properties;
        this._filteredProperties = var1._filteredProperties;
        this._anyGetter = var1._anyGetter;
        this._filterId = var1._filterId;
    }

    public void setProperties(List<BeanPropertyWriter> var1) {
        this._properties = var1;
    }

    public void setFilteredProperties(BeanPropertyWriter[] var1) {
        this._filteredProperties = var1;
    }

    public void setAnyGetter(AnyGetterWriter var1) {
        this._anyGetter = var1;
    }

    public void setFilterId(Object var1) {
        this._filterId = var1;
    }

    public void setTypeId(AnnotatedMember var1) {
        if (this._typeId != null) {
            throw new IllegalArgumentException("Multiple type ids specified with " + this._typeId + " and " + var1);
        }

        this._typeId = var1;
    }

    public void setObjectIdWriter(ObjectIdWriter var1) {
        this._objectIdWriter = var1;
    }

    public BeanDescription getBeanDescription() {
        return this._beanDesc;
    }

    public List<BeanPropertyWriter> getProperties() {
        return this._properties;
    }

    public boolean hasProperties() {
        return this._properties != null && this._properties.size() > 0;
    }

    public BeanPropertyWriter[] getFilteredProperties() {
        return this._filteredProperties;
    }

    public AnyGetterWriter getAnyGetter() {
        return this._anyGetter;
    }

    public Object getFilterId() {
        return this._filterId;
    }

    public AnnotatedMember getTypeId() {
        return this._typeId;
    }

    public ObjectIdWriter getObjectIdWriter() {
        return this._objectIdWriter;
    }

    public JsonSerializer<?> build() {
        BeanPropertyWriter[] var1;
        if (this._properties != null && !this._properties.isEmpty()) {
            var1 = this._properties.toArray(new BeanPropertyWriter[this._properties.size()]);
        } else {
            if (this._anyGetter == null) {
                return null;
            }

            var1 = NO_PROPERTIES;
        }

        return new BeanSerializer(this._beanDesc.getType(), this, var1, this._filteredProperties);
    }

    public BeanSerializer createDummy() {
        return BeanSerializer.createDummy(this._beanDesc.getType());
    }
}

