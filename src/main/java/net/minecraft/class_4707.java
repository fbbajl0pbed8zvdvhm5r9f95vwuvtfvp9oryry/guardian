package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4707 implements Callable {
    class_4707(LevelProperties var1) {
        this.field_4989 = var1;
    }

    public String call() {
        return String.format(
            "ID %02d - %s, ver %d. Features enabled: %b",
            LevelProperties.method_4129(this.field_4989).getId(),
            LevelProperties.method_4129(this.field_4989).getName(),
            LevelProperties.method_4129(this.field_4989).getVersion(),
            LevelProperties.method_4132(this.field_4989)
        );
    }
}

