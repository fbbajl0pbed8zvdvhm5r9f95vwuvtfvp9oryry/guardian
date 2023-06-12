package net.minecraft.world;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class RandomSequences extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final long seed;
    private final Map<ResourceLocation, RandomSequence> sequences = new Object2ObjectOpenHashMap<>();

    public RandomSequences(long seed) {
        this.seed = seed;
    }

    public RandomSource get(ResourceLocation location) {
        final RandomSource randomSource = this.sequences
            .computeIfAbsent(location, resourceLocation -> new RandomSequence(this.seed, resourceLocation))
            .random();
        return new RandomSource() {
            @Override
            public RandomSource fork() {
                RandomSequences.this.setDirty();
                return randomSource.fork();
            }

            @Override
            public PositionalRandomFactory forkPositional() {
                RandomSequences.this.setDirty();
                return randomSource.forkPositional();
            }

            @Override
            public void setSeed(long seed) {
                RandomSequences.this.setDirty();
                randomSource.setSeed(seed);
            }

            @Override
            public int nextInt() {
                RandomSequences.this.setDirty();
                return randomSource.nextInt();
            }

            @Override
            public int nextInt(int bound) {
                RandomSequences.this.setDirty();
                return randomSource.nextInt(bound);
            }

            @Override
            public long nextLong() {
                RandomSequences.this.setDirty();
                return randomSource.nextLong();
            }

            @Override
            public boolean nextBoolean() {
                RandomSequences.this.setDirty();
                return randomSource.nextBoolean();
            }

            @Override
            public float nextFloat() {
                RandomSequences.this.setDirty();
                return randomSource.nextFloat();
            }

            @Override
            public double nextDouble() {
                RandomSequences.this.setDirty();
                return randomSource.nextDouble();
            }

            @Override
            public double nextGaussian() {
                RandomSequences.this.setDirty();
                return randomSource.nextGaussian();
            }
        };
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compoundTag the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compoundTag) {
        this.sequences
            .forEach(
                (resourceLocation, randomSequence) -> compoundTag.put(
                    resourceLocation.toString(), RandomSequence.CODEC.encodeStart(NbtOps.INSTANCE, randomSequence).result().orElseThrow()
                )
            );
        return compoundTag;
    }

    public static RandomSequences load(long seed, CompoundTag tag) {
        RandomSequences randomSequences = new RandomSequences(seed);

        for (String string : tag.getAllKeys()) {
            try {
                RandomSequence randomSequence = RandomSequence.CODEC.decode(NbtOps.INSTANCE, tag.get(string)).result().get().getFirst();
                randomSequences.sequences.put(new ResourceLocation(string), randomSequence);
            } catch (Exception exception) {
                LOGGER.error("Failed to load random sequence {}", string, exception);
            }
        }

        return randomSequences;
    }
}

