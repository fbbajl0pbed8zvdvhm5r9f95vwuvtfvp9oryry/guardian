package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import org.slf4j.Logger;

public class SavedDataUUIDFix extends AbstractUUIDFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public SavedDataUUIDFix(Schema schema) {
        super(schema, References.SAVED_DATA_RAIDS);
    }

    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("SavedDataUUIDFix", this.getInputSchema().getType(this.typeReference), (typed) -> {
            return typed.update(DSL.remainderFinder(), (dynamic) -> {
                return dynamic.update("data", (dynamicx) -> {
                    return dynamicx.update("Raids", (dynamic) -> {
                        return dynamic.createList(dynamic.asStream().map((dynamicx) -> {
                            return dynamicx.update("HeroesOfTheVillage", (dynamic) -> {
                                return dynamic.createList(dynamic.asStream().map((dynamicx) -> {
                                    return (Dynamic)createUUIDFromLongs(dynamicx, "UUIDMost", "UUIDLeast").orElseGet(() -> {
                                        LOGGER.warn("HeroesOfTheVillage contained invalid UUIDs.");
                                        return dynamicx;
                                    });
                                }));
                            });
                        }));
                    });
                });
            });
        });
    }
}

