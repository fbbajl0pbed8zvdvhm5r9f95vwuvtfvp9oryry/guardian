package net.minecraft.client.tutorial;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Mouse;
import net.minecraft.client.entity.living.player.Input;
import net.minecraft.client.gui.toast.TutorialToast;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class MovementTutorialStep implements TutorialStep {
    private static final Text MOVE_TITLE = new TranslatableText(
        "tutorial.move.title", Tutorial.nameKey("forward"), Tutorial.nameKey("left"), Tutorial.nameKey("back"), Tutorial.nameKey("right")
    );
    private static final Text MOVE_DESCRIPTION = new TranslatableText("tutorial.move.description", Tutorial.nameKey("jump"));
    private static final Text LOOK_TITLE = new TranslatableText("tutorial.look.title");
    private static final Text LOOK_DESCRIPTION = new TranslatableText("tutorial.look.description");
    private final Tutorial tutorial;
    private TutorialToast moveToast;
    private TutorialToast lookToast;
    private int ticks;
    private int moveTicks;
    private int lookTicks;
    private boolean moved;
    private boolean looked;
    private int moveTime = -1;
    private int lookTime = -1;

    public MovementTutorialStep(Tutorial tutorial) {
        this.tutorial = tutorial;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.moved) {
            this.moveTicks++;
            this.moved = false;
        }

        if (this.looked) {
            this.lookTicks++;
            this.looked = false;
        }

        if (this.moveTime == -1 && this.moveTicks > 40) {
            if (this.moveToast != null) {
                this.moveToast.hide();
                this.moveToast = null;
            }

            this.moveTime = this.ticks;
        }

        if (this.lookTime == -1 && this.lookTicks > 40) {
            if (this.lookToast != null) {
                this.lookToast.hide();
                this.lookToast = null;
            }

            this.lookTime = this.ticks;
        }

        if (this.moveTime != -1 && this.lookTime != -1) {
            if (this.tutorial.getGameMode() == GameMode.SURVIVAL) {
                this.tutorial.setStep(TutorialSteps.FIND_TREE);
            } else {
                this.tutorial.setStep(TutorialSteps.NONE);
            }
        }

        if (this.moveToast != null) {
            this.moveToast.setProgress(this.moveTicks / 40.0F);
        }

        if (this.lookToast != null) {
            this.lookToast.setProgress(this.lookTicks / 40.0F);
        }

        if (this.ticks >= 100) {
            if (this.moveTime == -1 && this.moveToast == null) {
                this.moveToast = new TutorialToast(TutorialToast.Icon.MOVEMENT_KEYS, MOVE_TITLE, MOVE_DESCRIPTION, true);
                this.tutorial.getMinecraft().getToasts().add(this.moveToast);
            } else if (this.moveTime != -1 && this.ticks - this.moveTime >= 20 && this.lookTime == -1 && this.lookToast == null) {
                this.lookToast = new TutorialToast(TutorialToast.Icon.MOUSE, LOOK_TITLE, LOOK_DESCRIPTION, true);
                this.tutorial.getMinecraft().getToasts().add(this.lookToast);
            }
        }
    }

    @Override
    public void clear() {
        if (this.moveToast != null) {
            this.moveToast.hide();
            this.moveToast = null;
        }

        if (this.lookToast != null) {
            this.lookToast.hide();
            this.lookToast = null;
        }
    }

    @Override
    public void onPlayerInput(Input input) {
        if (input.forward || input.backward || input.left || input.right || input.jumping) {
            this.moved = true;
        }
    }

    @Override
    public void onMouseInput(Mouse mouse) {
        if (MathHelper.abs(mouse.x) > 0.01 || MathHelper.abs(mouse.y) > 0.01) {
            this.looked = true;
        }
    }
}

