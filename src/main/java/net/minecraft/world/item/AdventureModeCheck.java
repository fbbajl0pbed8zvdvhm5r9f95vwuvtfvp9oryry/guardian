package net.minecraft.world.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

public class AdventureModeCheck {
    private final String tagName;
    @Nullable
    private BlockInWorld lastCheckedBlock;
    private boolean lastResult;
    private boolean checksBlockEntity;

    public AdventureModeCheck(String tagName) {
        this.tagName = tagName;
    }

    private static boolean areSameBlocks(BlockInWorld block, @Nullable BlockInWorld other, boolean override) {
        if (other == null || block.getState() != other.getState()) {
            return false;
        } else if (!override) {
            return true;
        } else if (block.getEntity() == null && other.getEntity() == null) {
            return true;
        } else {
            return block.getEntity() != null && other.getEntity() != null
                ? Objects.equals(block.getEntity().saveWithId(), other.getEntity().saveWithId())
                : false;
        }
    }

    public boolean test(ItemStack itemStack, Registry<Block> registry, BlockInWorld blockInWorld) {
        if (areSameBlocks(blockInWorld, this.lastCheckedBlock, this.checksBlockEntity)) {
            return this.lastResult;
        }

        this.lastCheckedBlock = blockInWorld;
        this.checksBlockEntity = false;
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains(this.tagName, 9)) {
            ListTag listTag = compoundTag.getList(this.tagName, 8);

            for (int i = 0; i < listTag.size(); i++) {
                String string = listTag.getString(i);

                try {
                    BlockPredicateArgument.Result result = BlockPredicateArgument.parse(HolderLookup.forRegistry(registry), new StringReader(string));
                    this.checksBlockEntity = this.checksBlockEntity | result.requiresNbt();
                    if (result.test(blockInWorld)) {
                        this.lastResult = true;
                        return true;
                    }
                } catch (CommandSyntaxException var9) {
                }
            }
        }

        this.lastResult = false;
        return false;
    }
}

