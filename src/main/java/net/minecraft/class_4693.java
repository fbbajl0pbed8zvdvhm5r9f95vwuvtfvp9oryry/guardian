package net.minecraft;

import java.util.Iterator;
import java.util.List;
import net.minecraft.test.GameTest;

public class class_4693 {
    private final GameTest field_21457;
    private final List<class_4692> field_21458;
    private long field_21459;

    public void method_23643(long l) {
        try {
            this.method_23645(l);
        } catch (Exception var4) {
        }
    }

    public void method_23644(long l) {
        try {
            this.method_23645(l);
        } catch (Exception exception) {
            this.field_21457.fail(exception);
        }
    }

    private void method_23645(long l) {
        Iterator<class_4692> iterator = this.field_21458.iterator();

        while (iterator.hasNext()) {
            class_4692 lvt4 = iterator.next();
            lvt4.field_21451.run();
            iterator.remove();
            long m = l - this.field_21459;
            long n = this.field_21459;
            this.field_21459 = l;
            if (lvt4.field_21450 != null && lvt4.field_21450 != m) {
                this.field_21457.fail(new class_4512("Succeeded in invalid tick: expected " + (n + lvt4.field_21450) + ", but current tick is " + l));
                break;
            }
        }
    }
}

