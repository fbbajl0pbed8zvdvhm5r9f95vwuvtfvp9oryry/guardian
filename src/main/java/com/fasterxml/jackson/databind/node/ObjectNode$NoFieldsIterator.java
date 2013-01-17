package com.fasterxml.jackson.databind.node;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectNode$NoFieldsIterator implements Iterator {
    static final ObjectNode$NoFieldsIterator instance = new ObjectNode$NoFieldsIterator();

    private ObjectNode$NoFieldsIterator() {
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    public Entry next() {
        throw new NoSuchElementException();
    }

    @Override
    public void remove() {
        throw new IllegalStateException();
    }
}

