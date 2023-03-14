package net.minecraft.client.gui.screens.inventory.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Vector2i;
import org.joml.Vector2ic;

@Environment(EnvType.CLIENT)
public class DefaultTooltipPositioner implements ClientTooltipPositioner {
    public static final ClientTooltipPositioner INSTANCE = new DefaultTooltipPositioner();

    private DefaultTooltipPositioner() {
    }

    @Override
    public Vector2ic positionTooltip(Screen screen, int mouseX, int mouseY, int width, int height) {
        Vector2i vector2i = new Vector2i(mouseX, mouseY).add(12, -12);
        this.positionTooltip(screen, vector2i, width, height);
        return vector2i;
    }

    private void positionTooltip(Screen screen, Vector2i position, int width, int height) {
        if (position.x + width > screen.width) {
            position.x = Math.max(position.x - 24 - width, 4);
        }

        int i = height + 3;
        if (position.y + i > screen.height) {
            position.y = screen.height - i;
        }
    }
}

