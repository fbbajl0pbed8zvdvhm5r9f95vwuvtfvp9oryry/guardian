package net.minecraft.advancements;

import java.util.Collection;

public interface RequirementsStrategy {
    RequirementsStrategy AND = requirements -> {
        String[][] strings = new String[requirements.size()][];
        int i = 0;

        for (String string : requirements) {
            strings[i++] = new String[]{string};
        }

        return strings;
    };
    RequirementsStrategy OR = requirements -> new String[][]{requirements.toArray(new String[0])};

    String[][] createRequirements(Collection<String> requirements);
}

