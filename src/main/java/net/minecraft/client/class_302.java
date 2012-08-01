package net.minecraft.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;

@Environment(EnvType.CLIENT)
final class class_302 extends AbstractTexture {
    class_302(class_312 var1) {
        this.field_860 = var1;
    }

    public boolean method_750(Map var1) {
        return var1.containsKey(this.field_860);
    }

    @Override
    public String method_684() {
        return "\"" + this.field_860.method_707() + "\"";
    }

    public class_287 method_751(Map var1) {
        return (class_287)var1.get(this.field_860);
    }

    @Override
    public String toString() {
        return "a field called [\"" + this.field_860.method_707() + "\"]";
    }
}

