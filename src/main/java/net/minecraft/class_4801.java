package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.Transformation;

@Environment(EnvType.CLIENT)
public class class_4801 {
    public static final class_4801 field_22372 = new class_4801(Transformation.DEFAULT, Transformation.DEFAULT, Transformation.DEFAULT, Transformation.DEFAULT);
    public final Transformation field_22373;
    public final Transformation field_22374;
    public final Transformation field_22375;
    public final Transformation field_22376;

    public class_4801(Transformation var1, Transformation var2, Transformation var3, Transformation var4) {
        this.field_22373 = var1;
        this.field_22374 = var2;
        this.field_22375 = var3;
        this.field_22376 = var4;
    }
}

