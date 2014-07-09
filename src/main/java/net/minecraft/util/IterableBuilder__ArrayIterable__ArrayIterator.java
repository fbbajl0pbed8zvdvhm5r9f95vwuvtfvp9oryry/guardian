package net.minecraft.util;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

class IterableBuilder__ArrayIterable__ArrayIterator extends UnmodifiableIterator {
    private int nextIterator = -2;
    private final Iterable[] iterables;
    private final Iterator[] iterators;
    private final Object[] nextArray;

    private IterableBuilder__ArrayIterable__ArrayIterator(Class var1, Iterable[] var2) {
        this.iterables = var2;
        this.iterators = (Iterator[])IterableBuilder.m_01452803(Iterator.class, this.iterables.length);

        for (int var3 = 0; var3 < this.iterables.length; var3++) {
            this.iterators[var3] = var2[var3].iterator();
        }

        this.nextArray = IterableBuilder.m_01452803(var1, this.iterators.length);
    }

    private void cleanUp() {
        this.nextIterator = -1;
        Arrays.fill(this.iterators, null);
        Arrays.fill(this.nextArray, null);
    }

    @Override
    public boolean hasNext() {
        if (this.nextIterator == -2) {
            this.nextIterator = 0;

            for (Iterator var4 : this.iterators) {
                if (!var4.hasNext()) {
                    this.cleanUp();
                    break;
                }
            }

            return true;
        } else {
            if (this.nextIterator >= this.iterators.length) {
                for (this.nextIterator = this.iterators.length - 1; this.nextIterator >= 0; this.nextIterator--) {
                    Iterator var1 = this.iterators[this.nextIterator];
                    if (var1.hasNext()) {
                        break;
                    }

                    if (this.nextIterator == 0) {
                        this.cleanUp();
                        break;
                    }

                    var1 = this.iterables[this.nextIterator].iterator();
                    this.iterators[this.nextIterator] = var1;
                    if (!var1.hasNext()) {
                        this.cleanUp();
                        break;
                    }
                }
            }

            return this.nextIterator >= 0;
        }
    }

    public Object[] next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }

        while (this.nextIterator < this.iterators.length) {
            this.nextArray[this.nextIterator] = this.iterators[this.nextIterator].next();
            this.nextIterator++;
        }

        return (Object[])this.nextArray.clone();
    }
}

