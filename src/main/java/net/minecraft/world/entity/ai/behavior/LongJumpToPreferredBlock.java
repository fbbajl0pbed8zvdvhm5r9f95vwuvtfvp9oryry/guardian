package net.minecraft.world.entity.ai.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class LongJumpToPreferredBlock<E extends Mob> extends LongJumpToRandomPos<E> {
    private final TagKey<Block> preferredBlockTag;
    private final float preferredBlocksChance;
    private final List<LongJumpToRandomPos.PossibleJump> notPrefferedJumpCandidates = new ArrayList<>();
    private boolean currentlyWantingPreferredOnes;

    public LongJumpToPreferredBlock(
        UniformInt timeBetweenLongJumps,
        int maxLongJumpHeight,
        int maxLongJumpWidth,
        float maxLongJumpVelocity,
        Function<E, SoundEvent> getJumpSound,
        TagKey<Block> preferredBlockTag,
        float preferredBlocksChance,
        Predicate<BlockState> acceptableLandingSpot
    ) {
        super(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxLongJumpVelocity, getJumpSound, acceptableLandingSpot);
        this.preferredBlockTag = preferredBlockTag;
        this.preferredBlocksChance = preferredBlocksChance;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        super.start(level, entity, gameTime);
        this.notPrefferedJumpCandidates.clear();
        this.currentlyWantingPreferredOnes = entity.getRandom().nextFloat() < this.preferredBlocksChance;
    }

    @Override
    protected Optional<LongJumpToRandomPos.PossibleJump> getJumpCandidate(ServerLevel level) {
        if (!this.currentlyWantingPreferredOnes) {
            return super.getJumpCandidate(level);
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        while (!this.jumpCandidates.isEmpty()) {
            Optional<LongJumpToRandomPos.PossibleJump> optional = super.getJumpCandidate(level);
            if (optional.isPresent()) {
                LongJumpToRandomPos.PossibleJump possibleJump = optional.get();
                if (level.getBlockState(mutableBlockPos.setWithOffset(possibleJump.getJumpTarget(), Direction.DOWN)).is(this.preferredBlockTag)) {
                    return optional;
                }

                this.notPrefferedJumpCandidates.add(possibleJump);
            }
        }

        return !this.notPrefferedJumpCandidates.isEmpty() ? Optional.of(this.notPrefferedJumpCandidates.remove(0)) : Optional.empty();
    }

    @Override
    protected boolean isAcceptableLandingPosition(ServerLevel level, E entity, BlockPos pos) {
        return super.isAcceptableLandingPosition(level, entity, pos) && this.willNotLandInFluid(level, pos);
    }

    private boolean willNotLandInFluid(ServerLevel level, BlockPos pos) {
        return level.getFluidState(pos).isEmpty() && level.getFluidState(pos.below()).isEmpty();
    }
}

