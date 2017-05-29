package net.minecraft.client.tutorial;

import com.google.common.collect.Sets;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.toast.TutorialToast;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class FindTreeTutorialStep implements TutorialStep {
    private static final Set<Block> TREE_BLOCKS = Sets.newHashSet(Blocks.LOG, Blocks.LOG2, Blocks.LEAVES, Blocks.LEAVES2);
    private static final Text TITLE = new TranslatableText("tutorial.find_tree.title");
    private static final Text DESCRIPTION = new TranslatableText("tutorial.find_tree.description");
    private final Tutorial tutorial;
    private TutorialToast toast;
    private int ticks;

    public FindTreeTutorialStep(Tutorial tutorial) {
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
                    for (Block block : TREE_BLOCKS) {
                        if (localClientPlayerEntity.inventory.contains(new ItemStack(block))) {
                            this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                            return;
                        }
                    }

                    if (wasPreviouslyCompleted(localClientPlayerEntity)) {
                        this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                        return;
                    }
                }
            }

            if (this.ticks >= 6000 && this.toast == null) {
                this.toast = new TutorialToast(TutorialToast.Icon.TREE, TITLE, DESCRIPTION, false);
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
    public void onLookAt(ClientWorld clientWorld, HitResult hitResult) {
        if (hitResult.type == HitResult.Type.BLOCK && hitResult.getPos() != null) {
            BlockState blockState = clientWorld.getBlockState(hitResult.getPos());
            if (TREE_BLOCKS.contains(blockState.getBlock())) {
                this.tutorial.setStep(TutorialSteps.PUNCH_TREE);
            }
        }
    }

    @Override
    public void onPickUpItem(ItemStack itemStack) {
        for (Block block : TREE_BLOCKS) {
            if (itemStack.getItem() == Item.byBlock(block)) {
                this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                return;
            }
        }
    }

    public static boolean wasPreviouslyCompleted(LocalClientPlayerEntity localClientPlayerEntity) {
        for (Block block : TREE_BLOCKS) {
            Stat stat = Stats.blockMined(block);
            if (stat != null && localClientPlayerEntity.getStats().get(stat) > 0) {
                return true;
            }
        }

        return false;
    }
}

