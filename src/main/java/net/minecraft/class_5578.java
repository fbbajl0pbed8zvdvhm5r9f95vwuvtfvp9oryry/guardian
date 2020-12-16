package net.minecraft;

import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLike;
import net.minecraft.util.math.Box;

public class class_5578<T extends EntityLike> implements class_5577<T> {
    private final class_5570<T> field_27258;
    private final class_5573<T> field_27259;

    public class_5578(class_5570<T> lvt1, class_5573<T> lvt2) {
        this.field_27258 = lvt1;
        this.field_27259 = lvt2;
    }

    @Nullable
    @Override
    public T getById(int id) {
        return this.field_27258.getEntity(id);
    }

    @Nullable
    @Override
    public T getByUuid(UUID uuid) {
        return this.field_27258.getEntity(uuid);
    }

    @Override
    public Iterable<T> iterate() {
        return this.field_27258.method_31751();
    }

    @Override
    public <U extends T> void method_31806(class_5575<T, U> lvt1, Consumer<U> consumer) {
        this.field_27258.method_31754(lvt1, consumer);
    }

    @Override
    public void method_31807(Box box, Consumer<T> consumer) {
        this.field_27259.method_31783(box, consumer);
    }

    @Override
    public <U extends T> void method_31805(class_5575<T, U> lvt1, Box box, Consumer<U> consumer) {
        this.field_27259.method_31773(lvt1, box, consumer);
    }
}

