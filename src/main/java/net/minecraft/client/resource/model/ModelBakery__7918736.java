package net.minecraft.client.resource.model;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
class ModelBakery__7918736 implements Comparator {
    ModelBakery__7918736(ModelBakery var1) {
        this.f_4718422 = var1;
    }

    public int compare(ModelIdentifier var1, ModelIdentifier var2) {
        return var1.toString().compareTo(var2.toString());
    }
}

