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
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class FindTreeTutorialStep implements TutorialStep {
    private static final Set<Block> TREE_BLOCKS = Sets.newHashSet(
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
        Blocks.DARK_OAK_WOOD,
        Blocks.OAK_LEAVES,
        Blocks.SPRUCE_LEAVES,
        Blocks.BIRCH_LEAVES,
        Blocks.JUNGLE_LEAVES,
        Blocks.ACACIA_LEAVES,
        Blocks.DARK_OAK_LEAVES
    );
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
            if (localClientPlayerEntity.getStats().get(Stats.MINED.get(block)) > 0) {
                return true;
            }
        }

        return false;
    }
}

