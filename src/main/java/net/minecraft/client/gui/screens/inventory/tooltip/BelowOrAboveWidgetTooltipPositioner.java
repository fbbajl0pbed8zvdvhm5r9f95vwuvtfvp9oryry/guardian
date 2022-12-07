package net.minecraft.client.gui.screens.inventory.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Vector2i;
import org.joml.Vector2ic;

@Environment(EnvType.CLIENT)
public class BelowOrAboveWidgetTooltipPositioner implements ClientTooltipPositioner {
    private final AbstractWidget widget;

    public BelowOrAboveWidgetTooltipPositioner(AbstractWidget widget) {
        this.widget = widget;
    }

    @Override
    public Vector2ic positionTooltip(Screen screen, int mouseX, int mouseY, int width, int height) {
        Vector2i vector2i = new Vector2i();
        vector2i.x = this.widget.getX() + 3;
        vector2i.y = this.widget.getY() + this.widget.getHeight() + 3 + 1;
        if (vector2i.y + height + 3 > screen.height) {
            vector2i.y = this.widget.getY() - height - 3 - 1;
        }

        if (vector2i.x + width > screen.width) {
            vector2i.x = Math.max(this.widget.getX() + this.widget.getWidth() - width - 3, 4);
        }

        return vector2i;
    }
}

