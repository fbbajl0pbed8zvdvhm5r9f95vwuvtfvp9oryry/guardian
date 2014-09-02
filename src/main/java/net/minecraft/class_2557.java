package net.minecraft;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.util.CollectionBuilders;

class class_2557 extends UnmodifiableIterator {
    private int field_11449 = -2;
    private final Iterable[] field_11450;
    private final Iterator[] field_11451;
    private final Object[] field_11452;

    private class_2557(Class var1, Iterable[] var2) {
        this.field_11450 = var2;
        this.field_11451 = (Iterator[])CollectionBuilders.method_10514(Iterator.class, this.field_11450.length);

        for (int var3 = 0; var3 < this.field_11450.length; var3++) {
            this.field_11451[var3] = var2[var3].iterator();
        }

        this.field_11452 = CollectionBuilders.method_10514(var1, this.field_11451.length);
    }

    private void method_10522() {
        this.field_11449 = -1;
        Arrays.fill(this.field_11451, null);
        Arrays.fill(this.field_11452, null);
    }

    @Override
    public boolean hasNext() {
        if (this.field_11449 == -2) {
            this.field_11449 = 0;

            for (Iterator var4 : this.field_11451) {
                if (!var4.hasNext()) {
                    this.method_10522();
                    break;
                }
            }

            return true;
        } else {
            if (this.field_11449 >= this.field_11451.length) {
                for (this.field_11449 = this.field_11451.length - 1; this.field_11449 >= 0; this.field_11449--) {
                    Iterator var1 = this.field_11451[this.field_11449];
                    if (var1.hasNext()) {
                        break;
                    }

                    if (this.field_11449 == 0) {
                        this.method_10522();
                        break;
                    }

                    var1 = this.field_11450[this.field_11449].iterator();
                    this.field_11451[this.field_11449] = var1;
                    if (!var1.hasNext()) {
                        this.method_10522();
                        break;
                    }
                }
            }

            return this.field_11449 >= 0;
        }
    }

    public Object[] next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }

        while (this.field_11449 < this.field_11451.length) {
            this.field_11452[this.field_11449] = this.field_11451[this.field_11449].next();
            this.field_11449++;
        }

        return (Object[])this.field_11452.clone();
    }
}

