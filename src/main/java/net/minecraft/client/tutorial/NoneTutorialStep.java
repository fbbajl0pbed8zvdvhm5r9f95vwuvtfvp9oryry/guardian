package net.minecraft.client.tutorial;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NoneTutorialStep implements TutorialStep {
    private final Tutorial tutorial;

    public NoneTutorialStep(Tutorial tutorial) {
        this.tutorial = tutorial;
    }
}

