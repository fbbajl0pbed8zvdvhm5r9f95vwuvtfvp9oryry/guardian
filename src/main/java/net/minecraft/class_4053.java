package net.minecraft;

public interface class_4053 extends class_4060 {
    default <R extends class_4035> class_4037<R> method_17887(class_4039<R> lvt1, class_4037<R> lvt2, class_4037<R> lvt3) {
        return lvt4 -> {
            R lvt5 = lvt2.make(this.method_17893(lvt4));
            R lvt6 = lvt3.make(this.method_17893(lvt4));
            return lvt1.method_17847(lvt4, (i, j) -> {
                lvt1.method_17844(i + lvt4.method_17838(), j + lvt4.method_17839());
                return this.method_17888(lvt1, lvt4, lvt5, lvt6, i, j);
            }, lvt5, lvt6);
        };
    }

    int method_17888(class_4040 var1, class_4036 var2, class_4035 var3, class_4035 var4, int i, int j);
}

