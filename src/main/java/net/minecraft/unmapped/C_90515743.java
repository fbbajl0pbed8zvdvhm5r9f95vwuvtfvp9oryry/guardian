package net.minecraft.unmapped;

import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public interface C_90515743 extends GuiEventListener {
    List<? extends GuiEventListener> getChildren();

    default Optional<GuiEventListener> m_60825575(double d, double e) {
        for (GuiEventListener guiEventListener : this.getChildren()) {
            if (guiEventListener.m_74503738(d, e)) {
                return Optional.of(guiEventListener);
            }
        }

        return Optional.empty();
    }

    @Override
    default boolean mouseClicked(double d, double e, int i) {
        for (GuiEventListener guiEventListener : this.getChildren()) {
            if (guiEventListener.mouseClicked(d, e, i)) {
                this.m_57880574(guiEventListener);
                if (i == 0) {
                    this.setDragging(true);
                }

                return true;
            }
        }

        return false;
    }

    @Override
    default boolean mouseReleased(double d, double e, int i) {
        this.setDragging(false);
        return this.m_60825575(d, e).filter(guiEventListener -> guiEventListener.mouseReleased(d, e, i)).isPresent();
    }

    @Override
    default boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.m_47978329() != null && this.isDragging() && i == 0 ? this.m_47978329().mouseDragged(d, e, i, f, g) : false;
    }

    boolean isDragging();

    void setDragging(boolean bl);

    @Override
    default boolean mouseScrolled(double d, double e, double f) {
        return this.m_60825575(d, e).filter(guiEventListener -> guiEventListener.mouseScrolled(d, e, f)).isPresent();
    }

    @Override
    default boolean keyPressed(int i, int j, int k) {
        return this.m_47978329() != null && this.m_47978329().keyPressed(i, j, k);
    }

    @Override
    default boolean keyReleased(int i, int j, int k) {
        return this.m_47978329() != null && this.m_47978329().keyReleased(i, j, k);
    }

    @Override
    default boolean charTyped(char c, int i) {
        return this.m_47978329() != null && this.m_47978329().charTyped(c, i);
    }

    @Nullable
    GuiEventListener m_47978329();

    void setFocused(@Nullable GuiEventListener guiEventListener);

    default void m_57880574(@Nullable GuiEventListener guiEventListener) {
        GuiEventListener guiEventListener2 = this.m_47978329();
        if (guiEventListener2 != guiEventListener) {
            if (guiEventListener2 != null) {
                guiEventListener2.changeFocus(true, false);
            }

            if (guiEventListener != null) {
                guiEventListener.changeFocus(true, true);
            }

            this.setFocused(guiEventListener);
        }
    }

    default void m_53778949(@Nullable GuiEventListener guiEventListener) {
        this.m_57880574(guiEventListener);
    }

    default void m_14484882(@Nullable GuiEventListener guiEventListener) {
        this.m_57880574(guiEventListener);
    }

    @Override
    default boolean m_92379633(boolean bl) {
        GuiEventListener guiEventListener = this.m_47978329();
        boolean bl2 = guiEventListener != null;
        if (bl2) {
            if (guiEventListener.m_92379633(bl)) {
                return true;
            }

            guiEventListener.changeFocus(bl, false);
        }

        List<? extends GuiEventListener> list = this.getChildren();
        int i = list.indexOf(guiEventListener);
        int j;
        if (bl2 && i >= 0) {
            j = i + (bl ? 1 : 0);
        } else if (bl) {
            j = 0;
        } else {
            j = list.size();
        }

        ListIterator<? extends GuiEventListener> listIterator = list.listIterator(j);
        BooleanSupplier booleanSupplier = bl ? listIterator::hasNext : listIterator::hasPrevious;
        Supplier<? extends GuiEventListener> supplier = bl ? listIterator::next : listIterator::previous;

        while (booleanSupplier.getAsBoolean()) {
            GuiEventListener guiEventListener2 = supplier.get();
            if (guiEventListener2.m_09071144()) {
                guiEventListener2.changeFocus(bl, true);
                this.setFocused(guiEventListener2);
                return true;
            }
        }

        this.setFocused(null);
        return false;
    }
}

