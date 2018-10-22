package net.minecraft;

public interface class_4051 {
    default <R extends class_4035> class_4037<R> method_17877(class_4039<R> lvt1) {
        return lvt2 -> lvt1.method_17845(lvt2, (i, j) -> {
            lvt1.method_17844(i + lvt2.method_17838(), j + lvt2.method_17839());
            return this.method_17880(lvt1, lvt2, i, j);
        });
    }

    int method_17880(class_4040 var1, class_4036 var2, int i, int j);
}

