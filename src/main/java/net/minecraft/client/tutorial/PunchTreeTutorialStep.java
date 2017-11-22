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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class PunchTreeTutorialStep implements TutorialStep {
    private static final Set<Block> TREE_TRUNK_BLOCKS = Sets.newHashSet(
        Blocks.OAK_LOG,
        Blocks.SPRUCE_LOG,
        Blocks.BIRCH_LOG,
        Blocks.JUNGLE_LOG,
        Blocks.ACACIA_LOG,
        Blocks.DARK_OAK_LOG,
        Blocks.OAK_WOOD,
        Blocks.SPRUCE_WOOD,
        Blocks.BIRCH_WOOD,
        Blocks.JUNGLE_WOOD,
        Blocks.ACACIA_WOOD,
        Blocks.DARK_OAK_WOOD
    );
    private static final Text TITLE = new TranslatableText("tutorial.punch_tree.title");
    private static final Text DESCRIPTION = new TranslatableText("tutorial.punch_tree.description", Tutorial.nameKey("attack"));
    private final Tutorial tutorial;
    private TutorialToast toast;
    private int ticks;
    private int resets;

    public PunchTreeTutorialStep(Tutorial tutorial) {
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
                    for (Block block : TREE_TRUNK_BLOCKS) {
                        if (localClientPlayerEntity.inventory.contains(new ItemStack(block))) {
                            this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                            return;
                        }
                    }

                    if (FindTreeTutorialStep.wasPreviouslyCompleted(localClientPlayerEntity)) {
                        this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                        return;
                    }
                }
            }

            if ((this.ticks >= 600 || this.resets > 3) && this.toast == null) {
                this.toast = new TutorialToast(TutorialToast.Icon.TREE, TITLE, DESCRIPTION, true);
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
    public void onMineBlock(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState, float f) {
        boolean bl = TREE_TRUNK_BLOCKS.contains(blockState.getBlock());
        if (bl && f > 0.0F) {
            if (this.toast != null) {
                this.toast.setProgress(f);
            }

            if (f >= 1.0F) {
                this.tutorial.setStep(TutorialSteps.OPEN_INVENTORY);
            }
        } else if (this.toast != null) {
            this.toast.setProgress(0.0F);
        } else if (bl) {
            this.resets++;
        }
    }

    @Override
    public void onPickUpItem(ItemStack itemStack) {
        for (Block block : TREE_TRUNK_BLOCKS) {
            if (itemStack.getItem() == Item.byBlock(block)) {
                this.tutorial.setStep(TutorialSteps.CRAFT_PLANKS);
                return;
            }
        }
    }
}

