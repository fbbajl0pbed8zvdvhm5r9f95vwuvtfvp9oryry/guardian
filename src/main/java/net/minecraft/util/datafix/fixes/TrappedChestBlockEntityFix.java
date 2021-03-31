package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrappedChestBlockEntityFix extends DataFix {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int SIZE = 4096;
    private static final short SIZE_BITS = 12;

    public TrappedChestBlockEntityFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    public TypeRewriteRule makeRule() {
        Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        Type<?> type2 = type.findFieldType("Level");
        Type<?> type3 = type2.findFieldType("TileEntities");
        if (!(type3 instanceof List.ListType)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        } else {
            List.ListType<?> listType = (List.ListType)type3;
            OpticFinder<? extends java.util.List<?>> opticFinder = DSL.fieldFinder("TileEntities", listType);
            Type<?> type4 = this.getInputSchema().getType(References.CHUNK);
            OpticFinder<?> opticFinder2 = type4.findField("Level");
            OpticFinder<?> opticFinder3 = opticFinder2.type().findField("Sections");
            Type<?> type5 = opticFinder3.type();
            if (!(type5 instanceof List.ListType)) {
                throw new IllegalStateException("Expecting sections to be a list.");
            } else {
                Type<?> type6 = ((List.ListType)type5).getElement();
                OpticFinder<?> opticFinder4 = DSL.typeFinder(type6);
                return TypeRewriteRule.seq((new AddNewChoices(this.getOutputSchema(), "AddTrappedChestFix", References.BLOCK_ENTITY)).makeRule(), this.fixTypeEverywhereTyped("Trapped Chest fix", type4, (typed) -> {
                    return typed.updateTyped(opticFinder2, (typedx) -> {
                        Optional<? extends Typed<?>> optional = typedx.getOptionalTyped(opticFinder3);
                        if (!optional.isPresent()) {
                            return typedx;
                        } else {
                            java.util.List<? extends Typed<?>> list = ((Typed)optional.get()).getAllTyped(opticFinder4);
                            IntSet intSet = new IntOpenHashSet();
                            Iterator var8 = list.iterator();

                            while(true) {
                                TrappedChestSection trappedChestSection;
                                do {
                                    if (!var8.hasNext()) {
                                        Dynamic<?> dynamic = (Dynamic)typedx.get(DSL.remainderFinder());
                                        int k = dynamic.get("xPos").asInt(0);
                                        int l = dynamic.get("zPos").asInt(0);
                                        TaggedChoice.TaggedChoiceType<String> taggedChoiceType = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
                                        return typedx.updateTyped(opticFinder, (typed) -> {
                                            return typed.updateTyped(taggedChoiceType.finder(), (typedx) -> {
                                                Dynamic<?> dynamic = (Dynamic)typedx.getOrCreate(DSL.remainderFinder());
                                                int kx = dynamic.get("x").asInt(0) - (k << 4);
                                                int lx = dynamic.get("y").asInt(0);
                                                int m = dynamic.get("z").asInt(0) - (l << 4);
                                                return intSet.contains(LeavesFix.getIndex(kx, lx, m)) ? typedx.update(taggedChoiceType.finder(), (pair) -> {
                                                    return pair.mapFirst((string) -> {
                                                        if (!Objects.equals(string, "minecraft:chest")) {
                                                            LOGGER.warn("Block Entity was expected to be a chest");
                                                        }

                                                        return "minecraft:trapped_chest";
                                                    });
                                                }) : typedx;
                                            });
                                        });
                                    }

                                    Typed<?> typed2 = (Typed)var8.next();
                                    trappedChestSection = new TrappedChestSection(typed2, this.getInputSchema());
                                } while(trappedChestSection.isSkippable());

                                for(int i = 0; i < 4096; ++i) {
                                    int j = trappedChestSection.getBlock(i);
                                    if (trappedChestSection.isTrappedChest(j)) {
                                        intSet.add(trappedChestSection.getIndex() << 12 | i);
                                    }
                                }
                            }
                        }
                    });
                }));
            }
        }
    }

    public static final class TrappedChestSection extends LeavesFix.Section {
        @Nullable
        private IntSet chestIds;

        public TrappedChestSection(Typed<?> typed, Schema schema) {
            super(typed, schema);
        }

        protected boolean skippable() {
            this.chestIds = new IntOpenHashSet();

            for(int i = 0; i < this.palette.size(); ++i) {
                Dynamic<?> dynamic = (Dynamic)this.palette.get(i);
                String string = dynamic.get("Name").asString("");
                if (Objects.equals(string, "minecraft:trapped_chest")) {
                    this.chestIds.add(i);
                }
            }

            return this.chestIds.isEmpty();
        }

        public boolean isTrappedChest(int i) {
            return this.chestIds.contains(i);
        }
    }
}

