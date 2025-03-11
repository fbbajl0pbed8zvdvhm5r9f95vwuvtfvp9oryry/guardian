package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;

public interface class_10927 {
    class_10927 field_58137 = new class_10927() {
        @Override
        public void method_68807(class_10938 lvt1) {
        }

        @Override
        public void method_68806(ItemStack itemStack) {
        }

        @Override
        public boolean method_68808(ItemStack itemStack) {
            return true;
        }
    };

    void method_68806(ItemStack itemStack);

    void method_68807(class_10938 var1);

    boolean method_68808(ItemStack itemStack);

    class class_10928 implements class_10927 {
        private final class_10936.class_10937 field_58138;
        @Nullable
        private ItemStack field_58139 = null;
        @Nullable
        private class_10938 field_58140 = null;

        public class_10928(class_10936.class_10937 function) {
            this.field_58138 = function;
        }

        @Override
        public void method_68806(ItemStack itemStack) {
            this.field_58139 = itemStack.copy();
            this.field_58140 = null;
        }

        @Override
        public void method_68807(class_10938 lvt1) {
            this.field_58139 = null;
            this.field_58140 = lvt1;
        }

        @Override
        public boolean method_68808(ItemStack itemStack) {
            if (this.field_58139 != null) {
                return ItemStack.areEqual(this.field_58139, itemStack);
            } else if (this.field_58140 != null && this.field_58140.method_68850(itemStack, this.field_58138)) {
                this.field_58139 = itemStack.copy();
                return true;
            } else {
                return false;
            }
        }

        public void method_68809(class_10927.class_10928 lvt1) {
            this.field_58139 = lvt1.field_58139;
            this.field_58140 = lvt1.field_58140;
        }
    }
}

