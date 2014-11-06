package net.minecraft;

import com.google.common.collect.AbstractIterator;

class class_4873 extends AbstractIterator {
    private class_2553 field_11442;

    class_4873(class_4872 var1) {
        this.field_11441 = var1;
        this.field_11442 = null;
    }

    protected class_2553 computeNext() {
        if (this.field_11442 == null) {
            this.field_11442 = new class_2553(this.field_11441.field_11439.getX(), this.field_11441.field_11439.getY(), this.field_11441.field_11439.getZ());
            return this.field_11442;
        }

        if (this.field_11442.equals(this.field_11441.field_11440)) {
            return (class_2553)this.endOfData();
        }

        int var1 = this.field_11442.getX();
        int var2 = this.field_11442.getY();
        int var3 = this.field_11442.getZ();
        if (var1 < this.field_11441.field_11440.getX()) {
            var1++;
        } else if (var2 < this.field_11441.field_11440.getY()) {
            var1 = this.field_11441.field_11439.getX();
            var2++;
        } else if (var3 < this.field_11441.field_11440.getZ()) {
            var1 = this.field_11441.field_11439.getX();
            var2 = this.field_11441.field_11439.getY();
            var3++;
        }

        class_2553.method_10510(this.field_11442, var1);
        class_2553.method_10511(this.field_11442, var2);
        class_2553.method_10513(this.field_11442, var3);
        return this.field_11442;
    }
}

