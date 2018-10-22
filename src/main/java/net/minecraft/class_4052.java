package net.minecraft;

public interface class_4052 extends class_4060 {
    default <R extends class_4035> class_4037<R> method_17883(class_4039<R> lvt1, class_4037<R> lvt2) {
        return lvt3 -> {
            R lvt4 = lvt2.make(this.method_17893(lvt3));
            return lvt1.method_17846(lvt3, (i, j) -> {
                lvt1.method_17844(i + lvt3.method_17838(), j + lvt3.method_17839());
                return this.method_17882(lvt1, lvt3, lvt4, i, j);
            }, lvt4);
        };
    }

    int method_17882(class_4039<?> var1, class_4036 var2, class_4035 var3, int i, int j);
}

