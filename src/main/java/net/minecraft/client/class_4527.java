package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
class class_4527 extends ListWidget {
    public class_4527(class_4526 var1) {
        super(class_4526.method_21781(var1), var1.width, var1.height, 32, var1.height - 65 + 4, 18);
        this.field_22353 = var1;
    }

    @Override
    protected int getEntryCount() {
        return class_4526.method_21783(this.field_22353).size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        class_4526.method_21782(this.field_22353, (class_4528)class_4526.method_21783(this.field_22353).get(var1));
        class_4526.method_21784(this.field_22353).message = Language.getInstance().translate("gui.done");
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return ((class_4528)class_4526.method_21783(this.field_22353).get(var1)).field_22355.equals(class_4526.method_21785(this.field_22353).field_22355);
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 18;
    }

    @Override
    protected void renderBackground() {
        this.field_22353.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        class_4526.method_21786(this.field_22353).setRightToLeft(true);
        int var10003 = this.field_22353.width / 2;
        this.field_22353
            .drawCenteredString(
                class_4526.method_21787(this.field_22353),
                ((class_4528)class_4526.method_21783(this.field_22353).get(var1)).field_22355,
                var10003,
                var3 + 1,
                16777215
            );
    }
}

