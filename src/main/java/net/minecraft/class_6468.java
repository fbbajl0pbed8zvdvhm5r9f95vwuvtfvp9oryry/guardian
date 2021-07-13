package net.minecraft;

public interface class_6468<C> {
    float apply(C object);

    default class_6468<C> method_37749(class_6468<C> lvt1, class_6462.class_6465 lvt2) {
        return object -> lvt2.combine(this.apply(object), lvt1.apply(object));
    }
}

