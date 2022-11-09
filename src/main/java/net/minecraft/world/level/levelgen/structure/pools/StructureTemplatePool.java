package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableObject;

public class StructureTemplatePool {
    private static final int SIZE_UNSET = Integer.MIN_VALUE;
    private static final MutableObject<Codec<Holder<StructureTemplatePool>>> CODEC_REFERENCE = new MutableObject();
    public static final Codec<StructureTemplatePool> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        MutableObject var10001 = CODEC_REFERENCE;
        Objects.requireNonNull(var10001);
        return instance.group(ExtraCodecs.lazyInitializedCodec(var10001::getValue).fieldOf("fallback").forGetter(StructureTemplatePool::getFallback), Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.intRange(1, 150).fieldOf("weight")).codec().listOf().fieldOf("elements").forGetter((structureTemplatePool) -> {
            return structureTemplatePool.rawTemplates;
        })).apply(instance, (BiFunction)(StructureTemplatePool::new));
    });
    public static final Codec<Holder<StructureTemplatePool>> CODEC;
    private final List<Pair<StructurePoolElement, Integer>> rawTemplates;
    private final ObjectArrayList<StructurePoolElement> templates;
    private final Holder<StructureTemplatePool> fallback;
    private int maxSize = Integer.MIN_VALUE;

    public StructureTemplatePool(Holder<StructureTemplatePool> holder, List<Pair<StructurePoolElement, Integer>> list) {
        this.rawTemplates = list;
        this.templates = new ObjectArrayList();
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Pair<StructurePoolElement, Integer> pair = (Pair)var3.next();
            StructurePoolElement structurePoolElement = (StructurePoolElement)pair.getFirst();

            for(int i = 0; i < (Integer)pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }

        this.fallback = holder;
    }

    public StructureTemplatePool(Holder<StructureTemplatePool> holder, List<Pair<Function<Projection, ? extends StructurePoolElement>, Integer>> list, Projection projection) {
        this.rawTemplates = Lists.newArrayList();
        this.templates = new ObjectArrayList();
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            Pair<Function<Projection, ? extends StructurePoolElement>, Integer> pair = (Pair)var4.next();
            StructurePoolElement structurePoolElement = (StructurePoolElement)((Function)pair.getFirst()).apply(projection);
            this.rawTemplates.add(Pair.of(structurePoolElement, (Integer)pair.getSecond()));

            for(int i = 0; i < (Integer)pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }

        this.fallback = holder;
    }

    public int getMaxSize(StructureTemplateManager structureTemplateManager) {
        if (this.maxSize == Integer.MIN_VALUE) {
            this.maxSize = this.templates.stream().filter((structurePoolElement) -> {
                return structurePoolElement != EmptyPoolElement.INSTANCE;
            }).mapToInt((structurePoolElement) -> {
                return structurePoolElement.getBoundingBox(structureTemplateManager, BlockPos.ZERO, Rotation.NONE).getYSpan();
            }).max().orElse(0);
        }

        return this.maxSize;
    }

    public Holder<StructureTemplatePool> getFallback() {
        return this.fallback;
    }

    public StructurePoolElement getRandomTemplate(RandomSource randomSource) {
        return (StructurePoolElement)this.templates.get(randomSource.nextInt(this.templates.size()));
    }

    public List<StructurePoolElement> getShuffledTemplates(RandomSource randomSource) {
        return Util.shuffledCopy(this.templates, randomSource);
    }

    public int size() {
        return this.templates.size();
    }

    static {
        RegistryFileCodec var10000 = RegistryFileCodec.create(Registries.TEMPLATE_POOL, DIRECT_CODEC);
        MutableObject var10001 = CODEC_REFERENCE;
        Objects.requireNonNull(var10001);
        CODEC = (Codec)Util.make(var10000, var10001::setValue);
    }

    public static enum Projection implements StringRepresentable {
        TERRAIN_MATCHING("terrain_matching", ImmutableList.of(new GravityProcessor(Heightmap.Types.WORLD_SURFACE_WG, -1))),
        RIGID("rigid", ImmutableList.of());

        public static final StringRepresentable.EnumCodec<Projection> CODEC = StringRepresentable.fromEnum(Projection::values);
        private final String name;
        private final ImmutableList<StructureProcessor> processors;

        private Projection(String string, ImmutableList immutableList) {
            this.name = string;
            this.processors = immutableList;
        }

        public String getName() {
            return this.name;
        }

        public static Projection byName(String string) {
            return (Projection)CODEC.byName(string);
        }

        public ImmutableList<StructureProcessor> getProcessors() {
            return this.processors;
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

