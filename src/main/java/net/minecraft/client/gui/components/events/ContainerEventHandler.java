package net.minecraft.client.gui.components.events;

import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ContainerEventHandler extends GuiEventListener {
    List<? extends GuiEventListener> children();

    default Optional<GuiEventListener> getChildAt(double d, double e) {
        Iterator var5 = this.children().iterator();

        GuiEventListener guiEventListener;
        do {
            if (!var5.hasNext()) {
                return Optional.empty();
            }

            guiEventListener = (GuiEventListener)var5.next();
        } while(!guiEventListener.isMouseOver(d, e));

        return Optional.of(guiEventListener);
    }

    default boolean mouseClicked(double d, double e, int i) {
        GuiEventListener guiEventListener = null;
        List<GuiEventListener> list = List.copyOf(this.children());
        Iterator var8 = list.iterator();

        while(var8.hasNext()) {
            GuiEventListener guiEventListener2 = (GuiEventListener)var8.next();
            if (guiEventListener2.mouseClicked(d, e, i)) {
                guiEventListener = guiEventListener2;
            }
        }

        if (guiEventListener != null) {
            this.setFocused(guiEventListener);
            if (i == 0) {
                this.setDragging(true);
            }

            return true;
        } else {
            return false;
        }
    }

    default boolean mouseReleased(double d, double e, int i) {
        this.setDragging(false);
        return this.getChildAt(d, e).filter((guiEventListener) -> {
            return guiEventListener.mouseReleased(d, e, i);
        }).isPresent();
    }

    default boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.getFocused() != null && this.isDragging() && i == 0 ? this.getFocused().mouseDragged(d, e, i, f, g) : false;
    }

    boolean isDragging();

    void setDragging(boolean var1);

    default boolean mouseScrolled(double d, double e, double f) {
        return this.getChildAt(d, e).filter((guiEventListener) -> {
            return guiEventListener.mouseScrolled(d, e, f);
        }).isPresent();
    }

    default boolean keyPressed(int i, int j, int k) {
        return this.getFocused() != null && this.getFocused().keyPressed(i, j, k);
    }

    default boolean keyReleased(int i, int j, int k) {
        return this.getFocused() != null && this.getFocused().keyReleased(i, j, k);
    }

    default boolean charTyped(char c, int i) {
        return this.getFocused() != null && this.getFocused().charTyped(c, i);
    }

    @Nullable
    GuiEventListener getFocused();

    void setFocused(@Nullable GuiEventListener var1);

    default void setInitialFocus(@Nullable GuiEventListener guiEventListener) {
        this.setFocused(guiEventListener);
        guiEventListener.changeFocus(true);
    }

    default void magicalSpecialHackyFocus(@Nullable GuiEventListener guiEventListener) {
        this.setFocused(guiEventListener);
    }

    default boolean changeFocus(boolean bl) {
        GuiEventListener guiEventListener = this.getFocused();
        boolean bl2 = guiEventListener != null;
        if (bl2 && guiEventListener.changeFocus(bl)) {
            return true;
        } else {
            List<? extends GuiEventListener> list = this.children();
            int i = list.indexOf(guiEventListener);
            int l;
            if (bl2 && i >= 0) {
                l = i + (bl ? 1 : 0);
            } else if (bl) {
                l = 0;
            } else {
                l = list.size();
            }

            ListIterator<? extends GuiEventListener> listIterator = list.listIterator(l);
            BooleanSupplier var10000;
            if (bl) {
                Objects.requireNonNull(listIterator);
                var10000 = listIterator::hasNext;
            } else {
                Objects.requireNonNull(listIterator);
                var10000 = listIterator::hasPrevious;
            }

            BooleanSupplier booleanSupplier = var10000;
            Supplier var11;
            if (bl) {
                Objects.requireNonNull(listIterator);
                var11 = listIterator::next;
            } else {
                Objects.requireNonNull(listIterator);
                var11 = listIterator::previous;
            }

            Supplier<? extends GuiEventListener> supplier = var11;

            GuiEventListener guiEventListener2;
            do {
                if (!booleanSupplier.getAsBoolean()) {
                    this.setFocused((GuiEventListener)null);
                    return false;
                }

                guiEventListener2 = (GuiEventListener)supplier.get();
            } while(!guiEventListener2.changeFocus(bl));

            this.setFocused(guiEventListener2);
            return true;
        }
    }
}

