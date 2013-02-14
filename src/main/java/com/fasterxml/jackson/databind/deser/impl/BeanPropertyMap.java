package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BeanPropertyMap implements Iterable<SettableBeanProperty> {
    private final BeanPropertyMap$Bucket[] _buckets;
    private final int _hashMask;
    private final int _size;

    public BeanPropertyMap(Collection<SettableBeanProperty> var1) {
        this._size = var1.size();
        int var2 = findSize(this._size);
        this._hashMask = var2 - 1;
        BeanPropertyMap$Bucket[] var3 = new BeanPropertyMap$Bucket[var2];

        for (SettableBeanProperty var5 : var1) {
            String var6 = var5.getName();
            int var7 = var6.hashCode() & this._hashMask;
            var3[var7] = new BeanPropertyMap$Bucket(var3[var7], var6, var5);
        }

        this._buckets = var3;
    }

    private BeanPropertyMap(BeanPropertyMap$Bucket[] var1, int var2) {
        this._buckets = var1;
        this._size = var2;
        this._hashMask = var1.length - 1;
    }

    public BeanPropertyMap withProperty(SettableBeanProperty var1) {
        int var2 = this._buckets.length;
        BeanPropertyMap$Bucket[] var3 = new BeanPropertyMap$Bucket[var2];
        System.arraycopy(this._buckets, 0, var3, 0, var2);
        String var4 = var1.getName();
        SettableBeanProperty var5 = this.find(var1.getName());
        if (var5 == null) {
            int var7 = var4.hashCode() & this._hashMask;
            var3[var7] = new BeanPropertyMap$Bucket(var3[var7], var4, var1);
            return new BeanPropertyMap(var3, this._size + 1);
        } else {
            BeanPropertyMap var6 = new BeanPropertyMap(var3, var2);
            var6.replace(var1);
            return var6;
        }
    }

    public BeanPropertyMap renameAll(NameTransformer var1) {
        if (var1 != null && var1 != NameTransformer.NOP) {
            Iterator var2 = this.iterator();
            ArrayList var3 = new ArrayList();

            while (var2.hasNext()) {
                SettableBeanProperty var4 = (SettableBeanProperty)var2.next();
                String var5 = var1.transform(var4.getName());
                var4 = var4.withName(var5);
                JsonDeserializer var6 = var4.getValueDeserializer();
                if (var6 != null) {
                    JsonDeserializer var7 = var6.unwrappingDeserializer(var1);
                    if (var7 != var6) {
                        var4 = var4.withValueDeserializer(var7);
                    }
                }

                var3.add(var4);
            }

            return new BeanPropertyMap(var3);
        } else {
            return this;
        }
    }

    public BeanPropertyMap assignIndexes() {
        int var1 = 0;
        BeanPropertyMap$Bucket[] var2 = this._buckets;
        int var3 = var2.length;

        for (int var4 = 0; var4 < var3; var4++) {
            for (BeanPropertyMap$Bucket var5 = var2[var4]; var5 != null; var5 = var5.next) {
                var5.value.assignIndex(var1++);
            }
        }

        return this;
    }

    private static final int findSize(int var0) {
        int var1 = var0 <= 32 ? var0 + var0 : var0 + (var0 >> 2);
        byte var2 = 2;

        while (var2 < var1) {
            var2 += var2;
        }

        return var2;
    }

    @Override
    public Iterator<SettableBeanProperty> iterator() {
        return new BeanPropertyMap$IteratorImpl(this._buckets);
    }

    public int size() {
        return this._size;
    }

    public SettableBeanProperty find(String var1) {
        int var2 = var1.hashCode() & this._hashMask;
        BeanPropertyMap$Bucket var3 = this._buckets[var2];
        if (var3 == null) {
            return null;
        }

        if (var3.key == var1) {
            return var3.value;
        }

        while ((var3 = var3.next) != null) {
            if (var3.key == var1) {
                return var3.value;
            }
        }

        return this._findWithEquals(var1, var2);
    }

    public void replace(SettableBeanProperty var1) {
        String var2 = var1.getName();
        int var3 = var2.hashCode() & this._buckets.length - 1;
        BeanPropertyMap$Bucket var4 = null;
        boolean var5 = false;

        for (BeanPropertyMap$Bucket var6 = this._buckets[var3]; var6 != null; var6 = var6.next) {
            if (!var5 && var6.key.equals(var2)) {
                var5 = true;
            } else {
                var4 = new BeanPropertyMap$Bucket(var4, var6.key, var6.value);
            }
        }

        if (!var5) {
            throw new NoSuchElementException("No entry '" + var1 + "' found, can't replace");
        }

        this._buckets[var3] = new BeanPropertyMap$Bucket(var4, var2, var1);
    }

    public void remove(SettableBeanProperty var1) {
        String var2 = var1.getName();
        int var3 = var2.hashCode() & this._buckets.length - 1;
        BeanPropertyMap$Bucket var4 = null;
        boolean var5 = false;

        for (BeanPropertyMap$Bucket var6 = this._buckets[var3]; var6 != null; var6 = var6.next) {
            if (!var5 && var6.key.equals(var2)) {
                var5 = true;
            } else {
                var4 = new BeanPropertyMap$Bucket(var4, var6.key, var6.value);
            }
        }

        if (!var5) {
            throw new NoSuchElementException("No entry '" + var1 + "' found, can't remove");
        }

        this._buckets[var3] = var4;
    }

    private SettableBeanProperty _findWithEquals(String var1, int var2) {
        for (BeanPropertyMap$Bucket var3 = this._buckets[var2]; var3 != null; var3 = var3.next) {
            if (var1.equals(var3.key)) {
                return var3.value;
            }
        }

        return null;
    }
}

