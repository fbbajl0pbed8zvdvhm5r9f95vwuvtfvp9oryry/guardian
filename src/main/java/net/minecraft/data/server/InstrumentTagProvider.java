package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.item.Instrument;
import net.minecraft.item.Instruments;
import net.minecraft.tag.InstrumentTags;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;

public class InstrumentTagProvider extends AbstractTagProvider<Instrument> {
    public InstrumentTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.INSTRUMENT);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(InstrumentTags.REGULAR_GOAT_HORNS)
            .add(new RegistryKey[]{Instruments.PONDER_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.SING_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.SEEK_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.FEEL_GOAT_HORN});
        this.getOrCreateTagBuilder(InstrumentTags.SCREAMING_GOAT_HORNS)
            .add(new RegistryKey[]{Instruments.ADMIRE_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.CALL_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.YEARN_GOAT_HORN})
            .add(new RegistryKey[]{Instruments.DREAM_GOAT_HORN});
        this.getOrCreateTagBuilder(InstrumentTags.GOAT_HORNS).addTag(InstrumentTags.REGULAR_GOAT_HORNS).addTag(InstrumentTags.SCREAMING_GOAT_HORNS);
    }
}

