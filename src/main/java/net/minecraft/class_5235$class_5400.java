package net.minecraft;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class class_5235$class_5400 extends EditGameRulesScreen.AbstractRuleWidget {
    private final List<StringRenderable> field_25629;
    protected final List<Element> field_25630;

    public class_5235$class_5400(EditGameRulesScreen editGameRulesScreen, @Nullable List list, Text text) {
        super(list);
        this.field_25631 = editGameRulesScreen;
        this.field_25630 = Lists.newArrayList();
        this.field_25629 = EditGameRulesScreen.method_29984(editGameRulesScreen).textRenderer.wrapLines(text, 175);
    }

    @Override
    public List<? extends Element> children() {
        return this.field_25630;
    }

    protected void method_29989(MatrixStack matrixStack, int i, int j) {
        if (this.field_25629.size() == 1) {
            EditGameRulesScreen.method_27629(this.field_25631).textRenderer.draw(matrixStack, this.field_25629.get(0), j, i + 5, 16777215);
        } else if (this.field_25629.size() >= 2) {
            EditGameRulesScreen.method_29985(this.field_25631).textRenderer.draw(matrixStack, this.field_25629.get(0), j, i, 16777215);
            EditGameRulesScreen.method_29986(this.field_25631).textRenderer.draw(matrixStack, this.field_25629.get(1), j, i + 10, 16777215);
        }
    }
}

