package net.minecraft.client.tutorial;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.toast.TutorialToast;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class OpenInventoryTutorialStep implements TutorialStep {
    private static final Text TITLE = new TranslatableText("tutorial.open_inventory.title");
    private static final Text DESCRIPTION = new TranslatableText("tutorial.open_inventory.description", Tutorial.nameKey("inventory"));
    private final Tutorial tutorial;
    private TutorialToast toast;
    private int ticks;

    public OpenInventoryTutorialStep(Tutorial tutorial) {
        this.tutorial = tutorial;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.tutorial.getGameMode() != GameMode.SURVIVAL) {
            this.tutorial.setStep(TutorialSteps.NONE);
        } else {
            if (this.ticks >= 600 && this.toast == null) {
                this.toast = new TutorialToast(TutorialToast.Icon.RECIPE_BOOK, TITLE, DESCRIPTION, false);
                this.tutorial.getMinecraft().getToasts().add(this.toast);
            }
        }
    }

    @Override
    public void clear() {
        if (this.toast != null) {
            this.toast.hide();
            this.toast = null;
        }
    }

    @Override
    public void onOpenInventory() {
        this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
    }
}

