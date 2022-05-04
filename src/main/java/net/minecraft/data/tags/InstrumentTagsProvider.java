package net.minecraft.data.tags;

import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Instruments;

public class InstrumentTagsProvider extends TagsProvider<Instrument> {
    public InstrumentTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.INSTRUMENT);
    }

    @Override
    protected void addTags() {
        this.tag(InstrumentTags.REGULAR_GOAT_HORNS)
            .add(new ResourceKey[]{Instruments.PONDER_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.SING_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.SEEK_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.FEEL_GOAT_HORN});
        this.tag(InstrumentTags.SCREAMING_GOAT_HORNS)
            .add(new ResourceKey[]{Instruments.ADMIRE_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.CALL_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.YEARN_GOAT_HORN})
            .add(new ResourceKey[]{Instruments.DREAM_GOAT_HORN});
        this.tag(InstrumentTags.GOAT_HORNS).addTag(InstrumentTags.REGULAR_GOAT_HORNS).addTag(InstrumentTags.SCREAMING_GOAT_HORNS);
    }
}

