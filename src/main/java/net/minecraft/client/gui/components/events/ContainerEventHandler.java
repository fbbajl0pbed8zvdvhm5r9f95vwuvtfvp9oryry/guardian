package net.minecraft.client.gui.components.events;

import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ContainerEventHandler extends GuiEventListener {
    List<? extends GuiEventListener> children();

    /**
     * Returns the first event listener that intersects with the mouse coordinates.
     */
    default Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        for (GuiEventListener guiEventListener : this.children()) {
            if (guiEventListener.isMouseOver(mouseX, mouseY)) {
                return Optional.of(guiEventListener);
            }
        }

        return Optional.empty();
    }

    @Override
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        GuiEventListener guiEventListener = null;

        for (GuiEventListener guiEventListener2 : List.copyOf(this.children())) {
            if (guiEventListener2.mouseClicked(mouseX, mouseY, button)) {
                guiEventListener = guiEventListener2;
            }
        }

        if (guiEventListener != null) {
            this.setFocused(guiEventListener);
            if (button == 0) {
                this.setDragging(true);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.setDragging(false);
        return this.getChildAt(mouseX, mouseY).filter(guiEventListener -> guiEventListener.mouseReleased(mouseX, mouseY, button)).isPresent();
    }

    @Override
    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return this.getFocused() != null && this.isDragging() && button == 0 ? this.getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY) : false;
    }

    boolean isDragging();

    void setDragging(boolean isDragging);

    @Override
    default boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.getChildAt(mouseX, mouseY).filter(guiEventListener -> guiEventListener.mouseScrolled(mouseX, mouseY, delta)).isPresent();
    }

    @Override
    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.getFocused() != null && this.getFocused().keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return this.getFocused() != null && this.getFocused().keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean charTyped(char codePoint, int modifiers) {
        return this.getFocused() != null && this.getFocused().charTyped(codePoint, modifiers);
    }

    @Nullable
    GuiEventListener getFocused();

    void setFocused(@Nullable GuiEventListener focused);

    default void setInitialFocus(@Nullable GuiEventListener eventListener) {
        this.setFocused(eventListener);
        eventListener.changeFocus(true);
    }

    default void magicalSpecialHackyFocus(@Nullable GuiEventListener eventListener) {
        this.setFocused(eventListener);
    }

    @Override
    default boolean changeFocus(boolean focus) {
        GuiEventListener guiEventListener = this.getFocused();
        boolean bl = guiEventListener != null;
        if (bl && guiEventListener.changeFocus(focus)) {
            return true;
        }

        List<? extends GuiEventListener> list = this.children();
        int i = list.indexOf(guiEventListener);
        int j;
        if (bl && i >= 0) {
            j = i + (focus ? 1 : 0);
        } else if (focus) {
            j = 0;
        } else {
            j = list.size();
        }

        ListIterator<? extends GuiEventListener> listIterator = list.listIterator(j);
        BooleanSupplier booleanSupplier = focus ? listIterator::hasNext : listIterator::hasPrevious;
        Supplier<? extends GuiEventListener> supplier = focus ? listIterator::next : listIterator::previous;

        while (booleanSupplier.getAsBoolean()) {
            GuiEventListener guiEventListener2 = supplier.get();
            if (guiEventListener2.changeFocus(focus)) {
                this.setFocused(guiEventListener2);
                return true;
            }
        }

        this.setFocused(null);
        return false;
    }
}

