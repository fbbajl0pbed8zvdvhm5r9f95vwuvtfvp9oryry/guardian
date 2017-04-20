package net.minecraft.client.tutorial;

import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TutorialSteps {
    MOVEMENT("movement", MovementTutorialStep::new),
    FIND_TREE("find_tree", FindTreeTutorialStep::new),
    PUNCH_TREE("punch_tree", PunchTreeTutorialStep::new),
    OPEN_INVENTORY("open_inventory", OpenInventoryTutorialStep::new),
    CRAFT_PLANKS("craft_planks", CraftPlanksTutorialStep::new),
    NONE("none", NoneTutorialStep::new);

    private final String id;
    private final Function<Tutorial, ? extends TutorialStep> factory;

    <T extends TutorialStep> TutorialSteps(String string, Function<Tutorial, T> function) {
        this.id = string;
        this.factory = function;
    }

    public TutorialStep create(Tutorial tutorial) {
        return this.factory.apply(tutorial);
    }

    public String getId() {
        return this.id;
    }

    public static TutorialSteps byId(String string) {
        for (TutorialSteps tutorialSteps : values()) {
            if (tutorialSteps.id.equals(string)) {
                return tutorialSteps;
            }
        }

        return NONE;
    }
}

