package net.minecraft.client.tutorial;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.toast.TutorialToast;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class CraftPlanksTutorialStep implements TutorialStep {
    private static final Text TITLE = new TranslatableText("tutorial.craft_planks.title");
    private static final Text DESCRIPTION = new TranslatableText("tutorial.craft_planks.description");
    private final Tutorial tutorial;
    private TutorialToast toast;
    private int ticks;

    public CraftPlanksTutorialStep(Tutorial tutorial) {
        this.tutorial = tutorial;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.tutorial.getGameMode() != GameMode.SURVIVAL) {
            this.tutorial.setStep(TutorialSteps.NONE);
        } else {
            if (this.ticks == 1) {
                LocalClientPlayerEntity localClientPlayerEntity = this.tutorial.getMinecraft().player;
                if (localClientPlayerEntity != null) {
                    if (localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.OAK_PLANKS))
                        || localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.SPRUCE_PLANKS))
                        || localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.BIRCH_PLANKS))
                        || localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.JUNGLE_PLANKS))
                        || localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.ACACIA_PLANKS))
                        || localClientPlayerEntity.inventory.contains(new ItemStack(Blocks.DARK_OAK_PLANKS))) {
                        this.tutorial.setStep(TutorialSteps.NONE);
                        return;
                    }

                    if (wasPreviouslyCompleted(localClientPlayerEntity, Blocks.OAK_PLANKS)
                        || wasPreviouslyCompleted(localClientPlayerEntity, Blocks.SPRUCE_PLANKS)
                        || wasPreviouslyCompleted(localClientPlayerEntity, Blocks.BIRCH_PLANKS)
                        || wasPreviouslyCompleted(localClientPlayerEntity, Blocks.JUNGLE_PLANKS)
                        || wasPreviouslyCompleted(localClientPlayerEntity, Blocks.ACACIA_PLANKS)
                        || wasPreviouslyCompleted(localClientPlayerEntity, Blocks.DARK_OAK_PLANKS)) {
                        this.tutorial.setStep(TutorialSteps.NONE);
                        return;
                    }
                }
            }

            if (this.ticks >= 1200 && this.toast == null) {
                this.toast = new TutorialToast(TutorialToast.Icon.WOODEN_PLANKS, TITLE, DESCRIPTION, false);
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
    public void onPickUpItem(ItemStack itemStack) {
        if (itemStack.getItem() == Item.byBlock(Blocks.OAK_PLANKS)
            || itemStack.getItem() == Item.byBlock(Blocks.SPRUCE_PLANKS)
            || itemStack.getItem() == Item.byBlock(Blocks.BIRCH_PLANKS)
            || itemStack.getItem() == Item.byBlock(Blocks.JUNGLE_PLANKS)
            || itemStack.getItem() == Item.byBlock(Blocks.ACACIA_PLANKS)
            || itemStack.getItem() == Item.byBlock(Blocks.DARK_OAK_PLANKS)) {
            this.tutorial.setStep(TutorialSteps.NONE);
        }
    }

    public static boolean wasPreviouslyCompleted(LocalClientPlayerEntity localClientPlayerEntity, Block block) {
        return localClientPlayerEntity.getStats().get(Stats.CRAFTED.get(Item.byBlock(block))) > 0;
    }
}

