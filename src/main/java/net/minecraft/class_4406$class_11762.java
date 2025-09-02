package net.minecraft;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.NarratedMultilineTextWidget;
import net.minecraft.client.realms.gui.screen.tab.RealmsPlayerTab;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
class class_4406$class_11762 extends class_4406$class_11761 {
    private final TextRenderer field_62103;
    private String field_62104;
    private final NarratedMultilineTextWidget field_62105;

    public class_4406$class_11762(final RealmsPlayerTab param1, final TextRenderer textRenderer) {
        this.field_62102 = var1;
        this.field_62104 = "";
        this.field_62103 = textRenderer;
        this.field_62105 = new NarratedMultilineTextWidget(
            var1.playerList.getRowWidth(),
            Text.translatable("mco.configure.world.invited.number", "").formatted(Formatting.UNDERLINE),
            textRenderer,
            false,
            NarratedMultilineTextWidget.BackgroundRendering.ON_FOCUS,
            4
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
        String string = this.field_62102.serverData.players != null ? Integer.toString(this.field_62102.serverData.players.size()) : "0";
        if (!string.equals(this.field_62104)) {
            this.field_62104 = string;
            MutableText mutableText = Text.translatable("mco.configure.world.invited.number", string);
            this.field_62105.setMessage(mutableText.formatted(Formatting.UNDERLINE));
        }

        this.field_62105
            .setPosition(
                this.getX() + this.getWidth() / 2 - this.field_62103.getWidth(this.field_62105.getMessage()) / 2, this.getY() + this.getHeight() / 2 - 9 / 2
            );
        this.field_62105.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public List<? extends Selectable> selectableChildren() {
        return List.of(this.field_62105);
    }

    @Override
    public List<? extends Element> children() {
        return List.of(this.field_62105);
    }
}

