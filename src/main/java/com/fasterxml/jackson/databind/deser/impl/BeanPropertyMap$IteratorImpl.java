package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BeanPropertyMap$IteratorImpl implements Iterator<SettableBeanProperty> {
    private final BeanPropertyMap$Bucket[] _buckets;
    private BeanPropertyMap$Bucket _currentBucket;
    private int _nextBucketIndex;

    public BeanPropertyMap$IteratorImpl(BeanPropertyMap$Bucket[] var1) {
        this._buckets = var1;
        int var2 = 0;
        int var3 = this._buckets.length;

        while (var2 < var3) {
            BeanPropertyMap$Bucket var4 = this._buckets[var2++];
            if (var4 != null) {
                this._currentBucket = var4;
                break;
            }
        }

        this._nextBucketIndex = var2;
    }

    @Override
    public boolean hasNext() {
        return this._currentBucket != null;
    }

    public SettableBeanProperty next() {
        BeanPropertyMap$Bucket var1 = this._currentBucket;
        if (var1 == null) {
            throw new NoSuchElementException();
        }

        BeanPropertyMap$Bucket var2 = var1.next;

        while (var2 == null && this._nextBucketIndex < this._buckets.length) {
            var2 = this._buckets[this._nextBucketIndex++];
        }

        this._currentBucket = var2;
        return var1.value;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
}

