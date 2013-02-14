package com.fasterxml.jackson.databind.node;

import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ContainerNode$NoStringsIterator implements Iterator<String> {
    static final ContainerNode$NoStringsIterator instance = new ContainerNode$NoStringsIterator();

    private ContainerNode$NoStringsIterator() {
    }

    public static ContainerNode$NoStringsIterator instance() {
        return instance;
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    public String next() {
        throw new NoSuchElementException();
    }

    @Override
    public void remove() {
        throw new IllegalStateException();
    }
}

