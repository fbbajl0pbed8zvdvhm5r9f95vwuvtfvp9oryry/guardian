package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectNode$NoFieldsIterator implements Iterator<Entry<String, JsonNode>> {
    static final ObjectNode$NoFieldsIterator instance = new ObjectNode$NoFieldsIterator();

    private ObjectNode$NoFieldsIterator() {
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    public Entry<String, JsonNode> next() {
        throw new NoSuchElementException();
    }

    @Override
    public void remove() {
        throw new IllegalStateException();
    }
}

