package net.minecraft.scoreboard.criterion;

public class ReadOnlyCriterion extends GenericCriterion {
    public ReadOnlyCriterion(String string) {
        super(string);
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }
}

