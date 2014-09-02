package net.minecraft;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
class class_4845 implements Comparator {
    class_4845(ModelLoader var1) {
        this.field_11317 = var1;
    }

    public int compare(ModelIdentifier var1, ModelIdentifier var2) {
        return var1.toString().compareTo(var2.toString());
    }
}

