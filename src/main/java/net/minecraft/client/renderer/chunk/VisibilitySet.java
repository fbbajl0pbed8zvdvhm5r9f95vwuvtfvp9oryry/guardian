package net.minecraft.client.renderer.chunk;

import java.util.BitSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Direction;

@Environment(EnvType.CLIENT)
public class VisibilitySet {
    private static final int FACINGS = Direction.values().length;
    private final BitSet data = new BitSet(FACINGS * FACINGS);

    public void add(Set<Direction> facing) {
        for (Direction direction : facing) {
            for (Direction direction2 : facing) {
                this.set(direction, direction2, true);
            }
        }
    }

    public void set(Direction facing, Direction facing2, boolean value) {
        this.data.set(facing.ordinal() + facing2.ordinal() * FACINGS, value);
        this.data.set(facing2.ordinal() + facing.ordinal() * FACINGS, value);
    }

    public void setAll(boolean visible) {
        this.data.set(0, this.data.size(), visible);
    }

    public boolean visibilityBetween(Direction facing, Direction facing2) {
        return this.data.get(facing.ordinal() + facing2.ordinal() * FACINGS);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(' ');

        for (Direction direction : Direction.values()) {
            stringBuilder.append(' ').append(direction.toString().toUpperCase().charAt(0));
        }

        stringBuilder.append('\n');

        for (Direction direction2 : Direction.values()) {
            stringBuilder.append(direction2.toString().toUpperCase().charAt(0));

            for (Direction direction3 : Direction.values()) {
                if (direction2 == direction3) {
                    stringBuilder.append("  ");
                } else {
                    boolean bl = this.visibilityBetween(direction2, direction3);
                    stringBuilder.append(' ').append((char)(bl ? 'Y' : 'n'));
                }
            }

            stringBuilder.append('\n');
        }

        return stringBuilder.toString();
    }
}

