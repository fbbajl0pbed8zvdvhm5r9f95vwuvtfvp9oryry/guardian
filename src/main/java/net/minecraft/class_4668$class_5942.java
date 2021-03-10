package net.minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderPhase;

@Environment(EnvType.CLIENT)
public class class_4668$class_5942 extends RenderPhase {
    private final Optional<Supplier<class_5944>> field_29455;

    public class_4668$class_5942(Supplier<class_5944> supplier) {
        super("shader", () -> RenderSystem.setShader(supplier), () -> {});
        this.field_29455 = Optional.of(supplier);
    }

    public class_4668$class_5942() {
        super("shader", () -> RenderSystem.setShader(() -> null), () -> {});
        this.field_29455 = Optional.empty();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            class_4668$class_5942 renderPhase = (class_4668$class_5942)object;
            return this.field_29455.equals(renderPhase.field_29455);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_29455.hashCode();
    }

    @Override
    public String toString() {
        return this.name + '[' + this.field_29455 + "]";
    }
}

