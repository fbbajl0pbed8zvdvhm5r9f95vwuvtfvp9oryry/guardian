package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class class_429 extends DrawableHelper {
    private List field_1435 = new ArrayList();
    private Minecraft field_1436;

    public class_429(Minecraft var1) {
        this.field_1436 = var1;
    }

    public void method_1164() {
        for (int var1 = 0; var1 < this.field_1435.size(); var1++) {
            class_427 var2 = (class_427)this.field_1435.get(var1);
            var2.method_1161();
            var2.method_1162(this);
            if (var2.field_1422) {
                this.field_1435.remove(var1--);
            }
        }
    }

    public void method_1165(float var1) {
        this.field_1436.textureManager.bindTexture(this.field_1436.textureManager.getTextureFromPath("/gui/particles.png"));

        for (int var2 = 0; var2 < this.field_1435.size(); var2++) {
            class_427 var3 = (class_427)this.field_1435.get(var2);
            int var4 = (int)(var3.field_1417 + (var3.field_1415 - var3.field_1417) * var1 - 4.0);
            int var5 = (int)(var3.field_1418 + (var3.field_1416 - var3.field_1418) * var1 - 4.0);
            float var6 = (float)(var3.field_1432 + (var3.field_1428 - var3.field_1432) * var1);
            float var7 = (float)(var3.field_1429 + (var3.field_1425 - var3.field_1429) * var1);
            float var8 = (float)(var3.field_1430 + (var3.field_1426 - var3.field_1430) * var1);
            float var9 = (float)(var3.field_1431 + (var3.field_1427 - var3.field_1431) * var1);
            GL11.glColor4f(var7, var8, var9, var6);
            this.drawTexture(var4, var5, 40, 0, 8, 8);
        }
    }
}

