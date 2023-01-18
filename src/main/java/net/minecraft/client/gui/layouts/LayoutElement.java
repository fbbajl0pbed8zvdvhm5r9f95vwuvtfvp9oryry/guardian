package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;

@Environment(EnvType.CLIENT)
public interface LayoutElement {
    void setX(int var1);

    void setY(int var1);

    int getX();

    int getY();

    int getWidth();

    int getHeight();

    default void setPosition(int i, int j) {
        this.setX(i);
        this.setY(j);
    }

    void visitWidgets(Consumer<AbstractWidget> var1);
}

