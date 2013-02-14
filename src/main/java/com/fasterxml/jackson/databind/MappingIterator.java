package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import java.io.IOException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MappingIterator<T> implements Iterator<T> {
    protected static final MappingIterator<?> EMPTY_ITERATOR = new MappingIterator(null, null, null, null, false, null);
    protected final JavaType _type;
    protected final DeserializationContext _context;
    protected final JsonDeserializer<T> _deserializer;
    protected JsonParser _parser;
    protected final boolean _closeParser;
    protected boolean _hasNextChecked;
    protected final T _updatedValue;

    protected MappingIterator(JavaType var1, JsonParser var2, DeserializationContext var3, JsonDeserializer<?> var4) {
        this(var1, var2, var3, var4, true, null);
    }

    protected MappingIterator(JavaType var1, JsonParser var2, DeserializationContext var3, JsonDeserializer<?> var4, boolean var5, Object var6) {
        this._type = var1;
        this._parser = var2;
        this._context = var3;
        this._deserializer = var4;
        if (var2 != null && var2.getCurrentToken() == JsonToken.START_ARRAY) {
            JsonStreamContext var7 = var2.getParsingContext();
            if (!var7.inRoot()) {
                var2.clearCurrentToken();
            }
        }

        this._closeParser = var5;
        if (var6 == null) {
            this._updatedValue = null;
        } else {
            this._updatedValue = (T)var6;
        }
    }

    protected static <T> MappingIterator<T> emptyIterator() {
        return (MappingIterator<T>)EMPTY_ITERATOR;
    }

    @Override
    public boolean hasNext() {
        try {
            return this.hasNextValue();
        } catch (JsonMappingException var2) {
            throw new RuntimeJsonMappingException(var2.getMessage(), var2);
        } catch (IOException var3) {
            throw new RuntimeException(var3.getMessage(), var3);
        }
    }

    @Override
    public T next() {
        try {
            return this.nextValue();
        } catch (JsonMappingException var2) {
            throw new RuntimeJsonMappingException(var2.getMessage(), var2);
        } catch (IOException var3) {
            throw new RuntimeException(var3.getMessage(), var3);
        }
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    public boolean hasNextValue() {
        if (this._parser == null) {
            return false;
        }

        if (!this._hasNextChecked) {
            JsonToken var1 = this._parser.getCurrentToken();
            this._hasNextChecked = true;
            if (var1 == null) {
                var1 = this._parser.nextToken();
                if (var1 == null) {
                    JsonParser var2 = this._parser;
                    this._parser = null;
                    if (this._closeParser) {
                        var2.close();
                    }

                    return false;
                }

                if (var1 == JsonToken.END_ARRAY) {
                    return false;
                }
            }
        }

        return true;
    }

    public T nextValue() {
        if (!this._hasNextChecked && !this.hasNextValue()) {
            throw new NoSuchElementException();
        }

        if (this._parser == null) {
            throw new NoSuchElementException();
        }

        this._hasNextChecked = false;
        Object var1;
        if (this._updatedValue == null) {
            var1 = this._deserializer.deserialize(this._parser, this._context);
        } else {
            this._deserializer.deserialize(this._parser, this._context, this._updatedValue);
            var1 = this._updatedValue;
        }

        this._parser.clearCurrentToken();
        return (T)var1;
    }
}

