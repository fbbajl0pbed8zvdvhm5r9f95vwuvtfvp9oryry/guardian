package net.minecraft.client.tutorial;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Mouse;
import net.minecraft.client.entity.living.player.Input;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.text.KeyBindingText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class Tutorial {
    private final Minecraft minecraft;
    @Nullable
    private TutorialStep currentStep;

    public Tutorial(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void onPlayerInput(Input input) {
        if (this.currentStep != null) {
            this.currentStep.onPlayerInput(input);
        }
    }

    public void onMouseInput(Mouse mouse) {
        if (this.currentStep != null) {
            this.currentStep.onMouseInput(mouse);
        }
    }

    public void onLookAt(ClientWorld clientWorld, @Nullable HitResult hitResult) {
        if (this.currentStep != null && hitResult != null && clientWorld != null) {
            this.currentStep.onLookAt(clientWorld, hitResult);
        }
    }

    public void onMineBlock(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState, float f) {
        if (this.currentStep != null) {
            this.currentStep.onMineBlock(clientWorld, blockPos, blockState, f);
        }
    }

    public void onOpenInventory() {
        if (this.currentStep != null) {
            this.currentStep.onOpenInventory();
        }
    }

    public void onPickUpItem(ItemStack itemStack) {
        if (this.currentStep != null) {
            this.currentStep.onPickUpItem(itemStack);
        }
    }

    public void stop() {
        if (this.currentStep != null) {
            this.currentStep.clear();
            this.currentStep = null;
        }
    }

    public void start() {
        if (this.currentStep != null) {
            this.stop();
        }

        this.currentStep = this.minecraft.options.tutorialStep.create(this);
    }

    public void tick() {
        if (this.currentStep != null) {
            if (this.m_94509498()) {
                this.currentStep.tick();
            } else {
                this.stop();
            }
        } else if (this.m_94509498()) {
            this.start();
        }
    }

    private boolean m_94509498() {
        ClientPlayerInteractionManager clientPlayerInteractionManager = this.minecraft.interactionManager;
        return clientPlayerInteractionManager != null && clientPlayerInteractionManager.getGameMode() == GameMode.SURVIVAL;
    }

    public void setStep(TutorialSteps tutorialSteps) {
        this.minecraft.options.tutorialStep = tutorialSteps;
        this.minecraft.options.save();
        if (this.currentStep != null) {
            this.currentStep.clear();
            this.currentStep = tutorialSteps.create(this);
        }
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    public static Text nameKey(String string) {
        KeyBindingText keyBindingText = new KeyBindingText("key." + string);
        keyBindingText.getStyle().setBold(true);
        return keyBindingText;
    }
}

