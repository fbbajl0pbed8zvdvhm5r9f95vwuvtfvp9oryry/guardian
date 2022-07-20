package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.text.Text;

public class class_7642 {
    @Nullable
    private class_7642.class_7643 field_39909;

    public void method_45036(String string, Text text) {
        this.field_39909 = new class_7642.class_7643(string, text);
    }

    @Nullable
    public Text method_45035(String string) {
        class_7642.class_7643 record = this.field_39909;
        if (record != null && record.method_45037(string)) {
            this.field_39909 = null;
            return record.preview();
        } else {
            return null;
        }
    }

    record class_7643(String query, Text preview) {
        public boolean method_45037(String string) {
            return this.query.equals(string);
        }
    }
}

