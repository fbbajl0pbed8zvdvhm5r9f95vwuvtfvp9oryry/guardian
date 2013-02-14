package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ContainerNode$NoNodesIterator implements Iterator<JsonNode> {
    static final ContainerNode$NoNodesIterator instance = new ContainerNode$NoNodesIterator();

    private ContainerNode$NoNodesIterator() {
    }

    public static ContainerNode$NoNodesIterator instance() {
        return instance;
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    public JsonNode next() {
        throw new NoSuchElementException();
    }

    @Override
    public void remove() {
        throw new IllegalStateException();
    }
}

