package net.minecraft.datafixer.fix;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JavaOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import net.minecraft.nbt.NbtOps;

public class BlockStateFlattening {
    private static final Dynamic<?>[] OLD_STATE_TO_DYNAMIC = new Dynamic[4096];
    private static final Dynamic<?>[] OLD_BLOCK_TO_DYNAMIC = new Dynamic[256];
    private static final Object2IntMap<Dynamic<?>> OLD_STATE_TO_ID = DataFixUtils.make(
        new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> object2IntOpenHashMap.defaultReturnValue(-1)
    );
    private static final Object2IntMap<String> OLD_BLOCK_TO_ID = DataFixUtils.make(
        new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> object2IntOpenHashMap.defaultReturnValue(-1)
    );
    static final String FILTER_ME = "%%FILTER_ME%%";
    private static final String field_57400 = "Name";
    private static final String field_57453 = "Properties";
    private static final Map<String, String> field_57490 = Map.of("age", "0");
    private static final Map<String, String> field_57491 = Map.of("age", "0", "facing", "east");
    private static final Map<String, String> field_57492 = Map.of("age", "0", "facing", "north");
    private static final Map<String, String> field_57493 = Map.of("age", "0", "facing", "south");
    private static final Map<String, String> field_57494 = Map.of("age", "0", "facing", "west");
    private static final Map<String, String> field_57495 = Map.of("age", "1");
    private static final Map<String, String> field_57496 = Map.of("age", "10");
    private static final Map<String, String> field_57497 = Map.of("age", "11");
    private static final Map<String, String> field_57498 = Map.of("age", "12");
    private static final Map<String, String> field_57499 = Map.of("age", "13");
    private static final Map<String, String> field_57500 = Map.of("age", "14");
    private static final Map<String, String> field_57501 = Map.of("age", "15");
    private static final Map<String, String> field_57502 = Map.of("age", "1", "facing", "east");
    private static final Map<String, String> field_57503 = Map.of("age", "1", "facing", "north");
    private static final Map<String, String> field_57504 = Map.of("age", "1", "facing", "south");
    private static final Map<String, String> field_57505 = Map.of("age", "1", "facing", "west");
    private static final Map<String, String> field_57506 = Map.of("age", "2");
    private static final Map<String, String> field_57507 = Map.of("age", "2", "facing", "east");
    private static final Map<String, String> field_57508 = Map.of("age", "2", "facing", "north");
    private static final Map<String, String> field_57114 = Map.of("age", "2", "facing", "south");
    private static final Map<String, String> field_57115 = Map.of("age", "2", "facing", "west");
    private static final Map<String, String> field_57116 = Map.of("age", "3");
    private static final Map<String, String> field_57117 = Map.of("age", "4");
    private static final Map<String, String> field_57118 = Map.of("age", "5");
    private static final Map<String, String> field_57119 = Map.of("age", "6");
    private static final Map<String, String> field_57120 = Map.of("age", "7");
    private static final Map<String, String> field_57121 = Map.of("age", "8");
    private static final Map<String, String> field_57122 = Map.of("age", "9");
    private static final Map<String, String> field_57123 = Map.of("axis", "x");
    private static final Map<String, String> field_57124 = Map.of("axis", "y");
    private static final Map<String, String> field_57125 = Map.of("axis", "z");
    private static final Map<String, String> field_57126 = Map.of("check_decay", "false", "decayable", "false");
    private static final Map<String, String> field_57127 = Map.of("check_decay", "false", "decayable", "true");
    private static final Map<String, String> field_57128 = Map.of("check_decay", "true", "decayable", "false");
    private static final Map<String, String> field_57129 = Map.of("check_decay", "true", "decayable", "true");
    private static final Map<String, String> field_57130 = Map.of("color", "black");
    private static final Map<String, String> field_57131 = Map.of("color", "blue");
    private static final Map<String, String> field_57132 = Map.of("color", "brown");
    private static final Map<String, String> field_57133 = Map.of("color", "cyan");
    private static final Map<String, String> field_57134 = Map.of("color", "gray");
    private static final Map<String, String> field_57135 = Map.of("color", "green");
    private static final Map<String, String> field_57136 = Map.of("color", "light_blue");
    private static final Map<String, String> field_57137 = Map.of("color", "lime");
    private static final Map<String, String> field_57138 = Map.of("color", "magenta");
    private static final Map<String, String> field_57139 = Map.of("color", "orange");
    private static final Map<String, String> field_57166 = Map.of("color", "pink");
    private static final Map<String, String> field_57167 = Map.of("color", "purple");
    private static final Map<String, String> field_57168 = Map.of("color", "red");
    private static final Map<String, String> field_57169 = Map.of("color", "silver");
    private static final Map<String, String> field_57170 = Map.of("color", "white");
    private static final Map<String, String> field_57171 = Map.of("color", "yellow");
    private static final Map<String, String> field_57172 = Map.of(
        "attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57173 = Map.of(
        "attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57174 = Map.of(
        "attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57175 = Map.of(
        "attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57176 = Map.of(
        "attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57177 = Map.of(
        "attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57178 = Map.of(
        "attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "false"
    );
    private static final Map<String, String> field_57179 = Map.of("face", "ceiling", "facing", "north", "powered", "false");
    private static final Map<String, String> field_57180 = Map.of("face", "ceiling", "facing", "north", "powered", "true");
    private static final Map<String, String> field_57181 = Map.of("face", "floor", "facing", "north", "powered", "false");
    private static final Map<String, String> field_57182 = Map.of("face", "floor", "facing", "north", "powered", "true");
    private static final Map<String, String> field_57183 = Map.of("face", "wall", "facing", "east", "powered", "false");
    private static final Map<String, String> field_57184 = Map.of("face", "wall", "facing", "north", "powered", "false");
    private static final Map<String, String> field_57185 = Map.of("face", "wall", "facing", "south", "powered", "false");
    private static final Map<String, String> field_57186 = Map.of("face", "wall", "facing", "west", "powered", "false");
    private static final Map<String, String> field_57187 = Map.of("face", "wall", "facing", "east", "powered", "true");
    private static final Map<String, String> field_57188 = Map.of("face", "wall", "facing", "north", "powered", "true");
    private static final Map<String, String> field_57189 = Map.of("face", "wall", "facing", "south", "powered", "true");
    private static final Map<String, String> field_57190 = Map.of("face", "wall", "facing", "west", "powered", "true");
    private static final Map<String, String> field_57191 = Map.of("facing", "down");
    private static final Map<String, String> field_57140 = Map.of("conditional", "false", "facing", "down");
    private static final Map<String, String> field_57141 = Map.of("conditional", "true", "facing", "down");
    private static final Map<String, String> field_57142 = Map.of("extended", "false", "facing", "down");
    private static final Map<String, String> field_57143 = Map.of("extended", "true", "facing", "down");
    private static final Map<String, String> field_57144 = Map.of("facing", "down", "powered", "false");
    private static final Map<String, String> field_57145 = Map.of("facing", "down", "powered", "true");
    private static final Map<String, String> field_57146 = Map.of("facing", "east");
    private static final Map<String, String> field_57147 = Map.of("conditional", "false", "facing", "east");
    private static final Map<String, String> field_57148 = Map.of("conditional", "true", "facing", "east");
    private static final Map<String, String> field_57149 = Map.of("extended", "false", "facing", "east");
    private static final Map<String, String> field_57150 = Map.of("extended", "true", "facing", "east");
    private static final Map<String, String> field_57151 = Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57152 = Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57153 = Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57154 = Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57155 = Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57156 = Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57157 = Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57158 = Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57159 = Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57160 = Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57161 = Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57162 = Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57163 = Map.of("facing", "east", "half", "lower", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57164 = Map.of("facing", "east", "half", "upper", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57165 = Map.of("facing", "east", "half", "lower", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57218 = Map.of("facing", "east", "half", "upper", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57219 = Map.of("facing", "east", "powered", "false");
    private static final Map<String, String> field_57220 = Map.of("facing", "east", "powered", "true");
    private static final Map<String, String> field_57221 = Map.of("facing", "north");
    private static final Map<String, String> field_57222 = Map.of("conditional", "false", "facing", "north");
    private static final Map<String, String> field_57223 = Map.of("conditional", "true", "facing", "north");
    private static final Map<String, String> field_57224 = Map.of("extended", "false", "facing", "north");
    private static final Map<String, String> field_57225 = Map.of("extended", "true", "facing", "north");
    private static final Map<String, String> field_57226 = Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57227 = Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57228 = Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57229 = Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57230 = Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57231 = Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57232 = Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57233 = Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57234 = Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57235 = Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57236 = Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57237 = Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57238 = Map.of("facing", "north", "half", "lower", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57239 = Map.of("facing", "north", "half", "upper", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57240 = Map.of("facing", "north", "half", "lower", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57241 = Map.of("facing", "north", "half", "upper", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57242 = Map.of("facing", "north", "powered", "false");
    private static final Map<String, String> field_57243 = Map.of("facing", "north", "powered", "true");
    private static final Map<String, String> field_57192 = Map.of("facing", "south");
    private static final Map<String, String> field_57193 = Map.of("conditional", "false", "facing", "south");
    private static final Map<String, String> field_57194 = Map.of("conditional", "true", "facing", "south");
    private static final Map<String, String> field_57195 = Map.of("extended", "false", "facing", "south");
    private static final Map<String, String> field_57196 = Map.of("extended", "true", "facing", "south");
    private static final Map<String, String> field_57197 = Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57198 = Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57199 = Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57200 = Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57201 = Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57202 = Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57203 = Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57204 = Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57205 = Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57206 = Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57207 = Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57208 = Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57209 = Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57210 = Map.of("facing", "south", "half", "upper", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57211 = Map.of("facing", "south", "half", "lower", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57212 = Map.of("facing", "south", "half", "upper", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57213 = Map.of("facing", "south", "powered", "false");
    private static final Map<String, String> field_57214 = Map.of("facing", "south", "powered", "true");
    private static final Map<String, String> field_57215 = Map.of("facing", "up");
    private static final Map<String, String> field_57216 = Map.of("conditional", "false", "facing", "up");
    private static final Map<String, String> field_57217 = Map.of("conditional", "true", "facing", "up");
    private static final Map<String, String> field_57270 = Map.of("extended", "false", "facing", "up");
    private static final Map<String, String> field_57271 = Map.of("extended", "true", "facing", "up");
    private static final Map<String, String> field_57272 = Map.of("facing", "up", "powered", "false");
    private static final Map<String, String> field_57273 = Map.of("facing", "up", "powered", "true");
    private static final Map<String, String> field_57274 = Map.of("facing", "west");
    private static final Map<String, String> field_57275 = Map.of("conditional", "false", "facing", "west");
    private static final Map<String, String> field_57276 = Map.of("conditional", "true", "facing", "west");
    private static final Map<String, String> field_57277 = Map.of("extended", "false", "facing", "west");
    private static final Map<String, String> field_57278 = Map.of("extended", "true", "facing", "west");
    private static final Map<String, String> field_57279 = Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57280 = Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "false");
    private static final Map<String, String> field_57281 = Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57282 = Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "false");
    private static final Map<String, String> field_57283 = Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57284 = Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "false", "powered", "true");
    private static final Map<String, String> field_57285 = Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57286 = Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "false", "powered", "true");
    private static final Map<String, String> field_57287 = Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57288 = Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "false");
    private static final Map<String, String> field_57289 = Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57290 = Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "false");
    private static final Map<String, String> field_57291 = Map.of("facing", "west", "half", "lower", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57292 = Map.of("facing", "west", "half", "upper", "hinge", "left", "open", "true", "powered", "true");
    private static final Map<String, String> field_57293 = Map.of("facing", "west", "half", "lower", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57294 = Map.of("facing", "west", "half", "upper", "hinge", "right", "open", "true", "powered", "true");
    private static final Map<String, String> field_57295 = Map.of("facing", "west", "powered", "false");
    private static final Map<String, String> field_57244 = Map.of("facing", "west", "powered", "true");
    private static final Map<String, String> field_57245 = Map.of("facing", "east", "half", "bottom", "open", "false");
    private static final Map<String, String> field_57246 = Map.of("facing", "north", "half", "bottom", "open", "false");
    private static final Map<String, String> field_57247 = Map.of("facing", "south", "half", "bottom", "open", "false");
    private static final Map<String, String> field_57248 = Map.of("facing", "west", "half", "bottom", "open", "false");
    private static final Map<String, String> field_57249 = Map.of("facing", "east", "half", "bottom", "open", "true");
    private static final Map<String, String> field_57250 = Map.of("facing", "north", "half", "bottom", "open", "true");
    private static final Map<String, String> field_57251 = Map.of("facing", "south", "half", "bottom", "open", "true");
    private static final Map<String, String> field_57252 = Map.of("facing", "west", "half", "bottom", "open", "true");
    private static final Map<String, String> field_57253 = Map.of("facing", "east", "half", "bottom", "shape", "inner_left");
    private static final Map<String, String> field_57254 = Map.of("facing", "north", "half", "bottom", "shape", "inner_left");
    private static final Map<String, String> field_57255 = Map.of("facing", "south", "half", "bottom", "shape", "inner_left");
    private static final Map<String, String> field_57256 = Map.of("facing", "west", "half", "bottom", "shape", "inner_left");
    private static final Map<String, String> field_57257 = Map.of("facing", "east", "half", "bottom", "shape", "inner_right");
    private static final Map<String, String> field_57258 = Map.of("facing", "north", "half", "bottom", "shape", "inner_right");
    private static final Map<String, String> field_57259 = Map.of("facing", "south", "half", "bottom", "shape", "inner_right");
    private static final Map<String, String> field_57260 = Map.of("facing", "west", "half", "bottom", "shape", "inner_right");
    private static final Map<String, String> field_57261 = Map.of("facing", "east", "half", "bottom", "shape", "outer_left");
    private static final Map<String, String> field_57262 = Map.of("facing", "north", "half", "bottom", "shape", "outer_left");
    private static final Map<String, String> field_57263 = Map.of("facing", "south", "half", "bottom", "shape", "outer_left");
    private static final Map<String, String> field_57264 = Map.of("facing", "west", "half", "bottom", "shape", "outer_left");
    private static final Map<String, String> field_57265 = Map.of("facing", "east", "half", "bottom", "shape", "outer_right");
    private static final Map<String, String> field_57266 = Map.of("facing", "north", "half", "bottom", "shape", "outer_right");
    private static final Map<String, String> field_57267 = Map.of("facing", "south", "half", "bottom", "shape", "outer_right");
    private static final Map<String, String> field_57268 = Map.of("facing", "west", "half", "bottom", "shape", "outer_right");
    private static final Map<String, String> field_57269 = Map.of("facing", "east", "half", "bottom", "shape", "straight");
    private static final Map<String, String> field_57322 = Map.of("facing", "north", "half", "bottom", "shape", "straight");
    private static final Map<String, String> field_57323 = Map.of("facing", "south", "half", "bottom", "shape", "straight");
    private static final Map<String, String> field_57324 = Map.of("facing", "west", "half", "bottom", "shape", "straight");
    private static final Map<String, String> field_57325 = Map.of("half", "lower");
    private static final Map<String, String> field_57326 = Map.of("facing", "east", "half", "top", "open", "false");
    private static final Map<String, String> field_57327 = Map.of("facing", "north", "half", "top", "open", "false");
    private static final Map<String, String> field_57328 = Map.of("facing", "south", "half", "top", "open", "false");
    private static final Map<String, String> field_57329 = Map.of("facing", "west", "half", "top", "open", "false");
    private static final Map<String, String> field_57330 = Map.of("facing", "east", "half", "top", "open", "true");
    private static final Map<String, String> field_57331 = Map.of("facing", "north", "half", "top", "open", "true");
    private static final Map<String, String> field_57332 = Map.of("facing", "south", "half", "top", "open", "true");
    private static final Map<String, String> field_57333 = Map.of("facing", "west", "half", "top", "open", "true");
    private static final Map<String, String> field_57334 = Map.of("facing", "east", "half", "top", "shape", "inner_left");
    private static final Map<String, String> field_57335 = Map.of("facing", "north", "half", "top", "shape", "inner_left");
    private static final Map<String, String> field_57336 = Map.of("facing", "south", "half", "top", "shape", "inner_left");
    private static final Map<String, String> field_57337 = Map.of("facing", "west", "half", "top", "shape", "inner_left");
    private static final Map<String, String> field_57338 = Map.of("facing", "east", "half", "top", "shape", "inner_right");
    private static final Map<String, String> field_57339 = Map.of("facing", "north", "half", "top", "shape", "inner_right");
    private static final Map<String, String> field_57340 = Map.of("facing", "south", "half", "top", "shape", "inner_right");
    private static final Map<String, String> field_57341 = Map.of("facing", "west", "half", "top", "shape", "inner_right");
    private static final Map<String, String> field_57342 = Map.of("facing", "east", "half", "top", "shape", "outer_left");
    private static final Map<String, String> field_57343 = Map.of("facing", "north", "half", "top", "shape", "outer_left");
    private static final Map<String, String> field_57344 = Map.of("facing", "south", "half", "top", "shape", "outer_left");
    private static final Map<String, String> field_57345 = Map.of("facing", "west", "half", "top", "shape", "outer_left");
    private static final Map<String, String> field_57346 = Map.of("facing", "east", "half", "top", "shape", "outer_right");
    private static final Map<String, String> field_57347 = Map.of("facing", "north", "half", "top", "shape", "outer_right");
    private static final Map<String, String> field_57296 = Map.of("facing", "south", "half", "top", "shape", "outer_right");
    private static final Map<String, String> field_57297 = Map.of("facing", "west", "half", "top", "shape", "outer_right");
    private static final Map<String, String> field_57298 = Map.of("facing", "east", "half", "top", "shape", "straight");
    private static final Map<String, String> field_57299 = Map.of("facing", "north", "half", "top", "shape", "straight");
    private static final Map<String, String> field_57300 = Map.of("facing", "south", "half", "top", "shape", "straight");
    private static final Map<String, String> field_57301 = Map.of("facing", "west", "half", "top", "shape", "straight");
    private static final Map<String, String> field_57302 = Map.of("half", "upper");
    private static final Map<String, String> field_57303 = Map.of("level", "0");
    private static final Map<String, String> field_57304 = Map.of("level", "1");
    private static final Map<String, String> field_57305 = Map.of("level", "10");
    private static final Map<String, String> field_57306 = Map.of("level", "11");
    private static final Map<String, String> field_57307 = Map.of("level", "12");
    private static final Map<String, String> field_57308 = Map.of("level", "13");
    private static final Map<String, String> field_57309 = Map.of("level", "14");
    private static final Map<String, String> field_57310 = Map.of("level", "15");
    private static final Map<String, String> field_57311 = Map.of("level", "2");
    private static final Map<String, String> field_57312 = Map.of("level", "3");
    private static final Map<String, String> field_57313 = Map.of("level", "4");
    private static final Map<String, String> field_57314 = Map.of("level", "5");
    private static final Map<String, String> field_57315 = Map.of("level", "6");
    private static final Map<String, String> field_57316 = Map.of("level", "7");
    private static final Map<String, String> field_57317 = Map.of("level", "8");
    private static final Map<String, String> field_57318 = Map.of("level", "9");
    private static final Map<String, String> field_57319 = Map.of("lit", "false");
    private static final Map<String, String> field_57320 = Map.of("lit", "true");
    private static final Map<String, String> field_57321 = Map.of(
        "down", "false", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false"
    );
    private static final Map<String, String> field_57374 = Map.of(
        "down", "false", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57375 = Map.of(
        "down", "false", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57376 = Map.of(
        "down", "false", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true"
    );
    private static final Map<String, String> field_57377 = Map.of(
        "down", "false", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true"
    );
    private static final Map<String, String> field_57378 = Map.of(
        "down", "false", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57379 = Map.of(
        "down", "false", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57380 = Map.of(
        "down", "false", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57381 = Map.of(
        "down", "false", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true"
    );
    private static final Map<String, String> field_57382 = Map.of(
        "down", "false", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true"
    );
    private static final Map<String, String> field_57383 = Map.of(
        "down", "false", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false"
    );
    private static final Map<String, String> field_57384 = Map.of(
        "down", "true", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"
    );
    private static final Map<String, String> field_57385 = Map.of("powered", "false");
    private static final Map<String, String> field_57386 = Map.of("facing", "east", "in_wall", "false", "open", "false", "powered", "false");
    private static final Map<String, String> field_57387 = Map.of("facing", "north", "in_wall", "false", "open", "false", "powered", "false");
    private static final Map<String, String> field_57388 = Map.of("facing", "south", "in_wall", "false", "open", "false", "powered", "false");
    private static final Map<String, String> field_57389 = Map.of("facing", "west", "in_wall", "false", "open", "false", "powered", "false");
    private static final Map<String, String> field_57390 = Map.of("facing", "east", "in_wall", "false", "open", "true", "powered", "false");
    private static final Map<String, String> field_57391 = Map.of("facing", "north", "in_wall", "false", "open", "true", "powered", "false");
    private static final Map<String, String> field_57392 = Map.of("facing", "south", "in_wall", "false", "open", "true", "powered", "false");
    private static final Map<String, String> field_57393 = Map.of("facing", "west", "in_wall", "false", "open", "true", "powered", "false");
    private static final Map<String, String> field_57394 = Map.of("facing", "east", "in_wall", "true", "open", "false", "powered", "false");
    private static final Map<String, String> field_57395 = Map.of("facing", "north", "in_wall", "true", "open", "false", "powered", "false");
    private static final Map<String, String> field_57396 = Map.of("facing", "south", "in_wall", "true", "open", "false", "powered", "false");
    private static final Map<String, String> field_57397 = Map.of("facing", "west", "in_wall", "true", "open", "false", "powered", "false");
    private static final Map<String, String> field_57398 = Map.of("facing", "east", "in_wall", "true", "open", "true", "powered", "false");
    private static final Map<String, String> field_57399 = Map.of("facing", "north", "in_wall", "true", "open", "true", "powered", "false");
    private static final Map<String, String> field_57348 = Map.of("facing", "south", "in_wall", "true", "open", "true", "powered", "false");
    private static final Map<String, String> field_57349 = Map.of("facing", "west", "in_wall", "true", "open", "true", "powered", "false");
    private static final Map<String, String> field_57350 = Map.of("facing", "east", "mode", "compare", "powered", "false");
    private static final Map<String, String> field_57351 = Map.of("facing", "north", "mode", "compare", "powered", "false");
    private static final Map<String, String> field_57352 = Map.of("facing", "south", "mode", "compare", "powered", "false");
    private static final Map<String, String> field_57353 = Map.of("facing", "west", "mode", "compare", "powered", "false");
    private static final Map<String, String> field_57354 = Map.of("facing", "east", "mode", "subtract", "powered", "false");
    private static final Map<String, String> field_57355 = Map.of("facing", "north", "mode", "subtract", "powered", "false");
    private static final Map<String, String> field_57356 = Map.of("facing", "south", "mode", "subtract", "powered", "false");
    private static final Map<String, String> field_57357 = Map.of("facing", "west", "mode", "subtract", "powered", "false");
    private static final Map<String, String> field_57358 = Map.of("powered", "true");
    private static final Map<String, String> field_57359 = Map.of("facing", "east", "in_wall", "false", "open", "false", "powered", "true");
    private static final Map<String, String> field_57360 = Map.of("facing", "north", "in_wall", "false", "open", "false", "powered", "true");
    private static final Map<String, String> field_57361 = Map.of("facing", "south", "in_wall", "false", "open", "false", "powered", "true");
    private static final Map<String, String> field_57362 = Map.of("facing", "west", "in_wall", "false", "open", "false", "powered", "true");
    private static final Map<String, String> field_57363 = Map.of("facing", "east", "in_wall", "false", "open", "true", "powered", "true");
    private static final Map<String, String> field_57364 = Map.of("facing", "north", "in_wall", "false", "open", "true", "powered", "true");
    private static final Map<String, String> field_57365 = Map.of("facing", "south", "in_wall", "false", "open", "true", "powered", "true");
    private static final Map<String, String> field_57366 = Map.of("facing", "west", "in_wall", "false", "open", "true", "powered", "true");
    private static final Map<String, String> field_57367 = Map.of("facing", "east", "in_wall", "true", "open", "false", "powered", "true");
    private static final Map<String, String> field_57368 = Map.of("facing", "north", "in_wall", "true", "open", "false", "powered", "true");
    private static final Map<String, String> field_57369 = Map.of("facing", "south", "in_wall", "true", "open", "false", "powered", "true");
    private static final Map<String, String> field_57370 = Map.of("facing", "west", "in_wall", "true", "open", "false", "powered", "true");
    private static final Map<String, String> field_57371 = Map.of("facing", "east", "in_wall", "true", "open", "true", "powered", "true");
    private static final Map<String, String> field_57372 = Map.of("facing", "north", "in_wall", "true", "open", "true", "powered", "true");
    private static final Map<String, String> field_57373 = Map.of("facing", "south", "in_wall", "true", "open", "true", "powered", "true");
    private static final Map<String, String> field_57427 = Map.of("facing", "west", "in_wall", "true", "open", "true", "powered", "true");
    private static final Map<String, String> field_57428 = Map.of("facing", "east", "mode", "compare", "powered", "true");
    private static final Map<String, String> field_57429 = Map.of("facing", "north", "mode", "compare", "powered", "true");
    private static final Map<String, String> field_57430 = Map.of("facing", "south", "mode", "compare", "powered", "true");
    private static final Map<String, String> field_57431 = Map.of("facing", "west", "mode", "compare", "powered", "true");
    private static final Map<String, String> field_57432 = Map.of("facing", "east", "mode", "subtract", "powered", "true");
    private static final Map<String, String> field_57433 = Map.of("facing", "north", "mode", "subtract", "powered", "true");
    private static final Map<String, String> field_57434 = Map.of("facing", "south", "mode", "subtract", "powered", "true");
    private static final Map<String, String> field_57435 = Map.of("facing", "west", "mode", "subtract", "powered", "true");
    private static final Map<String, String> field_57436 = Map.of("power", "0");
    private static final Map<String, String> field_57437 = Map.of("power", "1");
    private static final Map<String, String> field_57438 = Map.of("power", "10");
    private static final Map<String, String> field_57439 = Map.of("power", "11");
    private static final Map<String, String> field_57440 = Map.of("power", "12");
    private static final Map<String, String> field_57441 = Map.of("power", "13");
    private static final Map<String, String> field_57442 = Map.of("power", "14");
    private static final Map<String, String> field_57443 = Map.of("power", "15");
    private static final Map<String, String> field_57444 = Map.of("power", "2");
    private static final Map<String, String> field_57445 = Map.of("power", "3");
    private static final Map<String, String> field_57446 = Map.of("power", "4");
    private static final Map<String, String> field_57447 = Map.of("power", "5");
    private static final Map<String, String> field_57448 = Map.of("power", "6");
    private static final Map<String, String> field_57449 = Map.of("power", "7");
    private static final Map<String, String> field_57450 = Map.of("power", "8");
    private static final Map<String, String> field_57451 = Map.of("power", "9");
    private static final Map<String, String> field_57452 = Map.of("rotation", "0");
    private static final Map<String, String> field_57401 = Map.of("rotation", "1");
    private static final Map<String, String> field_57402 = Map.of("rotation", "10");
    private static final Map<String, String> field_57403 = Map.of("rotation", "11");
    private static final Map<String, String> field_57404 = Map.of("rotation", "12");
    private static final Map<String, String> field_57405 = Map.of("rotation", "13");
    private static final Map<String, String> field_57406 = Map.of("rotation", "14");
    private static final Map<String, String> field_57407 = Map.of("rotation", "15");
    private static final Map<String, String> field_57408 = Map.of("rotation", "2");
    private static final Map<String, String> field_57409 = Map.of("rotation", "3");
    private static final Map<String, String> field_57410 = Map.of("rotation", "4");
    private static final Map<String, String> field_57411 = Map.of("rotation", "5");
    private static final Map<String, String> field_57412 = Map.of("rotation", "6");
    private static final Map<String, String> field_57413 = Map.of("rotation", "7");
    private static final Map<String, String> field_57414 = Map.of("rotation", "8");
    private static final Map<String, String> field_57415 = Map.of("rotation", "9");
    private static final Map<String, String> field_57416 = Map.of("powered", "false", "shape", "ascending_east");
    private static final Map<String, String> field_57417 = Map.of("powered", "true", "shape", "ascending_east");
    private static final Map<String, String> field_57418 = Map.of("powered", "false", "shape", "ascending_north");
    private static final Map<String, String> field_57419 = Map.of("powered", "true", "shape", "ascending_north");
    private static final Map<String, String> field_57420 = Map.of("powered", "false", "shape", "ascending_south");
    private static final Map<String, String> field_57421 = Map.of("powered", "true", "shape", "ascending_south");
    private static final Map<String, String> field_57422 = Map.of("powered", "false", "shape", "ascending_west");
    private static final Map<String, String> field_57423 = Map.of("powered", "true", "shape", "ascending_west");
    private static final Map<String, String> field_57424 = Map.of("powered", "false", "shape", "east_west");
    private static final Map<String, String> field_57425 = Map.of("powered", "true", "shape", "east_west");
    private static final Map<String, String> field_57426 = Map.of("powered", "false", "shape", "north_south");
    private static final Map<String, String> field_57464 = Map.of("powered", "true", "shape", "north_south");
    private static final Map<String, String> field_57465 = Map.of("snowy", "false");
    private static final Map<String, String> field_57466 = Map.of("stage", "0");
    private static final Map<String, String> field_57467 = Map.of("stage", "1");
    private static final Map<String, String> field_57468 = Map.of("facing", "down", "triggered", "false");
    private static final Map<String, String> field_57469 = Map.of("facing", "east", "triggered", "false");
    private static final Map<String, String> field_57470 = Map.of("facing", "north", "triggered", "false");
    private static final Map<String, String> field_57471 = Map.of("facing", "south", "triggered", "false");
    private static final Map<String, String> field_57472 = Map.of("facing", "up", "triggered", "false");
    private static final Map<String, String> field_57473 = Map.of("facing", "west", "triggered", "false");
    private static final Map<String, String> field_57474 = Map.of("facing", "down", "triggered", "true");
    private static final Map<String, String> field_57475 = Map.of("facing", "east", "triggered", "true");
    private static final Map<String, String> field_57476 = Map.of("facing", "north", "triggered", "true");
    private static final Map<String, String> field_57477 = Map.of("facing", "south", "triggered", "true");
    private static final Map<String, String> field_57478 = Map.of("facing", "up", "triggered", "true");
    private static final Map<String, String> field_57479 = Map.of("facing", "west", "triggered", "true");
    private static final Map<String, String> field_57480 = Map.of("type", "bottom");
    private static final Map<String, String> field_57481 = Map.of("type", "double");
    private static final Map<String, String> field_57482 = Map.of("type", "top");
    private static final Map<String, String> field_57483 = Map.of("east", "false", "north", "false", "south", "false", "up", "false", "west", "false");
    private static final Map<String, String> field_57484 = Map.of("east", "false", "north", "false", "south", "false", "west", "false");
    private static final Map<String, String> field_57485 = Map.of("east", "true", "north", "false", "south", "false", "west", "false");
    private static final Map<String, String> field_57486 = Map.of("east", "false", "north", "false", "south", "true", "west", "false");
    private static final Map<String, String> field_57487 = Map.of("east", "true", "north", "false", "south", "true", "west", "false");
    private static final Map<String, String> field_57488 = Map.of("east", "false", "north", "true", "south", "false", "west", "false");
    private static final Map<String, String> field_57489 = Map.of("east", "true", "north", "true", "south", "false", "west", "false");
    private static final Map<String, String> field_57454 = Map.of("east", "false", "north", "true", "south", "true", "west", "false");
    private static final Map<String, String> field_57455 = Map.of("east", "true", "north", "true", "south", "true", "west", "false");
    private static final Map<String, String> field_57456 = Map.of("east", "false", "north", "false", "south", "false", "west", "true");
    private static final Map<String, String> field_57457 = Map.of("east", "true", "north", "false", "south", "false", "west", "true");
    private static final Map<String, String> field_57458 = Map.of("east", "false", "north", "false", "south", "true", "west", "true");
    private static final Map<String, String> field_57459 = Map.of("east", "true", "north", "false", "south", "true", "west", "true");
    private static final Map<String, String> field_57460 = Map.of("east", "false", "north", "true", "south", "false", "west", "true");
    private static final Map<String, String> field_57461 = Map.of("east", "true", "north", "true", "south", "false", "west", "true");
    private static final Map<String, String> field_57462 = Map.of("east", "false", "north", "true", "south", "true", "west", "true");
    private static final Map<String, String> field_57463 = Map.of("east", "true", "north", "true", "south", "true", "west", "true");

    private static Dynamic<?> method_68178(String string) {
        return new Dynamic<>(JavaOps.INSTANCE, Map.of("Name", string)).convert(NbtOps.INSTANCE);
    }

    private static Dynamic<?> method_68177(String string, Map<String, String> map) {
        return new Dynamic<>(JavaOps.INSTANCE, Map.of("Name", string, "Properties", map)).convert(NbtOps.INSTANCE);
    }

    /**
     * @param oldIdAndMeta {@code (id << 4) | metadata}
     */
    private static void putStates(int oldIdAndMeta, Dynamic<?> dynamic, Dynamic<?>... dynamics) {
        OLD_STATE_TO_DYNAMIC[oldIdAndMeta] = dynamic;
        int i = oldIdAndMeta >> 4;
        if (OLD_BLOCK_TO_DYNAMIC[i] == null) {
            OLD_BLOCK_TO_DYNAMIC[i] = dynamic;
        }

        for (Dynamic<?> dynamic2 : dynamics) {
            String string = dynamic2.get("Name").asString("");
            OLD_BLOCK_TO_ID.putIfAbsent(string, oldIdAndMeta);
            OLD_STATE_TO_ID.put(dynamic2, oldIdAndMeta);
        }
    }

    private static void fillEmptyStates() {
        for (int i = 0; i < OLD_STATE_TO_DYNAMIC.length; i++) {
            if (OLD_STATE_TO_DYNAMIC[i] == null) {
                OLD_STATE_TO_DYNAMIC[i] = OLD_BLOCK_TO_DYNAMIC[i >> 4];
            }
        }
    }

    public static Dynamic<?> lookupState(Dynamic<?> dynamic) {
        int i = OLD_STATE_TO_ID.getInt(dynamic);
        if (i >= 0 && i < OLD_STATE_TO_DYNAMIC.length) {
            Dynamic<?> dynamic2 = OLD_STATE_TO_DYNAMIC[i];
            return dynamic2 == null ? dynamic : dynamic2;
        } else {
            return dynamic;
        }
    }

    public static String lookupBlock(String oldBlockName) {
        int i = OLD_BLOCK_TO_ID.getInt(oldBlockName);
        if (i >= 0 && i < OLD_STATE_TO_DYNAMIC.length) {
            Dynamic<?> dynamic = OLD_STATE_TO_DYNAMIC[i];
            return dynamic == null ? oldBlockName : dynamic.get("Name").asString("");
        } else {
            return oldBlockName;
        }
    }

    public static String lookupStateBlock(int stateId) {
        if (stateId >= 0 && stateId < OLD_STATE_TO_DYNAMIC.length) {
            Dynamic<?> dynamic = OLD_STATE_TO_DYNAMIC[stateId];
            return dynamic == null ? "minecraft:air" : dynamic.get("Name").asString("");
        } else {
            return "minecraft:air";
        }
    }

    public static Dynamic<?> lookupState(int stateId) {
        Dynamic<?> dynamic = null;
        if (stateId >= 0 && stateId < OLD_STATE_TO_DYNAMIC.length) {
            dynamic = OLD_STATE_TO_DYNAMIC[stateId];
        }

        return dynamic == null ? OLD_STATE_TO_DYNAMIC[0] : dynamic;
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 0 and 15 before 1.13.
     */
    private static void putStatesFromBlocks0To15() {
        putStates(0, method_68178("minecraft:air"), method_68178("minecraft:air"));
        putStates(16, method_68178("minecraft:stone"), method_68177("minecraft:stone", Map.of("variant", "stone")));
        putStates(17, method_68178("minecraft:granite"), method_68177("minecraft:stone", Map.of("variant", "granite")));
        putStates(18, method_68178("minecraft:polished_granite"), method_68177("minecraft:stone", Map.of("variant", "smooth_granite")));
        putStates(19, method_68178("minecraft:diorite"), method_68177("minecraft:stone", Map.of("variant", "diorite")));
        putStates(20, method_68178("minecraft:polished_diorite"), method_68177("minecraft:stone", Map.of("variant", "smooth_diorite")));
        putStates(21, method_68178("minecraft:andesite"), method_68177("minecraft:stone", Map.of("variant", "andesite")));
        putStates(22, method_68178("minecraft:polished_andesite"), method_68177("minecraft:stone", Map.of("variant", "smooth_andesite")));
        putStates(
            32,
            method_68177("minecraft:grass_block", field_57465),
            method_68177("minecraft:grass", field_57465),
            method_68177("minecraft:grass", Map.of("snowy", "true"))
        );
        putStates(
            48,
            method_68178("minecraft:dirt"),
            method_68177("minecraft:dirt", Map.of("snowy", "false", "variant", "dirt")),
            method_68177("minecraft:dirt", Map.of("snowy", "true", "variant", "dirt"))
        );
        putStates(
            49,
            method_68178("minecraft:coarse_dirt"),
            method_68177("minecraft:dirt", Map.of("snowy", "false", "variant", "coarse_dirt")),
            method_68177("minecraft:dirt", Map.of("snowy", "true", "variant", "coarse_dirt"))
        );
        putStates(
            50,
            method_68177("minecraft:podzol", field_57465),
            method_68177("minecraft:dirt", Map.of("snowy", "false", "variant", "podzol")),
            method_68177("minecraft:dirt", Map.of("snowy", "true", "variant", "podzol"))
        );
        putStates(64, method_68178("minecraft:cobblestone"), method_68178("minecraft:cobblestone"));
        putStates(80, method_68178("minecraft:oak_planks"), method_68177("minecraft:planks", Map.of("variant", "oak")));
        putStates(81, method_68178("minecraft:spruce_planks"), method_68177("minecraft:planks", Map.of("variant", "spruce")));
        putStates(82, method_68178("minecraft:birch_planks"), method_68177("minecraft:planks", Map.of("variant", "birch")));
        putStates(83, method_68178("minecraft:jungle_planks"), method_68177("minecraft:planks", Map.of("variant", "jungle")));
        putStates(84, method_68178("minecraft:acacia_planks"), method_68177("minecraft:planks", Map.of("variant", "acacia")));
        putStates(85, method_68178("minecraft:dark_oak_planks"), method_68177("minecraft:planks", Map.of("variant", "dark_oak")));
        putStates(96, method_68177("minecraft:oak_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "oak")));
        putStates(97, method_68177("minecraft:spruce_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "spruce")));
        putStates(98, method_68177("minecraft:birch_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "birch")));
        putStates(99, method_68177("minecraft:jungle_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "jungle")));
        putStates(100, method_68177("minecraft:acacia_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "acacia")));
        putStates(101, method_68177("minecraft:dark_oak_sapling", field_57466), method_68177("minecraft:sapling", Map.of("stage", "0", "type", "dark_oak")));
        putStates(104, method_68177("minecraft:oak_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "oak")));
        putStates(105, method_68177("minecraft:spruce_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "spruce")));
        putStates(106, method_68177("minecraft:birch_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "birch")));
        putStates(107, method_68177("minecraft:jungle_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "jungle")));
        putStates(108, method_68177("minecraft:acacia_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "acacia")));
        putStates(109, method_68177("minecraft:dark_oak_sapling", field_57467), method_68177("minecraft:sapling", Map.of("stage", "1", "type", "dark_oak")));
        putStates(112, method_68178("minecraft:bedrock"), method_68178("minecraft:bedrock"));
        putStates(128, method_68177("minecraft:water", field_57303), method_68177("minecraft:flowing_water", field_57303));
        putStates(129, method_68177("minecraft:water", field_57304), method_68177("minecraft:flowing_water", field_57304));
        putStates(130, method_68177("minecraft:water", field_57311), method_68177("minecraft:flowing_water", field_57311));
        putStates(131, method_68177("minecraft:water", field_57312), method_68177("minecraft:flowing_water", field_57312));
        putStates(132, method_68177("minecraft:water", field_57313), method_68177("minecraft:flowing_water", field_57313));
        putStates(133, method_68177("minecraft:water", field_57314), method_68177("minecraft:flowing_water", field_57314));
        putStates(134, method_68177("minecraft:water", field_57315), method_68177("minecraft:flowing_water", field_57315));
        putStates(135, method_68177("minecraft:water", field_57316), method_68177("minecraft:flowing_water", field_57316));
        putStates(136, method_68177("minecraft:water", field_57317), method_68177("minecraft:flowing_water", field_57317));
        putStates(137, method_68177("minecraft:water", field_57318), method_68177("minecraft:flowing_water", field_57318));
        putStates(138, method_68177("minecraft:water", field_57305), method_68177("minecraft:flowing_water", field_57305));
        putStates(139, method_68177("minecraft:water", field_57306), method_68177("minecraft:flowing_water", field_57306));
        putStates(140, method_68177("minecraft:water", field_57307), method_68177("minecraft:flowing_water", field_57307));
        putStates(141, method_68177("minecraft:water", field_57308), method_68177("minecraft:flowing_water", field_57308));
        putStates(142, method_68177("minecraft:water", field_57309), method_68177("minecraft:flowing_water", field_57309));
        putStates(143, method_68177("minecraft:water", field_57310), method_68177("minecraft:flowing_water", field_57310));
        putStates(144, method_68177("minecraft:water", field_57303), method_68177("minecraft:water", field_57303));
        putStates(145, method_68177("minecraft:water", field_57304), method_68177("minecraft:water", field_57304));
        putStates(146, method_68177("minecraft:water", field_57311), method_68177("minecraft:water", field_57311));
        putStates(147, method_68177("minecraft:water", field_57312), method_68177("minecraft:water", field_57312));
        putStates(148, method_68177("minecraft:water", field_57313), method_68177("minecraft:water", field_57313));
        putStates(149, method_68177("minecraft:water", field_57314), method_68177("minecraft:water", field_57314));
        putStates(150, method_68177("minecraft:water", field_57315), method_68177("minecraft:water", field_57315));
        putStates(151, method_68177("minecraft:water", field_57316), method_68177("minecraft:water", field_57316));
        putStates(152, method_68177("minecraft:water", field_57317), method_68177("minecraft:water", field_57317));
        putStates(153, method_68177("minecraft:water", field_57318), method_68177("minecraft:water", field_57318));
        putStates(154, method_68177("minecraft:water", field_57305), method_68177("minecraft:water", field_57305));
        putStates(155, method_68177("minecraft:water", field_57306), method_68177("minecraft:water", field_57306));
        putStates(156, method_68177("minecraft:water", field_57307), method_68177("minecraft:water", field_57307));
        putStates(157, method_68177("minecraft:water", field_57308), method_68177("minecraft:water", field_57308));
        putStates(158, method_68177("minecraft:water", field_57309), method_68177("minecraft:water", field_57309));
        putStates(159, method_68177("minecraft:water", field_57310), method_68177("minecraft:water", field_57310));
        putStates(160, method_68177("minecraft:lava", field_57303), method_68177("minecraft:flowing_lava", field_57303));
        putStates(161, method_68177("minecraft:lava", field_57304), method_68177("minecraft:flowing_lava", field_57304));
        putStates(162, method_68177("minecraft:lava", field_57311), method_68177("minecraft:flowing_lava", field_57311));
        putStates(163, method_68177("minecraft:lava", field_57312), method_68177("minecraft:flowing_lava", field_57312));
        putStates(164, method_68177("minecraft:lava", field_57313), method_68177("minecraft:flowing_lava", field_57313));
        putStates(165, method_68177("minecraft:lava", field_57314), method_68177("minecraft:flowing_lava", field_57314));
        putStates(166, method_68177("minecraft:lava", field_57315), method_68177("minecraft:flowing_lava", field_57315));
        putStates(167, method_68177("minecraft:lava", field_57316), method_68177("minecraft:flowing_lava", field_57316));
        putStates(168, method_68177("minecraft:lava", field_57317), method_68177("minecraft:flowing_lava", field_57317));
        putStates(169, method_68177("minecraft:lava", field_57318), method_68177("minecraft:flowing_lava", field_57318));
        putStates(170, method_68177("minecraft:lava", field_57305), method_68177("minecraft:flowing_lava", field_57305));
        putStates(171, method_68177("minecraft:lava", field_57306), method_68177("minecraft:flowing_lava", field_57306));
        putStates(172, method_68177("minecraft:lava", field_57307), method_68177("minecraft:flowing_lava", field_57307));
        putStates(173, method_68177("minecraft:lava", field_57308), method_68177("minecraft:flowing_lava", field_57308));
        putStates(174, method_68177("minecraft:lava", field_57309), method_68177("minecraft:flowing_lava", field_57309));
        putStates(175, method_68177("minecraft:lava", field_57310), method_68177("minecraft:flowing_lava", field_57310));
        putStates(176, method_68177("minecraft:lava", field_57303), method_68177("minecraft:lava", field_57303));
        putStates(177, method_68177("minecraft:lava", field_57304), method_68177("minecraft:lava", field_57304));
        putStates(178, method_68177("minecraft:lava", field_57311), method_68177("minecraft:lava", field_57311));
        putStates(179, method_68177("minecraft:lava", field_57312), method_68177("minecraft:lava", field_57312));
        putStates(180, method_68177("minecraft:lava", field_57313), method_68177("minecraft:lava", field_57313));
        putStates(181, method_68177("minecraft:lava", field_57314), method_68177("minecraft:lava", field_57314));
        putStates(182, method_68177("minecraft:lava", field_57315), method_68177("minecraft:lava", field_57315));
        putStates(183, method_68177("minecraft:lava", field_57316), method_68177("minecraft:lava", field_57316));
        putStates(184, method_68177("minecraft:lava", field_57317), method_68177("minecraft:lava", field_57317));
        putStates(185, method_68177("minecraft:lava", field_57318), method_68177("minecraft:lava", field_57318));
        putStates(186, method_68177("minecraft:lava", field_57305), method_68177("minecraft:lava", field_57305));
        putStates(187, method_68177("minecraft:lava", field_57306), method_68177("minecraft:lava", field_57306));
        putStates(188, method_68177("minecraft:lava", field_57307), method_68177("minecraft:lava", field_57307));
        putStates(189, method_68177("minecraft:lava", field_57308), method_68177("minecraft:lava", field_57308));
        putStates(190, method_68177("minecraft:lava", field_57309), method_68177("minecraft:lava", field_57309));
        putStates(191, method_68177("minecraft:lava", field_57310), method_68177("minecraft:lava", field_57310));
        putStates(192, method_68178("minecraft:sand"), method_68177("minecraft:sand", Map.of("variant", "sand")));
        putStates(193, method_68178("minecraft:red_sand"), method_68177("minecraft:sand", Map.of("variant", "red_sand")));
        putStates(208, method_68178("minecraft:gravel"), method_68178("minecraft:gravel"));
        putStates(224, method_68178("minecraft:gold_ore"), method_68178("minecraft:gold_ore"));
        putStates(240, method_68178("minecraft:iron_ore"), method_68178("minecraft:iron_ore"));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 16 and 31 before 1.13.
     */
    private static void putStatesFromBlocks16To31() {
        putStates(256, method_68178("minecraft:coal_ore"), method_68178("minecraft:coal_ore"));
        putStates(272, method_68177("minecraft:oak_log", field_57124), method_68177("minecraft:log", Map.of("axis", "y", "variant", "oak")));
        putStates(273, method_68177("minecraft:spruce_log", field_57124), method_68177("minecraft:log", Map.of("axis", "y", "variant", "spruce")));
        putStates(274, method_68177("minecraft:birch_log", field_57124), method_68177("minecraft:log", Map.of("axis", "y", "variant", "birch")));
        putStates(275, method_68177("minecraft:jungle_log", field_57124), method_68177("minecraft:log", Map.of("axis", "y", "variant", "jungle")));
        putStates(276, method_68177("minecraft:oak_log", field_57123), method_68177("minecraft:log", Map.of("axis", "x", "variant", "oak")));
        putStates(277, method_68177("minecraft:spruce_log", field_57123), method_68177("minecraft:log", Map.of("axis", "x", "variant", "spruce")));
        putStates(278, method_68177("minecraft:birch_log", field_57123), method_68177("minecraft:log", Map.of("axis", "x", "variant", "birch")));
        putStates(279, method_68177("minecraft:jungle_log", field_57123), method_68177("minecraft:log", Map.of("axis", "x", "variant", "jungle")));
        putStates(280, method_68177("minecraft:oak_log", field_57125), method_68177("minecraft:log", Map.of("axis", "z", "variant", "oak")));
        putStates(281, method_68177("minecraft:spruce_log", field_57125), method_68177("minecraft:log", Map.of("axis", "z", "variant", "spruce")));
        putStates(282, method_68177("minecraft:birch_log", field_57125), method_68177("minecraft:log", Map.of("axis", "z", "variant", "birch")));
        putStates(283, method_68177("minecraft:jungle_log", field_57125), method_68177("minecraft:log", Map.of("axis", "z", "variant", "jungle")));
        putStates(284, method_68178("minecraft:oak_bark"), method_68177("minecraft:log", Map.of("axis", "none", "variant", "oak")));
        putStates(285, method_68178("minecraft:spruce_bark"), method_68177("minecraft:log", Map.of("axis", "none", "variant", "spruce")));
        putStates(286, method_68178("minecraft:birch_bark"), method_68177("minecraft:log", Map.of("axis", "none", "variant", "birch")));
        putStates(287, method_68178("minecraft:jungle_bark"), method_68177("minecraft:log", Map.of("axis", "none", "variant", "jungle")));
        putStates(
            288,
            method_68177("minecraft:oak_leaves", field_57127),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "true", "variant", "oak"))
        );
        putStates(
            289,
            method_68177("minecraft:spruce_leaves", field_57127),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "true", "variant", "spruce"))
        );
        putStates(
            290,
            method_68177("minecraft:birch_leaves", field_57127),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "true", "variant", "birch"))
        );
        putStates(
            291,
            method_68177("minecraft:jungle_leaves", field_57127),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "true", "variant", "jungle"))
        );
        putStates(
            292,
            method_68177("minecraft:oak_leaves", field_57126),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "false", "variant", "oak"))
        );
        putStates(
            293,
            method_68177("minecraft:spruce_leaves", field_57126),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "false", "variant", "spruce"))
        );
        putStates(
            294,
            method_68177("minecraft:birch_leaves", field_57126),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "false", "variant", "birch"))
        );
        putStates(
            295,
            method_68177("minecraft:jungle_leaves", field_57126),
            method_68177("minecraft:leaves", Map.of("check_decay", "false", "decayable", "false", "variant", "jungle"))
        );
        putStates(
            296,
            method_68177("minecraft:oak_leaves", field_57129),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "true", "variant", "oak"))
        );
        putStates(
            297,
            method_68177("minecraft:spruce_leaves", field_57129),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "true", "variant", "spruce"))
        );
        putStates(
            298,
            method_68177("minecraft:birch_leaves", field_57129),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "true", "variant", "birch"))
        );
        putStates(
            299,
            method_68177("minecraft:jungle_leaves", field_57129),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "true", "variant", "jungle"))
        );
        putStates(
            300,
            method_68177("minecraft:oak_leaves", field_57128),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "false", "variant", "oak"))
        );
        putStates(
            301,
            method_68177("minecraft:spruce_leaves", field_57128),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "false", "variant", "spruce"))
        );
        putStates(
            302,
            method_68177("minecraft:birch_leaves", field_57128),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "false", "variant", "birch"))
        );
        putStates(
            303,
            method_68177("minecraft:jungle_leaves", field_57128),
            method_68177("minecraft:leaves", Map.of("check_decay", "true", "decayable", "false", "variant", "jungle"))
        );
        putStates(304, method_68178("minecraft:sponge"), method_68177("minecraft:sponge", Map.of("wet", "false")));
        putStates(305, method_68178("minecraft:wet_sponge"), method_68177("minecraft:sponge", Map.of("wet", "true")));
        putStates(320, method_68178("minecraft:glass"), method_68178("minecraft:glass"));
        putStates(336, method_68178("minecraft:lapis_ore"), method_68178("minecraft:lapis_ore"));
        putStates(352, method_68178("minecraft:lapis_block"), method_68178("minecraft:lapis_block"));
        putStates(368, method_68177("minecraft:dispenser", field_57468), method_68177("minecraft:dispenser", field_57468));
        putStates(369, method_68177("minecraft:dispenser", field_57472), method_68177("minecraft:dispenser", field_57472));
        putStates(370, method_68177("minecraft:dispenser", field_57470), method_68177("minecraft:dispenser", field_57470));
        putStates(371, method_68177("minecraft:dispenser", field_57471), method_68177("minecraft:dispenser", field_57471));
        putStates(372, method_68177("minecraft:dispenser", field_57473), method_68177("minecraft:dispenser", field_57473));
        putStates(373, method_68177("minecraft:dispenser", field_57469), method_68177("minecraft:dispenser", field_57469));
        putStates(376, method_68177("minecraft:dispenser", field_57474), method_68177("minecraft:dispenser", field_57474));
        putStates(377, method_68177("minecraft:dispenser", field_57478), method_68177("minecraft:dispenser", field_57478));
        putStates(378, method_68177("minecraft:dispenser", field_57476), method_68177("minecraft:dispenser", field_57476));
        putStates(379, method_68177("minecraft:dispenser", field_57477), method_68177("minecraft:dispenser", field_57477));
        putStates(380, method_68177("minecraft:dispenser", field_57479), method_68177("minecraft:dispenser", field_57479));
        putStates(381, method_68177("minecraft:dispenser", field_57475), method_68177("minecraft:dispenser", field_57475));
        putStates(384, method_68178("minecraft:sandstone"), method_68177("minecraft:sandstone", Map.of("type", "sandstone")));
        putStates(385, method_68178("minecraft:chiseled_sandstone"), method_68177("minecraft:sandstone", Map.of("type", "chiseled_sandstone")));
        putStates(386, method_68178("minecraft:cut_sandstone"), method_68177("minecraft:sandstone", Map.of("type", "smooth_sandstone")));
        putStates(400, method_68178("minecraft:note_block"), method_68178("minecraft:noteblock"));
        putStates(
            416,
            method_68177("minecraft:red_bed", Map.of("facing", "south", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "south", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "south", "occupied", "true", "part", "foot"))
        );
        putStates(
            417,
            method_68177("minecraft:red_bed", Map.of("facing", "west", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "west", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "west", "occupied", "true", "part", "foot"))
        );
        putStates(
            418,
            method_68177("minecraft:red_bed", Map.of("facing", "north", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "north", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "north", "occupied", "true", "part", "foot"))
        );
        putStates(
            419,
            method_68177("minecraft:red_bed", Map.of("facing", "east", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "east", "occupied", "false", "part", "foot")),
            method_68177("minecraft:bed", Map.of("facing", "east", "occupied", "true", "part", "foot"))
        );
        putStates(
            424,
            method_68177("minecraft:red_bed", Map.of("facing", "south", "occupied", "false", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "south", "occupied", "false", "part", "head"))
        );
        putStates(
            425,
            method_68177("minecraft:red_bed", Map.of("facing", "west", "occupied", "false", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "west", "occupied", "false", "part", "head"))
        );
        putStates(
            426,
            method_68177("minecraft:red_bed", Map.of("facing", "north", "occupied", "false", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "north", "occupied", "false", "part", "head"))
        );
        putStates(
            427,
            method_68177("minecraft:red_bed", Map.of("facing", "east", "occupied", "false", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "east", "occupied", "false", "part", "head"))
        );
        putStates(
            428,
            method_68177("minecraft:red_bed", Map.of("facing", "south", "occupied", "true", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "south", "occupied", "true", "part", "head"))
        );
        putStates(
            429,
            method_68177("minecraft:red_bed", Map.of("facing", "west", "occupied", "true", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "west", "occupied", "true", "part", "head"))
        );
        putStates(
            430,
            method_68177("minecraft:red_bed", Map.of("facing", "north", "occupied", "true", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "north", "occupied", "true", "part", "head"))
        );
        putStates(
            431,
            method_68177("minecraft:red_bed", Map.of("facing", "east", "occupied", "true", "part", "head")),
            method_68177("minecraft:bed", Map.of("facing", "east", "occupied", "true", "part", "head"))
        );
        putStates(432, method_68177("minecraft:powered_rail", field_57426), method_68177("minecraft:golden_rail", field_57426));
        putStates(433, method_68177("minecraft:powered_rail", field_57424), method_68177("minecraft:golden_rail", field_57424));
        putStates(434, method_68177("minecraft:powered_rail", field_57416), method_68177("minecraft:golden_rail", field_57416));
        putStates(435, method_68177("minecraft:powered_rail", field_57422), method_68177("minecraft:golden_rail", field_57422));
        putStates(436, method_68177("minecraft:powered_rail", field_57418), method_68177("minecraft:golden_rail", field_57418));
        putStates(437, method_68177("minecraft:powered_rail", field_57420), method_68177("minecraft:golden_rail", field_57420));
        putStates(440, method_68177("minecraft:powered_rail", field_57464), method_68177("minecraft:golden_rail", field_57464));
        putStates(441, method_68177("minecraft:powered_rail", field_57425), method_68177("minecraft:golden_rail", field_57425));
        putStates(442, method_68177("minecraft:powered_rail", field_57417), method_68177("minecraft:golden_rail", field_57417));
        putStates(443, method_68177("minecraft:powered_rail", field_57423), method_68177("minecraft:golden_rail", field_57423));
        putStates(444, method_68177("minecraft:powered_rail", field_57419), method_68177("minecraft:golden_rail", field_57419));
        putStates(445, method_68177("minecraft:powered_rail", field_57421), method_68177("minecraft:golden_rail", field_57421));
        putStates(448, method_68177("minecraft:detector_rail", field_57426), method_68177("minecraft:detector_rail", field_57426));
        putStates(449, method_68177("minecraft:detector_rail", field_57424), method_68177("minecraft:detector_rail", field_57424));
        putStates(450, method_68177("minecraft:detector_rail", field_57416), method_68177("minecraft:detector_rail", field_57416));
        putStates(451, method_68177("minecraft:detector_rail", field_57422), method_68177("minecraft:detector_rail", field_57422));
        putStates(452, method_68177("minecraft:detector_rail", field_57418), method_68177("minecraft:detector_rail", field_57418));
        putStates(453, method_68177("minecraft:detector_rail", field_57420), method_68177("minecraft:detector_rail", field_57420));
        putStates(456, method_68177("minecraft:detector_rail", field_57464), method_68177("minecraft:detector_rail", field_57464));
        putStates(457, method_68177("minecraft:detector_rail", field_57425), method_68177("minecraft:detector_rail", field_57425));
        putStates(458, method_68177("minecraft:detector_rail", field_57417), method_68177("minecraft:detector_rail", field_57417));
        putStates(459, method_68177("minecraft:detector_rail", field_57423), method_68177("minecraft:detector_rail", field_57423));
        putStates(460, method_68177("minecraft:detector_rail", field_57419), method_68177("minecraft:detector_rail", field_57419));
        putStates(461, method_68177("minecraft:detector_rail", field_57421), method_68177("minecraft:detector_rail", field_57421));
        putStates(464, method_68177("minecraft:sticky_piston", field_57142), method_68177("minecraft:sticky_piston", field_57142));
        putStates(465, method_68177("minecraft:sticky_piston", field_57270), method_68177("minecraft:sticky_piston", field_57270));
        putStates(466, method_68177("minecraft:sticky_piston", field_57224), method_68177("minecraft:sticky_piston", field_57224));
        putStates(467, method_68177("minecraft:sticky_piston", field_57195), method_68177("minecraft:sticky_piston", field_57195));
        putStates(468, method_68177("minecraft:sticky_piston", field_57277), method_68177("minecraft:sticky_piston", field_57277));
        putStates(469, method_68177("minecraft:sticky_piston", field_57149), method_68177("minecraft:sticky_piston", field_57149));
        putStates(472, method_68177("minecraft:sticky_piston", field_57143), method_68177("minecraft:sticky_piston", field_57143));
        putStates(473, method_68177("minecraft:sticky_piston", field_57271), method_68177("minecraft:sticky_piston", field_57271));
        putStates(474, method_68177("minecraft:sticky_piston", field_57225), method_68177("minecraft:sticky_piston", field_57225));
        putStates(475, method_68177("minecraft:sticky_piston", field_57196), method_68177("minecraft:sticky_piston", field_57196));
        putStates(476, method_68177("minecraft:sticky_piston", field_57278), method_68177("minecraft:sticky_piston", field_57278));
        putStates(477, method_68177("minecraft:sticky_piston", field_57150), method_68177("minecraft:sticky_piston", field_57150));
        putStates(480, method_68178("minecraft:cobweb"), method_68178("minecraft:web"));
        putStates(496, method_68178("minecraft:dead_bush"), method_68177("minecraft:tallgrass", Map.of("type", "dead_bush")));
        putStates(497, method_68178("minecraft:grass"), method_68177("minecraft:tallgrass", Map.of("type", "tall_grass")));
        putStates(498, method_68178("minecraft:fern"), method_68177("minecraft:tallgrass", Map.of("type", "fern")));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 32 and 47 before 1.13.
     */
    private static void putStatesFromBlocks32To47() {
        putStates(512, method_68178("minecraft:dead_bush"), method_68178("minecraft:deadbush"));
        putStates(528, method_68177("minecraft:piston", field_57142), method_68177("minecraft:piston", field_57142));
        putStates(529, method_68177("minecraft:piston", field_57270), method_68177("minecraft:piston", field_57270));
        putStates(530, method_68177("minecraft:piston", field_57224), method_68177("minecraft:piston", field_57224));
        putStates(531, method_68177("minecraft:piston", field_57195), method_68177("minecraft:piston", field_57195));
        putStates(532, method_68177("minecraft:piston", field_57277), method_68177("minecraft:piston", field_57277));
        putStates(533, method_68177("minecraft:piston", field_57149), method_68177("minecraft:piston", field_57149));
        putStates(536, method_68177("minecraft:piston", field_57143), method_68177("minecraft:piston", field_57143));
        putStates(537, method_68177("minecraft:piston", field_57271), method_68177("minecraft:piston", field_57271));
        putStates(538, method_68177("minecraft:piston", field_57225), method_68177("minecraft:piston", field_57225));
        putStates(539, method_68177("minecraft:piston", field_57196), method_68177("minecraft:piston", field_57196));
        putStates(540, method_68177("minecraft:piston", field_57278), method_68177("minecraft:piston", field_57278));
        putStates(541, method_68177("minecraft:piston", field_57150), method_68177("minecraft:piston", field_57150));
        putStates(
            544,
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "true", "type", "normal"))
        );
        putStates(
            545,
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "true", "type", "normal"))
        );
        putStates(
            546,
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "true", "type", "normal"))
        );
        putStates(
            547,
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "true", "type", "normal"))
        );
        putStates(
            548,
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "true", "type", "normal"))
        );
        putStates(
            549,
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "false", "type", "normal")),
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "true", "type", "normal"))
        );
        putStates(
            552,
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "down", "short", "true", "type", "sticky"))
        );
        putStates(
            553,
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "up", "short", "true", "type", "sticky"))
        );
        putStates(
            554,
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "north", "short", "true", "type", "sticky"))
        );
        putStates(
            555,
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "south", "short", "true", "type", "sticky"))
        );
        putStates(
            556,
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "west", "short", "true", "type", "sticky"))
        );
        putStates(
            557,
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "false", "type", "sticky")),
            method_68177("minecraft:piston_head", Map.of("facing", "east", "short", "true", "type", "sticky"))
        );
        putStates(560, method_68178("minecraft:white_wool"), method_68177("minecraft:wool", field_57170));
        putStates(561, method_68178("minecraft:orange_wool"), method_68177("minecraft:wool", field_57139));
        putStates(562, method_68178("minecraft:magenta_wool"), method_68177("minecraft:wool", field_57138));
        putStates(563, method_68178("minecraft:light_blue_wool"), method_68177("minecraft:wool", field_57136));
        putStates(564, method_68178("minecraft:yellow_wool"), method_68177("minecraft:wool", field_57171));
        putStates(565, method_68178("minecraft:lime_wool"), method_68177("minecraft:wool", field_57137));
        putStates(566, method_68178("minecraft:pink_wool"), method_68177("minecraft:wool", field_57166));
        putStates(567, method_68178("minecraft:gray_wool"), method_68177("minecraft:wool", field_57134));
        putStates(568, method_68178("minecraft:light_gray_wool"), method_68177("minecraft:wool", field_57169));
        putStates(569, method_68178("minecraft:cyan_wool"), method_68177("minecraft:wool", field_57133));
        putStates(570, method_68178("minecraft:purple_wool"), method_68177("minecraft:wool", field_57167));
        putStates(571, method_68178("minecraft:blue_wool"), method_68177("minecraft:wool", field_57131));
        putStates(572, method_68178("minecraft:brown_wool"), method_68177("minecraft:wool", field_57132));
        putStates(573, method_68178("minecraft:green_wool"), method_68177("minecraft:wool", field_57135));
        putStates(574, method_68178("minecraft:red_wool"), method_68177("minecraft:wool", field_57168));
        putStates(575, method_68178("minecraft:black_wool"), method_68177("minecraft:wool", field_57130));
        putStates(
            576,
            method_68177("minecraft:moving_piston", Map.of("facing", "down", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "down", "type", "normal"))
        );
        putStates(
            577,
            method_68177("minecraft:moving_piston", Map.of("facing", "up", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "up", "type", "normal"))
        );
        putStates(
            578,
            method_68177("minecraft:moving_piston", Map.of("facing", "north", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "north", "type", "normal"))
        );
        putStates(
            579,
            method_68177("minecraft:moving_piston", Map.of("facing", "south", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "south", "type", "normal"))
        );
        putStates(
            580,
            method_68177("minecraft:moving_piston", Map.of("facing", "west", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "west", "type", "normal"))
        );
        putStates(
            581,
            method_68177("minecraft:moving_piston", Map.of("facing", "east", "type", "normal")),
            method_68177("minecraft:piston_extension", Map.of("facing", "east", "type", "normal"))
        );
        putStates(
            584,
            method_68177("minecraft:moving_piston", Map.of("facing", "down", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "down", "type", "sticky"))
        );
        putStates(
            585,
            method_68177("minecraft:moving_piston", Map.of("facing", "up", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "up", "type", "sticky"))
        );
        putStates(
            586,
            method_68177("minecraft:moving_piston", Map.of("facing", "north", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "north", "type", "sticky"))
        );
        putStates(
            587,
            method_68177("minecraft:moving_piston", Map.of("facing", "south", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "south", "type", "sticky"))
        );
        putStates(
            588,
            method_68177("minecraft:moving_piston", Map.of("facing", "west", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "west", "type", "sticky"))
        );
        putStates(
            589,
            method_68177("minecraft:moving_piston", Map.of("facing", "east", "type", "sticky")),
            method_68177("minecraft:piston_extension", Map.of("facing", "east", "type", "sticky"))
        );
        putStates(592, method_68178("minecraft:dandelion"), method_68177("minecraft:yellow_flower", Map.of("type", "dandelion")));
        putStates(608, method_68178("minecraft:poppy"), method_68177("minecraft:red_flower", Map.of("type", "poppy")));
        putStates(609, method_68178("minecraft:blue_orchid"), method_68177("minecraft:red_flower", Map.of("type", "blue_orchid")));
        putStates(610, method_68178("minecraft:allium"), method_68177("minecraft:red_flower", Map.of("type", "allium")));
        putStates(611, method_68178("minecraft:azure_bluet"), method_68177("minecraft:red_flower", Map.of("type", "houstonia")));
        putStates(612, method_68178("minecraft:red_tulip"), method_68177("minecraft:red_flower", Map.of("type", "red_tulip")));
        putStates(613, method_68178("minecraft:orange_tulip"), method_68177("minecraft:red_flower", Map.of("type", "orange_tulip")));
        putStates(614, method_68178("minecraft:white_tulip"), method_68177("minecraft:red_flower", Map.of("type", "white_tulip")));
        putStates(615, method_68178("minecraft:pink_tulip"), method_68177("minecraft:red_flower", Map.of("type", "pink_tulip")));
        putStates(616, method_68178("minecraft:oxeye_daisy"), method_68177("minecraft:red_flower", Map.of("type", "oxeye_daisy")));
        putStates(624, method_68178("minecraft:brown_mushroom"), method_68178("minecraft:brown_mushroom"));
        putStates(640, method_68178("minecraft:red_mushroom"), method_68178("minecraft:red_mushroom"));
        putStates(656, method_68178("minecraft:gold_block"), method_68178("minecraft:gold_block"));
        putStates(672, method_68178("minecraft:iron_block"), method_68178("minecraft:iron_block"));
        putStates(
            688,
            method_68177("minecraft:stone_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "stone"))
        );
        putStates(
            689,
            method_68177("minecraft:sandstone_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "sandstone"))
        );
        putStates(
            690,
            method_68177("minecraft:petrified_oak_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "wood_old"))
        );
        putStates(
            691,
            method_68177("minecraft:cobblestone_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "cobblestone"))
        );
        putStates(
            692,
            method_68177("minecraft:brick_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "brick"))
        );
        putStates(
            693,
            method_68177("minecraft:stone_brick_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "stone_brick"))
        );
        putStates(
            694,
            method_68177("minecraft:nether_brick_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "nether_brick"))
        );
        putStates(
            695,
            method_68177("minecraft:quartz_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "false", "variant", "quartz"))
        );
        putStates(696, method_68178("minecraft:smooth_stone"), method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "stone")));
        putStates(
            697, method_68178("minecraft:smooth_sandstone"), method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "sandstone"))
        );
        putStates(
            698,
            method_68177("minecraft:petrified_oak_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "wood_old"))
        );
        putStates(
            699,
            method_68177("minecraft:cobblestone_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "cobblestone"))
        );
        putStates(
            700, method_68177("minecraft:brick_slab", field_57481), method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "brick"))
        );
        putStates(
            701,
            method_68177("minecraft:stone_brick_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "stone_brick"))
        );
        putStates(
            702,
            method_68177("minecraft:nether_brick_slab", field_57481),
            method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "nether_brick"))
        );
        putStates(703, method_68178("minecraft:smooth_quartz"), method_68177("minecraft:double_stone_slab", Map.of("seamless", "true", "variant", "quartz")));
        putStates(704, method_68177("minecraft:stone_slab", field_57480), method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "stone")));
        putStates(
            705, method_68177("minecraft:sandstone_slab", field_57480), method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "sandstone"))
        );
        putStates(
            706,
            method_68177("minecraft:petrified_oak_slab", field_57480),
            method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "wood_old"))
        );
        putStates(
            707,
            method_68177("minecraft:cobblestone_slab", field_57480),
            method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "cobblestone"))
        );
        putStates(708, method_68177("minecraft:brick_slab", field_57480), method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "brick")));
        putStates(
            709,
            method_68177("minecraft:stone_brick_slab", field_57480),
            method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "stone_brick"))
        );
        putStates(
            710,
            method_68177("minecraft:nether_brick_slab", field_57480),
            method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "nether_brick"))
        );
        putStates(711, method_68177("minecraft:quartz_slab", field_57480), method_68177("minecraft:stone_slab", Map.of("half", "bottom", "variant", "quartz")));
        putStates(712, method_68177("minecraft:stone_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "stone")));
        putStates(
            713, method_68177("minecraft:sandstone_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "sandstone"))
        );
        putStates(
            714, method_68177("minecraft:petrified_oak_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "wood_old"))
        );
        putStates(
            715, method_68177("minecraft:cobblestone_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "cobblestone"))
        );
        putStates(716, method_68177("minecraft:brick_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "brick")));
        putStates(
            717, method_68177("minecraft:stone_brick_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "stone_brick"))
        );
        putStates(
            718,
            method_68177("minecraft:nether_brick_slab", field_57482),
            method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "nether_brick"))
        );
        putStates(719, method_68177("minecraft:quartz_slab", field_57482), method_68177("minecraft:stone_slab", Map.of("half", "top", "variant", "quartz")));
        putStates(720, method_68178("minecraft:bricks"), method_68178("minecraft:brick_block"));
        putStates(736, method_68177("minecraft:tnt", Map.of("unstable", "false")), method_68177("minecraft:tnt", Map.of("explode", "false")));
        putStates(737, method_68177("minecraft:tnt", Map.of("unstable", "true")), method_68177("minecraft:tnt", Map.of("explode", "true")));
        putStates(752, method_68178("minecraft:bookshelf"), method_68178("minecraft:bookshelf"));
    }

    private static void method_68179() {
        putStates(768, method_68178("minecraft:mossy_cobblestone"), method_68178("minecraft:mossy_cobblestone"));
        putStates(784, method_68178("minecraft:obsidian"), method_68178("minecraft:obsidian"));
        putStates(801, method_68177("minecraft:wall_torch", field_57146), method_68177("minecraft:torch", field_57146));
        putStates(802, method_68177("minecraft:wall_torch", field_57274), method_68177("minecraft:torch", field_57274));
        putStates(803, method_68177("minecraft:wall_torch", field_57192), method_68177("minecraft:torch", field_57192));
        putStates(804, method_68177("minecraft:wall_torch", field_57221), method_68177("minecraft:torch", field_57221));
        putStates(805, method_68178("minecraft:torch"), method_68177("minecraft:torch", field_57215));
        putStates(
            816,
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "0", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            817,
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "1", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            818,
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "2", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            819,
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "3", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            820,
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "4", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            821,
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "5", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            822,
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "6", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            823,
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "7", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            824,
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "8", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            825,
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "9", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            826,
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "10", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            827,
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "11", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            828,
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "12", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            829,
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "13", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            830,
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "14", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            831,
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:fire", Map.of("age", "15", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
    }

    private static void method_68180() {
        putStates(832, method_68178("minecraft:mob_spawner"), method_68178("minecraft:mob_spawner"));
        putStates(
            848,
            method_68177("minecraft:oak_stairs", field_57269),
            method_68177("minecraft:oak_stairs", field_57253),
            method_68177("minecraft:oak_stairs", field_57257),
            method_68177("minecraft:oak_stairs", field_57261),
            method_68177("minecraft:oak_stairs", field_57265),
            method_68177("minecraft:oak_stairs", field_57269)
        );
        putStates(
            849,
            method_68177("minecraft:oak_stairs", field_57324),
            method_68177("minecraft:oak_stairs", field_57256),
            method_68177("minecraft:oak_stairs", field_57260),
            method_68177("minecraft:oak_stairs", field_57264),
            method_68177("minecraft:oak_stairs", field_57268),
            method_68177("minecraft:oak_stairs", field_57324)
        );
        putStates(
            850,
            method_68177("minecraft:oak_stairs", field_57323),
            method_68177("minecraft:oak_stairs", field_57255),
            method_68177("minecraft:oak_stairs", field_57259),
            method_68177("minecraft:oak_stairs", field_57263),
            method_68177("minecraft:oak_stairs", field_57267),
            method_68177("minecraft:oak_stairs", field_57323)
        );
        putStates(
            851,
            method_68177("minecraft:oak_stairs", field_57322),
            method_68177("minecraft:oak_stairs", field_57254),
            method_68177("minecraft:oak_stairs", field_57258),
            method_68177("minecraft:oak_stairs", field_57262),
            method_68177("minecraft:oak_stairs", field_57266),
            method_68177("minecraft:oak_stairs", field_57322)
        );
        putStates(
            852,
            method_68177("minecraft:oak_stairs", field_57298),
            method_68177("minecraft:oak_stairs", field_57334),
            method_68177("minecraft:oak_stairs", field_57338),
            method_68177("minecraft:oak_stairs", field_57342),
            method_68177("minecraft:oak_stairs", field_57346),
            method_68177("minecraft:oak_stairs", field_57298)
        );
        putStates(
            853,
            method_68177("minecraft:oak_stairs", field_57301),
            method_68177("minecraft:oak_stairs", field_57337),
            method_68177("minecraft:oak_stairs", field_57341),
            method_68177("minecraft:oak_stairs", field_57345),
            method_68177("minecraft:oak_stairs", field_57297),
            method_68177("minecraft:oak_stairs", field_57301)
        );
        putStates(
            854,
            method_68177("minecraft:oak_stairs", field_57300),
            method_68177("minecraft:oak_stairs", field_57336),
            method_68177("minecraft:oak_stairs", field_57340),
            method_68177("minecraft:oak_stairs", field_57344),
            method_68177("minecraft:oak_stairs", field_57296),
            method_68177("minecraft:oak_stairs", field_57300)
        );
        putStates(
            855,
            method_68177("minecraft:oak_stairs", field_57299),
            method_68177("minecraft:oak_stairs", field_57335),
            method_68177("minecraft:oak_stairs", field_57339),
            method_68177("minecraft:oak_stairs", field_57343),
            method_68177("minecraft:oak_stairs", field_57347),
            method_68177("minecraft:oak_stairs", field_57299)
        );
        putStates(866, method_68177("minecraft:chest", Map.of("facing", "north", "type", "single")), method_68177("minecraft:chest", field_57221));
        putStates(867, method_68177("minecraft:chest", Map.of("facing", "south", "type", "single")), method_68177("minecraft:chest", field_57192));
        putStates(868, method_68177("minecraft:chest", Map.of("facing", "west", "type", "single")), method_68177("minecraft:chest", field_57274));
        putStates(869, method_68177("minecraft:chest", Map.of("facing", "east", "type", "single")), method_68177("minecraft:chest", field_57146));
        putStates(
            880,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "0", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "0", "south", "up", "west", "up"))
        );
        putStates(
            881,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "1", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "1", "south", "up", "west", "up"))
        );
        putStates(
            882,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "2", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "2", "south", "up", "west", "up"))
        );
        putStates(
            883,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "3", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "3", "south", "up", "west", "up"))
        );
        putStates(
            884,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "4", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "4", "south", "up", "west", "up"))
        );
        putStates(
            885,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "5", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "5", "south", "up", "west", "up"))
        );
        putStates(
            886,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "6", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "6", "south", "up", "west", "up"))
        );
        putStates(
            887,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "7", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "7", "south", "up", "west", "up"))
        );
        putStates(
            888,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "8", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "8", "south", "up", "west", "up"))
        );
        putStates(
            889,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "9", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "9", "south", "up", "west", "up"))
        );
        putStates(
            890,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "10", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "10", "south", "up", "west", "up"))
        );
        putStates(
            891,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "11", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "11", "south", "up", "west", "up"))
        );
        putStates(
            892,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "12", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "12", "south", "up", "west", "up"))
        );
        putStates(
            893,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "13", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "13", "south", "up", "west", "up"))
        );
        putStates(
            894,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "14", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "14", "south", "up", "west", "up"))
        );
        putStates(
            895,
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "none", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "side", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "none", "north", "up", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "none", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "side", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "side", "north", "up", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "none", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "side", "power", "15", "south", "up", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "none", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "none", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "none", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "side", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "side", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "side", "west", "up")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "up", "west", "none")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "up", "west", "side")),
            method_68177("minecraft:redstone_wire", Map.of("east", "up", "north", "up", "power", "15", "south", "up", "west", "up"))
        );
        putStates(896, method_68178("minecraft:diamond_ore"), method_68178("minecraft:diamond_ore"));
        putStates(912, method_68178("minecraft:diamond_block"), method_68178("minecraft:diamond_block"));
        putStates(928, method_68178("minecraft:crafting_table"), method_68178("minecraft:crafting_table"));
        putStates(944, method_68177("minecraft:wheat", field_57490), method_68177("minecraft:wheat", field_57490));
        putStates(945, method_68177("minecraft:wheat", field_57495), method_68177("minecraft:wheat", field_57495));
        putStates(946, method_68177("minecraft:wheat", field_57506), method_68177("minecraft:wheat", field_57506));
        putStates(947, method_68177("minecraft:wheat", field_57116), method_68177("minecraft:wheat", field_57116));
        putStates(948, method_68177("minecraft:wheat", field_57117), method_68177("minecraft:wheat", field_57117));
        putStates(949, method_68177("minecraft:wheat", field_57118), method_68177("minecraft:wheat", field_57118));
        putStates(950, method_68177("minecraft:wheat", field_57119), method_68177("minecraft:wheat", field_57119));
        putStates(951, method_68177("minecraft:wheat", field_57120), method_68177("minecraft:wheat", field_57120));
        putStates(960, method_68177("minecraft:farmland", Map.of("moisture", "0")), method_68177("minecraft:farmland", Map.of("moisture", "0")));
        putStates(961, method_68177("minecraft:farmland", Map.of("moisture", "1")), method_68177("minecraft:farmland", Map.of("moisture", "1")));
        putStates(962, method_68177("minecraft:farmland", Map.of("moisture", "2")), method_68177("minecraft:farmland", Map.of("moisture", "2")));
        putStates(963, method_68177("minecraft:farmland", Map.of("moisture", "3")), method_68177("minecraft:farmland", Map.of("moisture", "3")));
        putStates(964, method_68177("minecraft:farmland", Map.of("moisture", "4")), method_68177("minecraft:farmland", Map.of("moisture", "4")));
        putStates(965, method_68177("minecraft:farmland", Map.of("moisture", "5")), method_68177("minecraft:farmland", Map.of("moisture", "5")));
        putStates(966, method_68177("minecraft:farmland", Map.of("moisture", "6")), method_68177("minecraft:farmland", Map.of("moisture", "6")));
        putStates(967, method_68177("minecraft:farmland", Map.of("moisture", "7")), method_68177("minecraft:farmland", Map.of("moisture", "7")));
        putStates(978, method_68177("minecraft:furnace", Map.of("facing", "north", "lit", "false")), method_68177("minecraft:furnace", field_57221));
        putStates(979, method_68177("minecraft:furnace", Map.of("facing", "south", "lit", "false")), method_68177("minecraft:furnace", field_57192));
        putStates(980, method_68177("minecraft:furnace", Map.of("facing", "west", "lit", "false")), method_68177("minecraft:furnace", field_57274));
        putStates(981, method_68177("minecraft:furnace", Map.of("facing", "east", "lit", "false")), method_68177("minecraft:furnace", field_57146));
        putStates(994, method_68177("minecraft:furnace", Map.of("facing", "north", "lit", "true")), method_68177("minecraft:lit_furnace", field_57221));
        putStates(995, method_68177("minecraft:furnace", Map.of("facing", "south", "lit", "true")), method_68177("minecraft:lit_furnace", field_57192));
        putStates(996, method_68177("minecraft:furnace", Map.of("facing", "west", "lit", "true")), method_68177("minecraft:lit_furnace", field_57274));
        putStates(997, method_68177("minecraft:furnace", Map.of("facing", "east", "lit", "true")), method_68177("minecraft:lit_furnace", field_57146));
        putStates(1008, method_68177("minecraft:sign", field_57452), method_68177("minecraft:standing_sign", field_57452));
        putStates(1009, method_68177("minecraft:sign", field_57401), method_68177("minecraft:standing_sign", field_57401));
        putStates(1010, method_68177("minecraft:sign", field_57408), method_68177("minecraft:standing_sign", field_57408));
        putStates(1011, method_68177("minecraft:sign", field_57409), method_68177("minecraft:standing_sign", field_57409));
        putStates(1012, method_68177("minecraft:sign", field_57410), method_68177("minecraft:standing_sign", field_57410));
        putStates(1013, method_68177("minecraft:sign", field_57411), method_68177("minecraft:standing_sign", field_57411));
        putStates(1014, method_68177("minecraft:sign", field_57412), method_68177("minecraft:standing_sign", field_57412));
        putStates(1015, method_68177("minecraft:sign", field_57413), method_68177("minecraft:standing_sign", field_57413));
        putStates(1016, method_68177("minecraft:sign", field_57414), method_68177("minecraft:standing_sign", field_57414));
        putStates(1017, method_68177("minecraft:sign", field_57415), method_68177("minecraft:standing_sign", field_57415));
        putStates(1018, method_68177("minecraft:sign", field_57402), method_68177("minecraft:standing_sign", field_57402));
        putStates(1019, method_68177("minecraft:sign", field_57403), method_68177("minecraft:standing_sign", field_57403));
        putStates(1020, method_68177("minecraft:sign", field_57404), method_68177("minecraft:standing_sign", field_57404));
        putStates(1021, method_68177("minecraft:sign", field_57405), method_68177("minecraft:standing_sign", field_57405));
        putStates(1022, method_68177("minecraft:sign", field_57406), method_68177("minecraft:standing_sign", field_57406));
        putStates(1023, method_68177("minecraft:sign", field_57407), method_68177("minecraft:standing_sign", field_57407));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 64 and 79 before 1.13.
     */
    private static void putStatesFromBlocks64To79() {
        putStates(
            1024,
            method_68177("minecraft:oak_door", field_57153),
            method_68177("minecraft:wooden_door", field_57151),
            method_68177("minecraft:wooden_door", field_57155),
            method_68177("minecraft:wooden_door", field_57153),
            method_68177("minecraft:wooden_door", field_57157)
        );
        putStates(
            1025,
            method_68177("minecraft:oak_door", field_57199),
            method_68177("minecraft:wooden_door", field_57197),
            method_68177("minecraft:wooden_door", field_57201),
            method_68177("minecraft:wooden_door", field_57199),
            method_68177("minecraft:wooden_door", field_57203)
        );
        putStates(
            1026,
            method_68177("minecraft:oak_door", field_57281),
            method_68177("minecraft:wooden_door", field_57279),
            method_68177("minecraft:wooden_door", field_57283),
            method_68177("minecraft:wooden_door", field_57281),
            method_68177("minecraft:wooden_door", field_57285)
        );
        putStates(
            1027,
            method_68177("minecraft:oak_door", field_57228),
            method_68177("minecraft:wooden_door", field_57226),
            method_68177("minecraft:wooden_door", field_57230),
            method_68177("minecraft:wooden_door", field_57228),
            method_68177("minecraft:wooden_door", field_57232)
        );
        putStates(
            1028,
            method_68177("minecraft:oak_door", field_57161),
            method_68177("minecraft:wooden_door", field_57159),
            method_68177("minecraft:wooden_door", field_57163),
            method_68177("minecraft:wooden_door", field_57161),
            method_68177("minecraft:wooden_door", field_57165)
        );
        putStates(
            1029,
            method_68177("minecraft:oak_door", field_57207),
            method_68177("minecraft:wooden_door", field_57205),
            method_68177("minecraft:wooden_door", field_57209),
            method_68177("minecraft:wooden_door", field_57207),
            method_68177("minecraft:wooden_door", field_57211)
        );
        putStates(
            1030,
            method_68177("minecraft:oak_door", field_57289),
            method_68177("minecraft:wooden_door", field_57287),
            method_68177("minecraft:wooden_door", field_57291),
            method_68177("minecraft:wooden_door", field_57289),
            method_68177("minecraft:wooden_door", field_57293)
        );
        putStates(
            1031,
            method_68177("minecraft:oak_door", field_57236),
            method_68177("minecraft:wooden_door", field_57234),
            method_68177("minecraft:wooden_door", field_57238),
            method_68177("minecraft:wooden_door", field_57236),
            method_68177("minecraft:wooden_door", field_57240)
        );
        putStates(
            1032,
            method_68177("minecraft:oak_door", field_57152),
            method_68177("minecraft:wooden_door", field_57152),
            method_68177("minecraft:wooden_door", field_57160),
            method_68177("minecraft:wooden_door", field_57227),
            method_68177("minecraft:wooden_door", field_57235),
            method_68177("minecraft:wooden_door", field_57198),
            method_68177("minecraft:wooden_door", field_57206),
            method_68177("minecraft:wooden_door", field_57280),
            method_68177("minecraft:wooden_door", field_57288)
        );
        putStates(
            1033,
            method_68177("minecraft:oak_door", field_57154),
            method_68177("minecraft:wooden_door", field_57154),
            method_68177("minecraft:wooden_door", field_57162),
            method_68177("minecraft:wooden_door", field_57229),
            method_68177("minecraft:wooden_door", field_57237),
            method_68177("minecraft:wooden_door", field_57200),
            method_68177("minecraft:wooden_door", field_57208),
            method_68177("minecraft:wooden_door", field_57282),
            method_68177("minecraft:wooden_door", field_57290)
        );
        putStates(
            1034,
            method_68177("minecraft:oak_door", field_57156),
            method_68177("minecraft:wooden_door", field_57156),
            method_68177("minecraft:wooden_door", field_57164),
            method_68177("minecraft:wooden_door", field_57231),
            method_68177("minecraft:wooden_door", field_57239),
            method_68177("minecraft:wooden_door", field_57202),
            method_68177("minecraft:wooden_door", field_57210),
            method_68177("minecraft:wooden_door", field_57284),
            method_68177("minecraft:wooden_door", field_57292)
        );
        putStates(
            1035,
            method_68177("minecraft:oak_door", field_57158),
            method_68177("minecraft:wooden_door", field_57158),
            method_68177("minecraft:wooden_door", field_57218),
            method_68177("minecraft:wooden_door", field_57233),
            method_68177("minecraft:wooden_door", field_57241),
            method_68177("minecraft:wooden_door", field_57204),
            method_68177("minecraft:wooden_door", field_57212),
            method_68177("minecraft:wooden_door", field_57286),
            method_68177("minecraft:wooden_door", field_57294)
        );
        putStates(1036, method_68177("minecraft:oak_door", field_57160));
        putStates(1037, method_68177("minecraft:oak_door", field_57206));
        putStates(1038, method_68177("minecraft:oak_door", field_57288));
        putStates(1039, method_68177("minecraft:oak_door", field_57235));
        putStates(1042, method_68177("minecraft:ladder", field_57221), method_68177("minecraft:ladder", field_57221));
        putStates(1043, method_68177("minecraft:ladder", field_57192), method_68177("minecraft:ladder", field_57192));
        putStates(1044, method_68177("minecraft:ladder", field_57274), method_68177("minecraft:ladder", field_57274));
        putStates(1045, method_68177("minecraft:ladder", field_57146), method_68177("minecraft:ladder", field_57146));
        putStates(1056, method_68177("minecraft:rail", Map.of("shape", "north_south")), method_68177("minecraft:rail", Map.of("shape", "north_south")));
        putStates(1057, method_68177("minecraft:rail", Map.of("shape", "east_west")), method_68177("minecraft:rail", Map.of("shape", "east_west")));
        putStates(1058, method_68177("minecraft:rail", Map.of("shape", "ascending_east")), method_68177("minecraft:rail", Map.of("shape", "ascending_east")));
        putStates(1059, method_68177("minecraft:rail", Map.of("shape", "ascending_west")), method_68177("minecraft:rail", Map.of("shape", "ascending_west")));
        putStates(1060, method_68177("minecraft:rail", Map.of("shape", "ascending_north")), method_68177("minecraft:rail", Map.of("shape", "ascending_north")));
        putStates(1061, method_68177("minecraft:rail", Map.of("shape", "ascending_south")), method_68177("minecraft:rail", Map.of("shape", "ascending_south")));
        putStates(1062, method_68177("minecraft:rail", Map.of("shape", "south_east")), method_68177("minecraft:rail", Map.of("shape", "south_east")));
        putStates(1063, method_68177("minecraft:rail", Map.of("shape", "south_west")), method_68177("minecraft:rail", Map.of("shape", "south_west")));
        putStates(1064, method_68177("minecraft:rail", Map.of("shape", "north_west")), method_68177("minecraft:rail", Map.of("shape", "north_west")));
        putStates(1065, method_68177("minecraft:rail", Map.of("shape", "north_east")), method_68177("minecraft:rail", Map.of("shape", "north_east")));
        putStates(
            1072,
            method_68177("minecraft:cobblestone_stairs", field_57269),
            method_68177("minecraft:stone_stairs", field_57253),
            method_68177("minecraft:stone_stairs", field_57257),
            method_68177("minecraft:stone_stairs", field_57261),
            method_68177("minecraft:stone_stairs", field_57265),
            method_68177("minecraft:stone_stairs", field_57269)
        );
        putStates(
            1073,
            method_68177("minecraft:cobblestone_stairs", field_57324),
            method_68177("minecraft:stone_stairs", field_57256),
            method_68177("minecraft:stone_stairs", field_57260),
            method_68177("minecraft:stone_stairs", field_57264),
            method_68177("minecraft:stone_stairs", field_57268),
            method_68177("minecraft:stone_stairs", field_57324)
        );
        putStates(
            1074,
            method_68177("minecraft:cobblestone_stairs", field_57323),
            method_68177("minecraft:stone_stairs", field_57255),
            method_68177("minecraft:stone_stairs", field_57259),
            method_68177("minecraft:stone_stairs", field_57263),
            method_68177("minecraft:stone_stairs", field_57267),
            method_68177("minecraft:stone_stairs", field_57323)
        );
        putStates(
            1075,
            method_68177("minecraft:cobblestone_stairs", field_57322),
            method_68177("minecraft:stone_stairs", field_57254),
            method_68177("minecraft:stone_stairs", field_57258),
            method_68177("minecraft:stone_stairs", field_57262),
            method_68177("minecraft:stone_stairs", field_57266),
            method_68177("minecraft:stone_stairs", field_57322)
        );
        putStates(
            1076,
            method_68177("minecraft:cobblestone_stairs", field_57298),
            method_68177("minecraft:stone_stairs", field_57334),
            method_68177("minecraft:stone_stairs", field_57338),
            method_68177("minecraft:stone_stairs", field_57342),
            method_68177("minecraft:stone_stairs", field_57346),
            method_68177("minecraft:stone_stairs", field_57298)
        );
        putStates(
            1077,
            method_68177("minecraft:cobblestone_stairs", field_57301),
            method_68177("minecraft:stone_stairs", field_57337),
            method_68177("minecraft:stone_stairs", field_57341),
            method_68177("minecraft:stone_stairs", field_57345),
            method_68177("minecraft:stone_stairs", field_57297),
            method_68177("minecraft:stone_stairs", field_57301)
        );
        putStates(
            1078,
            method_68177("minecraft:cobblestone_stairs", field_57300),
            method_68177("minecraft:stone_stairs", field_57336),
            method_68177("minecraft:stone_stairs", field_57340),
            method_68177("minecraft:stone_stairs", field_57344),
            method_68177("minecraft:stone_stairs", field_57296),
            method_68177("minecraft:stone_stairs", field_57300)
        );
        putStates(
            1079,
            method_68177("minecraft:cobblestone_stairs", field_57299),
            method_68177("minecraft:stone_stairs", field_57335),
            method_68177("minecraft:stone_stairs", field_57339),
            method_68177("minecraft:stone_stairs", field_57343),
            method_68177("minecraft:stone_stairs", field_57347),
            method_68177("minecraft:stone_stairs", field_57299)
        );
        putStates(1090, method_68177("minecraft:wall_sign", field_57221), method_68177("minecraft:wall_sign", field_57221));
        putStates(1091, method_68177("minecraft:wall_sign", field_57192), method_68177("minecraft:wall_sign", field_57192));
        putStates(1092, method_68177("minecraft:wall_sign", field_57274), method_68177("minecraft:wall_sign", field_57274));
        putStates(1093, method_68177("minecraft:wall_sign", field_57146), method_68177("minecraft:wall_sign", field_57146));
        putStates(
            1104,
            method_68177("minecraft:lever", Map.of("face", "ceiling", "facing", "west", "powered", "false")),
            method_68177("minecraft:lever", Map.of("facing", "down_x", "powered", "false"))
        );
        putStates(1105, method_68177("minecraft:lever", field_57183), method_68177("minecraft:lever", field_57219));
        putStates(1106, method_68177("minecraft:lever", field_57186), method_68177("minecraft:lever", field_57295));
        putStates(1107, method_68177("minecraft:lever", field_57185), method_68177("minecraft:lever", field_57213));
        putStates(1108, method_68177("minecraft:lever", field_57184), method_68177("minecraft:lever", field_57242));
        putStates(1109, method_68177("minecraft:lever", field_57181), method_68177("minecraft:lever", Map.of("facing", "up_z", "powered", "false")));
        putStates(
            1110,
            method_68177("minecraft:lever", Map.of("face", "floor", "facing", "west", "powered", "false")),
            method_68177("minecraft:lever", Map.of("facing", "up_x", "powered", "false"))
        );
        putStates(1111, method_68177("minecraft:lever", field_57179), method_68177("minecraft:lever", Map.of("facing", "down_z", "powered", "false")));
        putStates(
            1112,
            method_68177("minecraft:lever", Map.of("face", "ceiling", "facing", "west", "powered", "true")),
            method_68177("minecraft:lever", Map.of("facing", "down_x", "powered", "true"))
        );
        putStates(1113, method_68177("minecraft:lever", field_57187), method_68177("minecraft:lever", field_57220));
        putStates(1114, method_68177("minecraft:lever", field_57190), method_68177("minecraft:lever", field_57244));
        putStates(1115, method_68177("minecraft:lever", field_57189), method_68177("minecraft:lever", field_57214));
        putStates(1116, method_68177("minecraft:lever", field_57188), method_68177("minecraft:lever", field_57243));
        putStates(1117, method_68177("minecraft:lever", field_57182), method_68177("minecraft:lever", Map.of("facing", "up_z", "powered", "true")));
        putStates(
            1118,
            method_68177("minecraft:lever", Map.of("face", "floor", "facing", "west", "powered", "true")),
            method_68177("minecraft:lever", Map.of("facing", "up_x", "powered", "true"))
        );
        putStates(1119, method_68177("minecraft:lever", field_57180), method_68177("minecraft:lever", Map.of("facing", "down_z", "powered", "true")));
        putStates(1120, method_68177("minecraft:stone_pressure_plate", field_57385), method_68177("minecraft:stone_pressure_plate", field_57385));
        putStates(1121, method_68177("minecraft:stone_pressure_plate", field_57358), method_68177("minecraft:stone_pressure_plate", field_57358));
        putStates(
            1136,
            method_68177("minecraft:iron_door", field_57153),
            method_68177("minecraft:iron_door", field_57151),
            method_68177("minecraft:iron_door", field_57155),
            method_68177("minecraft:iron_door", field_57153),
            method_68177("minecraft:iron_door", field_57157)
        );
        putStates(
            1137,
            method_68177("minecraft:iron_door", field_57199),
            method_68177("minecraft:iron_door", field_57197),
            method_68177("minecraft:iron_door", field_57201),
            method_68177("minecraft:iron_door", field_57199),
            method_68177("minecraft:iron_door", field_57203)
        );
        putStates(
            1138,
            method_68177("minecraft:iron_door", field_57281),
            method_68177("minecraft:iron_door", field_57279),
            method_68177("minecraft:iron_door", field_57283),
            method_68177("minecraft:iron_door", field_57281),
            method_68177("minecraft:iron_door", field_57285)
        );
        putStates(
            1139,
            method_68177("minecraft:iron_door", field_57228),
            method_68177("minecraft:iron_door", field_57226),
            method_68177("minecraft:iron_door", field_57230),
            method_68177("minecraft:iron_door", field_57228),
            method_68177("minecraft:iron_door", field_57232)
        );
        putStates(
            1140,
            method_68177("minecraft:iron_door", field_57161),
            method_68177("minecraft:iron_door", field_57159),
            method_68177("minecraft:iron_door", field_57163),
            method_68177("minecraft:iron_door", field_57161),
            method_68177("minecraft:iron_door", field_57165)
        );
        putStates(
            1141,
            method_68177("minecraft:iron_door", field_57207),
            method_68177("minecraft:iron_door", field_57205),
            method_68177("minecraft:iron_door", field_57209),
            method_68177("minecraft:iron_door", field_57207),
            method_68177("minecraft:iron_door", field_57211)
        );
        putStates(
            1142,
            method_68177("minecraft:iron_door", field_57289),
            method_68177("minecraft:iron_door", field_57287),
            method_68177("minecraft:iron_door", field_57291),
            method_68177("minecraft:iron_door", field_57289),
            method_68177("minecraft:iron_door", field_57293)
        );
        putStates(
            1143,
            method_68177("minecraft:iron_door", field_57236),
            method_68177("minecraft:iron_door", field_57234),
            method_68177("minecraft:iron_door", field_57238),
            method_68177("minecraft:iron_door", field_57236),
            method_68177("minecraft:iron_door", field_57240)
        );
        putStates(
            1144,
            method_68177("minecraft:iron_door", field_57152),
            method_68177("minecraft:iron_door", field_57152),
            method_68177("minecraft:iron_door", field_57160),
            method_68177("minecraft:iron_door", field_57227),
            method_68177("minecraft:iron_door", field_57235),
            method_68177("minecraft:iron_door", field_57198),
            method_68177("minecraft:iron_door", field_57206),
            method_68177("minecraft:iron_door", field_57280),
            method_68177("minecraft:iron_door", field_57288)
        );
        putStates(
            1145,
            method_68177("minecraft:iron_door", field_57154),
            method_68177("minecraft:iron_door", field_57154),
            method_68177("minecraft:iron_door", field_57162),
            method_68177("minecraft:iron_door", field_57229),
            method_68177("minecraft:iron_door", field_57237),
            method_68177("minecraft:iron_door", field_57200),
            method_68177("minecraft:iron_door", field_57208),
            method_68177("minecraft:iron_door", field_57282),
            method_68177("minecraft:iron_door", field_57290)
        );
        putStates(
            1146,
            method_68177("minecraft:iron_door", field_57156),
            method_68177("minecraft:iron_door", field_57156),
            method_68177("minecraft:iron_door", field_57164),
            method_68177("minecraft:iron_door", field_57231),
            method_68177("minecraft:iron_door", field_57239),
            method_68177("minecraft:iron_door", field_57202),
            method_68177("minecraft:iron_door", field_57210),
            method_68177("minecraft:iron_door", field_57284),
            method_68177("minecraft:iron_door", field_57292)
        );
        putStates(
            1147,
            method_68177("minecraft:iron_door", field_57158),
            method_68177("minecraft:iron_door", field_57158),
            method_68177("minecraft:iron_door", field_57218),
            method_68177("minecraft:iron_door", field_57233),
            method_68177("minecraft:iron_door", field_57241),
            method_68177("minecraft:iron_door", field_57204),
            method_68177("minecraft:iron_door", field_57212),
            method_68177("minecraft:iron_door", field_57286),
            method_68177("minecraft:iron_door", field_57294)
        );
        putStates(1148, method_68177("minecraft:iron_door", field_57160));
        putStates(1149, method_68177("minecraft:iron_door", field_57206));
        putStates(1150, method_68177("minecraft:iron_door", field_57288));
        putStates(1151, method_68177("minecraft:iron_door", field_57235));
        putStates(1152, method_68177("minecraft:oak_pressure_plate", field_57385), method_68177("minecraft:wooden_pressure_plate", field_57385));
        putStates(1153, method_68177("minecraft:oak_pressure_plate", field_57358), method_68177("minecraft:wooden_pressure_plate", field_57358));
        putStates(1168, method_68177("minecraft:redstone_ore", field_57319), method_68178("minecraft:redstone_ore"));
        putStates(1184, method_68177("minecraft:redstone_ore", field_57320), method_68178("minecraft:lit_redstone_ore"));
        putStates(
            1201,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "east", "lit", "false")),
            method_68177("minecraft:unlit_redstone_torch", field_57146)
        );
        putStates(
            1202,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "west", "lit", "false")),
            method_68177("minecraft:unlit_redstone_torch", field_57274)
        );
        putStates(
            1203,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "south", "lit", "false")),
            method_68177("minecraft:unlit_redstone_torch", field_57192)
        );
        putStates(
            1204,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "north", "lit", "false")),
            method_68177("minecraft:unlit_redstone_torch", field_57221)
        );
        putStates(1205, method_68177("minecraft:redstone_torch", field_57319), method_68177("minecraft:unlit_redstone_torch", field_57215));
        putStates(
            1217, method_68177("minecraft:redstone_wall_torch", Map.of("facing", "east", "lit", "true")), method_68177("minecraft:redstone_torch", field_57146)
        );
        putStates(
            1218, method_68177("minecraft:redstone_wall_torch", Map.of("facing", "west", "lit", "true")), method_68177("minecraft:redstone_torch", field_57274)
        );
        putStates(
            1219,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "south", "lit", "true")),
            method_68177("minecraft:redstone_torch", field_57192)
        );
        putStates(
            1220,
            method_68177("minecraft:redstone_wall_torch", Map.of("facing", "north", "lit", "true")),
            method_68177("minecraft:redstone_torch", field_57221)
        );
        putStates(1221, method_68177("minecraft:redstone_torch", field_57320), method_68177("minecraft:redstone_torch", field_57215));
        putStates(1232, method_68177("minecraft:stone_button", field_57179), method_68177("minecraft:stone_button", field_57144));
        putStates(1233, method_68177("minecraft:stone_button", field_57183), method_68177("minecraft:stone_button", field_57219));
        putStates(1234, method_68177("minecraft:stone_button", field_57186), method_68177("minecraft:stone_button", field_57295));
        putStates(1235, method_68177("minecraft:stone_button", field_57185), method_68177("minecraft:stone_button", field_57213));
        putStates(1236, method_68177("minecraft:stone_button", field_57184), method_68177("minecraft:stone_button", field_57242));
        putStates(1237, method_68177("minecraft:stone_button", field_57181), method_68177("minecraft:stone_button", field_57272));
        putStates(1240, method_68177("minecraft:stone_button", field_57180), method_68177("minecraft:stone_button", field_57145));
        putStates(1241, method_68177("minecraft:stone_button", field_57187), method_68177("minecraft:stone_button", field_57220));
        putStates(1242, method_68177("minecraft:stone_button", field_57190), method_68177("minecraft:stone_button", field_57244));
        putStates(1243, method_68177("minecraft:stone_button", field_57189), method_68177("minecraft:stone_button", field_57214));
        putStates(1244, method_68177("minecraft:stone_button", field_57188), method_68177("minecraft:stone_button", field_57243));
        putStates(1245, method_68177("minecraft:stone_button", field_57182), method_68177("minecraft:stone_button", field_57273));
        putStates(1248, method_68177("minecraft:snow", Map.of("layers", "1")), method_68177("minecraft:snow_layer", Map.of("layers", "1")));
        putStates(1249, method_68177("minecraft:snow", Map.of("layers", "2")), method_68177("minecraft:snow_layer", Map.of("layers", "2")));
        putStates(1250, method_68177("minecraft:snow", Map.of("layers", "3")), method_68177("minecraft:snow_layer", Map.of("layers", "3")));
        putStates(1251, method_68177("minecraft:snow", Map.of("layers", "4")), method_68177("minecraft:snow_layer", Map.of("layers", "4")));
        putStates(1252, method_68177("minecraft:snow", Map.of("layers", "5")), method_68177("minecraft:snow_layer", Map.of("layers", "5")));
        putStates(1253, method_68177("minecraft:snow", Map.of("layers", "6")), method_68177("minecraft:snow_layer", Map.of("layers", "6")));
        putStates(1254, method_68177("minecraft:snow", Map.of("layers", "7")), method_68177("minecraft:snow_layer", Map.of("layers", "7")));
        putStates(1255, method_68177("minecraft:snow", Map.of("layers", "8")), method_68177("minecraft:snow_layer", Map.of("layers", "8")));
        putStates(1264, method_68178("minecraft:ice"), method_68178("minecraft:ice"));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 80 and 95 before 1.13.
     */
    private static void putStatesFromBlocks80To95() {
        putStates(1280, method_68178("minecraft:snow_block"), method_68178("minecraft:snow"));
        putStates(1296, method_68177("minecraft:cactus", field_57490), method_68177("minecraft:cactus", field_57490));
        putStates(1297, method_68177("minecraft:cactus", field_57495), method_68177("minecraft:cactus", field_57495));
        putStates(1298, method_68177("minecraft:cactus", field_57506), method_68177("minecraft:cactus", field_57506));
        putStates(1299, method_68177("minecraft:cactus", field_57116), method_68177("minecraft:cactus", field_57116));
        putStates(1300, method_68177("minecraft:cactus", field_57117), method_68177("minecraft:cactus", field_57117));
        putStates(1301, method_68177("minecraft:cactus", field_57118), method_68177("minecraft:cactus", field_57118));
        putStates(1302, method_68177("minecraft:cactus", field_57119), method_68177("minecraft:cactus", field_57119));
        putStates(1303, method_68177("minecraft:cactus", field_57120), method_68177("minecraft:cactus", field_57120));
        putStates(1304, method_68177("minecraft:cactus", field_57121), method_68177("minecraft:cactus", field_57121));
        putStates(1305, method_68177("minecraft:cactus", field_57122), method_68177("minecraft:cactus", field_57122));
        putStates(1306, method_68177("minecraft:cactus", field_57496), method_68177("minecraft:cactus", field_57496));
        putStates(1307, method_68177("minecraft:cactus", field_57497), method_68177("minecraft:cactus", field_57497));
        putStates(1308, method_68177("minecraft:cactus", field_57498), method_68177("minecraft:cactus", field_57498));
        putStates(1309, method_68177("minecraft:cactus", field_57499), method_68177("minecraft:cactus", field_57499));
        putStates(1310, method_68177("minecraft:cactus", field_57500), method_68177("minecraft:cactus", field_57500));
        putStates(1311, method_68177("minecraft:cactus", field_57501), method_68177("minecraft:cactus", field_57501));
        putStates(1312, method_68178("minecraft:clay"), method_68178("minecraft:clay"));
        putStates(1328, method_68177("minecraft:sugar_cane", field_57490), method_68177("minecraft:reeds", field_57490));
        putStates(1329, method_68177("minecraft:sugar_cane", field_57495), method_68177("minecraft:reeds", field_57495));
        putStates(1330, method_68177("minecraft:sugar_cane", field_57506), method_68177("minecraft:reeds", field_57506));
        putStates(1331, method_68177("minecraft:sugar_cane", field_57116), method_68177("minecraft:reeds", field_57116));
        putStates(1332, method_68177("minecraft:sugar_cane", field_57117), method_68177("minecraft:reeds", field_57117));
        putStates(1333, method_68177("minecraft:sugar_cane", field_57118), method_68177("minecraft:reeds", field_57118));
        putStates(1334, method_68177("minecraft:sugar_cane", field_57119), method_68177("minecraft:reeds", field_57119));
        putStates(1335, method_68177("minecraft:sugar_cane", field_57120), method_68177("minecraft:reeds", field_57120));
        putStates(1336, method_68177("minecraft:sugar_cane", field_57121), method_68177("minecraft:reeds", field_57121));
        putStates(1337, method_68177("minecraft:sugar_cane", field_57122), method_68177("minecraft:reeds", field_57122));
        putStates(1338, method_68177("minecraft:sugar_cane", field_57496), method_68177("minecraft:reeds", field_57496));
        putStates(1339, method_68177("minecraft:sugar_cane", field_57497), method_68177("minecraft:reeds", field_57497));
        putStates(1340, method_68177("minecraft:sugar_cane", field_57498), method_68177("minecraft:reeds", field_57498));
        putStates(1341, method_68177("minecraft:sugar_cane", field_57499), method_68177("minecraft:reeds", field_57499));
        putStates(1342, method_68177("minecraft:sugar_cane", field_57500), method_68177("minecraft:reeds", field_57500));
        putStates(1343, method_68177("minecraft:sugar_cane", field_57501), method_68177("minecraft:reeds", field_57501));
        putStates(1344, method_68177("minecraft:jukebox", Map.of("has_record", "false")), method_68177("minecraft:jukebox", Map.of("has_record", "false")));
        putStates(1345, method_68177("minecraft:jukebox", Map.of("has_record", "true")), method_68177("minecraft:jukebox", Map.of("has_record", "true")));
        putStates(
            1360,
            method_68177("minecraft:oak_fence", field_57484),
            method_68177("minecraft:fence", field_57484),
            method_68177("minecraft:fence", field_57456),
            method_68177("minecraft:fence", field_57486),
            method_68177("minecraft:fence", field_57458),
            method_68177("minecraft:fence", field_57488),
            method_68177("minecraft:fence", field_57460),
            method_68177("minecraft:fence", field_57454),
            method_68177("minecraft:fence", field_57462),
            method_68177("minecraft:fence", field_57485),
            method_68177("minecraft:fence", field_57457),
            method_68177("minecraft:fence", field_57487),
            method_68177("minecraft:fence", field_57459),
            method_68177("minecraft:fence", field_57489),
            method_68177("minecraft:fence", field_57461),
            method_68177("minecraft:fence", field_57455),
            method_68177("minecraft:fence", field_57463)
        );
        putStates(1376, method_68177("minecraft:carved_pumpkin", field_57192), method_68177("minecraft:pumpkin", field_57192));
        putStates(1377, method_68177("minecraft:carved_pumpkin", field_57274), method_68177("minecraft:pumpkin", field_57274));
        putStates(1378, method_68177("minecraft:carved_pumpkin", field_57221), method_68177("minecraft:pumpkin", field_57221));
        putStates(1379, method_68177("minecraft:carved_pumpkin", field_57146), method_68177("minecraft:pumpkin", field_57146));
        putStates(1392, method_68178("minecraft:netherrack"), method_68178("minecraft:netherrack"));
        putStates(1408, method_68178("minecraft:soul_sand"), method_68178("minecraft:soul_sand"));
        putStates(1424, method_68178("minecraft:glowstone"), method_68178("minecraft:glowstone"));
        putStates(1441, method_68177("minecraft:portal", field_57123), method_68177("minecraft:portal", field_57123));
        putStates(1442, method_68177("minecraft:portal", field_57125), method_68177("minecraft:portal", field_57125));
        putStates(1456, method_68177("minecraft:jack_o_lantern", field_57192), method_68177("minecraft:lit_pumpkin", field_57192));
        putStates(1457, method_68177("minecraft:jack_o_lantern", field_57274), method_68177("minecraft:lit_pumpkin", field_57274));
        putStates(1458, method_68177("minecraft:jack_o_lantern", field_57221), method_68177("minecraft:lit_pumpkin", field_57221));
        putStates(1459, method_68177("minecraft:jack_o_lantern", field_57146), method_68177("minecraft:lit_pumpkin", field_57146));
        putStates(1472, method_68177("minecraft:cake", Map.of("bites", "0")), method_68177("minecraft:cake", Map.of("bites", "0")));
        putStates(1473, method_68177("minecraft:cake", Map.of("bites", "1")), method_68177("minecraft:cake", Map.of("bites", "1")));
        putStates(1474, method_68177("minecraft:cake", Map.of("bites", "2")), method_68177("minecraft:cake", Map.of("bites", "2")));
        putStates(1475, method_68177("minecraft:cake", Map.of("bites", "3")), method_68177("minecraft:cake", Map.of("bites", "3")));
        putStates(1476, method_68177("minecraft:cake", Map.of("bites", "4")), method_68177("minecraft:cake", Map.of("bites", "4")));
        putStates(1477, method_68177("minecraft:cake", Map.of("bites", "5")), method_68177("minecraft:cake", Map.of("bites", "5")));
        putStates(1478, method_68177("minecraft:cake", Map.of("bites", "6")), method_68177("minecraft:cake", Map.of("bites", "6")));
        putStates(
            1488,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "south", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "south", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "south", "locked", "true"))
        );
        putStates(
            1489,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "west", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "west", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "west", "locked", "true"))
        );
        putStates(
            1490,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "north", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "north", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "north", "locked", "true"))
        );
        putStates(
            1491,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "east", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "east", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "1", "facing", "east", "locked", "true"))
        );
        putStates(
            1492,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "south", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "south", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "south", "locked", "true"))
        );
        putStates(
            1493,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "west", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "west", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "west", "locked", "true"))
        );
        putStates(
            1494,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "north", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "north", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "north", "locked", "true"))
        );
        putStates(
            1495,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "east", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "east", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "2", "facing", "east", "locked", "true"))
        );
        putStates(
            1496,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "south", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "south", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "south", "locked", "true"))
        );
        putStates(
            1497,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "west", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "west", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "west", "locked", "true"))
        );
        putStates(
            1498,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "north", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "north", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "north", "locked", "true"))
        );
        putStates(
            1499,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "east", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "east", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "3", "facing", "east", "locked", "true"))
        );
        putStates(
            1500,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "south", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "south", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "south", "locked", "true"))
        );
        putStates(
            1501,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "west", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "west", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "west", "locked", "true"))
        );
        putStates(
            1502,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "north", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "north", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "north", "locked", "true"))
        );
        putStates(
            1503,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "east", "locked", "false", "powered", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "east", "locked", "false")),
            method_68177("minecraft:unpowered_repeater", Map.of("delay", "4", "facing", "east", "locked", "true"))
        );
        putStates(
            1504,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "south", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "south", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "south", "locked", "true"))
        );
        putStates(
            1505,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "west", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "west", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "west", "locked", "true"))
        );
        putStates(
            1506,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "north", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "north", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "north", "locked", "true"))
        );
        putStates(
            1507,
            method_68177("minecraft:repeater", Map.of("delay", "1", "facing", "east", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "east", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "1", "facing", "east", "locked", "true"))
        );
        putStates(
            1508,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "south", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "south", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "south", "locked", "true"))
        );
        putStates(
            1509,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "west", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "west", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "west", "locked", "true"))
        );
        putStates(
            1510,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "north", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "north", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "north", "locked", "true"))
        );
        putStates(
            1511,
            method_68177("minecraft:repeater", Map.of("delay", "2", "facing", "east", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "east", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "2", "facing", "east", "locked", "true"))
        );
        putStates(
            1512,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "south", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "south", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "south", "locked", "true"))
        );
        putStates(
            1513,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "west", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "west", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "west", "locked", "true"))
        );
        putStates(
            1514,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "north", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "north", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "north", "locked", "true"))
        );
        putStates(
            1515,
            method_68177("minecraft:repeater", Map.of("delay", "3", "facing", "east", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "east", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "3", "facing", "east", "locked", "true"))
        );
        putStates(
            1516,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "south", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "south", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "south", "locked", "true"))
        );
        putStates(
            1517,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "west", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "west", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "west", "locked", "true"))
        );
        putStates(
            1518,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "north", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "north", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "north", "locked", "true"))
        );
        putStates(
            1519,
            method_68177("minecraft:repeater", Map.of("delay", "4", "facing", "east", "locked", "false", "powered", "true")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "east", "locked", "false")),
            method_68177("minecraft:powered_repeater", Map.of("delay", "4", "facing", "east", "locked", "true"))
        );
        putStates(1520, method_68178("minecraft:white_stained_glass"), method_68177("minecraft:stained_glass", field_57170));
        putStates(1521, method_68178("minecraft:orange_stained_glass"), method_68177("minecraft:stained_glass", field_57139));
        putStates(1522, method_68178("minecraft:magenta_stained_glass"), method_68177("minecraft:stained_glass", field_57138));
        putStates(1523, method_68178("minecraft:light_blue_stained_glass"), method_68177("minecraft:stained_glass", field_57136));
        putStates(1524, method_68178("minecraft:yellow_stained_glass"), method_68177("minecraft:stained_glass", field_57171));
        putStates(1525, method_68178("minecraft:lime_stained_glass"), method_68177("minecraft:stained_glass", field_57137));
        putStates(1526, method_68178("minecraft:pink_stained_glass"), method_68177("minecraft:stained_glass", field_57166));
        putStates(1527, method_68178("minecraft:gray_stained_glass"), method_68177("minecraft:stained_glass", field_57134));
        putStates(1528, method_68178("minecraft:light_gray_stained_glass"), method_68177("minecraft:stained_glass", field_57169));
        putStates(1529, method_68178("minecraft:cyan_stained_glass"), method_68177("minecraft:stained_glass", field_57133));
        putStates(1530, method_68178("minecraft:purple_stained_glass"), method_68177("minecraft:stained_glass", field_57167));
        putStates(1531, method_68178("minecraft:blue_stained_glass"), method_68177("minecraft:stained_glass", field_57131));
        putStates(1532, method_68178("minecraft:brown_stained_glass"), method_68177("minecraft:stained_glass", field_57132));
        putStates(1533, method_68178("minecraft:green_stained_glass"), method_68177("minecraft:stained_glass", field_57135));
        putStates(1534, method_68178("minecraft:red_stained_glass"), method_68177("minecraft:stained_glass", field_57168));
        putStates(1535, method_68178("minecraft:black_stained_glass"), method_68177("minecraft:stained_glass", field_57130));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 96 and 111 before 1.13.
     */
    private static void putStatesFromBlocks96To111() {
        putStates(1536, method_68177("minecraft:oak_trapdoor", field_57246), method_68177("minecraft:trapdoor", field_57246));
        putStates(1537, method_68177("minecraft:oak_trapdoor", field_57247), method_68177("minecraft:trapdoor", field_57247));
        putStates(1538, method_68177("minecraft:oak_trapdoor", field_57248), method_68177("minecraft:trapdoor", field_57248));
        putStates(1539, method_68177("minecraft:oak_trapdoor", field_57245), method_68177("minecraft:trapdoor", field_57245));
        putStates(1540, method_68177("minecraft:oak_trapdoor", field_57250), method_68177("minecraft:trapdoor", field_57250));
        putStates(1541, method_68177("minecraft:oak_trapdoor", field_57251), method_68177("minecraft:trapdoor", field_57251));
        putStates(1542, method_68177("minecraft:oak_trapdoor", field_57252), method_68177("minecraft:trapdoor", field_57252));
        putStates(1543, method_68177("minecraft:oak_trapdoor", field_57249), method_68177("minecraft:trapdoor", field_57249));
        putStates(1544, method_68177("minecraft:oak_trapdoor", field_57327), method_68177("minecraft:trapdoor", field_57327));
        putStates(1545, method_68177("minecraft:oak_trapdoor", field_57328), method_68177("minecraft:trapdoor", field_57328));
        putStates(1546, method_68177("minecraft:oak_trapdoor", field_57329), method_68177("minecraft:trapdoor", field_57329));
        putStates(1547, method_68177("minecraft:oak_trapdoor", field_57326), method_68177("minecraft:trapdoor", field_57326));
        putStates(1548, method_68177("minecraft:oak_trapdoor", field_57331), method_68177("minecraft:trapdoor", field_57331));
        putStates(1549, method_68177("minecraft:oak_trapdoor", field_57332), method_68177("minecraft:trapdoor", field_57332));
        putStates(1550, method_68177("minecraft:oak_trapdoor", field_57333), method_68177("minecraft:trapdoor", field_57333));
        putStates(1551, method_68177("minecraft:oak_trapdoor", field_57330), method_68177("minecraft:trapdoor", field_57330));
        putStates(1552, method_68178("minecraft:infested_stone"), method_68177("minecraft:monster_egg", Map.of("variant", "stone")));
        putStates(1553, method_68178("minecraft:infested_cobblestone"), method_68177("minecraft:monster_egg", Map.of("variant", "cobblestone")));
        putStates(1554, method_68178("minecraft:infested_stone_bricks"), method_68177("minecraft:monster_egg", Map.of("variant", "stone_brick")));
        putStates(1555, method_68178("minecraft:infested_mossy_stone_bricks"), method_68177("minecraft:monster_egg", Map.of("variant", "mossy_brick")));
        putStates(1556, method_68178("minecraft:infested_cracked_stone_bricks"), method_68177("minecraft:monster_egg", Map.of("variant", "cracked_brick")));
        putStates(1557, method_68178("minecraft:infested_chiseled_stone_bricks"), method_68177("minecraft:monster_egg", Map.of("variant", "chiseled_brick")));
        putStates(1568, method_68178("minecraft:stone_bricks"), method_68177("minecraft:stonebrick", Map.of("variant", "stonebrick")));
        putStates(1569, method_68178("minecraft:mossy_stone_bricks"), method_68177("minecraft:stonebrick", Map.of("variant", "mossy_stonebrick")));
        putStates(1570, method_68178("minecraft:cracked_stone_bricks"), method_68177("minecraft:stonebrick", Map.of("variant", "cracked_stonebrick")));
        putStates(1571, method_68178("minecraft:chiseled_stone_bricks"), method_68177("minecraft:stonebrick", Map.of("variant", "chiseled_stonebrick")));
        putStates(
            1584, method_68177("minecraft:brown_mushroom_block", field_57321), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "all_inside"))
        );
        putStates(
            1585, method_68177("minecraft:brown_mushroom_block", field_57381), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "north_west"))
        );
        putStates(1586, method_68177("minecraft:brown_mushroom_block", field_57380), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "north")));
        putStates(
            1587, method_68177("minecraft:brown_mushroom_block", field_57383), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "north_east"))
        );
        putStates(1588, method_68177("minecraft:brown_mushroom_block", field_57376), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "west")));
        putStates(
            1589, method_68177("minecraft:brown_mushroom_block", field_57374), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "center"))
        );
        putStates(1590, method_68177("minecraft:brown_mushroom_block", field_57378), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "east")));
        putStates(
            1591, method_68177("minecraft:brown_mushroom_block", field_57377), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "south_west"))
        );
        putStates(1592, method_68177("minecraft:brown_mushroom_block", field_57375), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "south")));
        putStates(
            1593, method_68177("minecraft:brown_mushroom_block", field_57379), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "south_east"))
        );
        putStates(1594, method_68177("minecraft:mushroom_stem", field_57382), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "stem")));
        putStates(1595, method_68177("minecraft:brown_mushroom_block", field_57321));
        putStates(1596, method_68177("minecraft:brown_mushroom_block", field_57321));
        putStates(1597, method_68177("minecraft:brown_mushroom_block", field_57321));
        putStates(
            1598, method_68177("minecraft:brown_mushroom_block", field_57384), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "all_outside"))
        );
        putStates(1599, method_68177("minecraft:mushroom_stem", field_57384), method_68177("minecraft:brown_mushroom_block", Map.of("variant", "all_stem")));
        putStates(
            1600, method_68177("minecraft:red_mushroom_block", field_57321), method_68177("minecraft:red_mushroom_block", Map.of("variant", "all_inside"))
        );
        putStates(
            1601, method_68177("minecraft:red_mushroom_block", field_57381), method_68177("minecraft:red_mushroom_block", Map.of("variant", "north_west"))
        );
        putStates(1602, method_68177("minecraft:red_mushroom_block", field_57380), method_68177("minecraft:red_mushroom_block", Map.of("variant", "north")));
        putStates(
            1603, method_68177("minecraft:red_mushroom_block", field_57383), method_68177("minecraft:red_mushroom_block", Map.of("variant", "north_east"))
        );
        putStates(1604, method_68177("minecraft:red_mushroom_block", field_57376), method_68177("minecraft:red_mushroom_block", Map.of("variant", "west")));
        putStates(1605, method_68177("minecraft:red_mushroom_block", field_57374), method_68177("minecraft:red_mushroom_block", Map.of("variant", "center")));
        putStates(1606, method_68177("minecraft:red_mushroom_block", field_57378), method_68177("minecraft:red_mushroom_block", Map.of("variant", "east")));
        putStates(
            1607, method_68177("minecraft:red_mushroom_block", field_57377), method_68177("minecraft:red_mushroom_block", Map.of("variant", "south_west"))
        );
        putStates(1608, method_68177("minecraft:red_mushroom_block", field_57375), method_68177("minecraft:red_mushroom_block", Map.of("variant", "south")));
        putStates(
            1609, method_68177("minecraft:red_mushroom_block", field_57379), method_68177("minecraft:red_mushroom_block", Map.of("variant", "south_east"))
        );
        putStates(1610, method_68177("minecraft:mushroom_stem", field_57382), method_68177("minecraft:red_mushroom_block", Map.of("variant", "stem")));
        putStates(1611, method_68177("minecraft:red_mushroom_block", field_57321));
        putStates(1612, method_68177("minecraft:red_mushroom_block", field_57321));
        putStates(1613, method_68177("minecraft:red_mushroom_block", field_57321));
        putStates(
            1614, method_68177("minecraft:red_mushroom_block", field_57384), method_68177("minecraft:red_mushroom_block", Map.of("variant", "all_outside"))
        );
        putStates(1615, method_68177("minecraft:mushroom_stem", field_57384), method_68177("minecraft:red_mushroom_block", Map.of("variant", "all_stem")));
        putStates(
            1616,
            method_68177("minecraft:iron_bars", field_57484),
            method_68177("minecraft:iron_bars", field_57484),
            method_68177("minecraft:iron_bars", field_57456),
            method_68177("minecraft:iron_bars", field_57486),
            method_68177("minecraft:iron_bars", field_57458),
            method_68177("minecraft:iron_bars", field_57488),
            method_68177("minecraft:iron_bars", field_57460),
            method_68177("minecraft:iron_bars", field_57454),
            method_68177("minecraft:iron_bars", field_57462),
            method_68177("minecraft:iron_bars", field_57485),
            method_68177("minecraft:iron_bars", field_57457),
            method_68177("minecraft:iron_bars", field_57487),
            method_68177("minecraft:iron_bars", field_57459),
            method_68177("minecraft:iron_bars", field_57489),
            method_68177("minecraft:iron_bars", field_57461),
            method_68177("minecraft:iron_bars", field_57455),
            method_68177("minecraft:iron_bars", field_57463)
        );
        putStates(
            1632,
            method_68177("minecraft:glass_pane", field_57484),
            method_68177("minecraft:glass_pane", field_57484),
            method_68177("minecraft:glass_pane", field_57456),
            method_68177("minecraft:glass_pane", field_57486),
            method_68177("minecraft:glass_pane", field_57458),
            method_68177("minecraft:glass_pane", field_57488),
            method_68177("minecraft:glass_pane", field_57460),
            method_68177("minecraft:glass_pane", field_57454),
            method_68177("minecraft:glass_pane", field_57462),
            method_68177("minecraft:glass_pane", field_57485),
            method_68177("minecraft:glass_pane", field_57457),
            method_68177("minecraft:glass_pane", field_57487),
            method_68177("minecraft:glass_pane", field_57459),
            method_68177("minecraft:glass_pane", field_57489),
            method_68177("minecraft:glass_pane", field_57461),
            method_68177("minecraft:glass_pane", field_57455),
            method_68177("minecraft:glass_pane", field_57463)
        );
        putStates(1648, method_68178("minecraft:melon_block"), method_68178("minecraft:melon_block"));
        putStates(
            1664,
            method_68177("minecraft:pumpkin_stem", field_57490),
            method_68177("minecraft:pumpkin_stem", field_57491),
            method_68177("minecraft:pumpkin_stem", field_57492),
            method_68177("minecraft:pumpkin_stem", field_57493),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "0", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", field_57494)
        );
        putStates(
            1665,
            method_68177("minecraft:pumpkin_stem", field_57495),
            method_68177("minecraft:pumpkin_stem", field_57502),
            method_68177("minecraft:pumpkin_stem", field_57503),
            method_68177("minecraft:pumpkin_stem", field_57504),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "1", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", field_57505)
        );
        putStates(
            1666,
            method_68177("minecraft:pumpkin_stem", field_57506),
            method_68177("minecraft:pumpkin_stem", field_57507),
            method_68177("minecraft:pumpkin_stem", field_57508),
            method_68177("minecraft:pumpkin_stem", field_57114),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "2", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", field_57115)
        );
        putStates(
            1667,
            method_68177("minecraft:pumpkin_stem", field_57116),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "3", "facing", "east")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "3", "facing", "north")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "3", "facing", "south")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "3", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "3", "facing", "west"))
        );
        putStates(
            1668,
            method_68177("minecraft:pumpkin_stem", field_57117),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "4", "facing", "east")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "4", "facing", "north")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "4", "facing", "south")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "4", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "4", "facing", "west"))
        );
        putStates(
            1669,
            method_68177("minecraft:pumpkin_stem", field_57118),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "5", "facing", "east")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "5", "facing", "north")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "5", "facing", "south")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "5", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "5", "facing", "west"))
        );
        putStates(
            1670,
            method_68177("minecraft:pumpkin_stem", field_57119),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "6", "facing", "east")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "6", "facing", "north")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "6", "facing", "south")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "6", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "6", "facing", "west"))
        );
        putStates(
            1671,
            method_68177("minecraft:pumpkin_stem", field_57120),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "7", "facing", "east")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "7", "facing", "north")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "7", "facing", "south")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "7", "facing", "up")),
            method_68177("minecraft:pumpkin_stem", Map.of("age", "7", "facing", "west"))
        );
        putStates(
            1680,
            method_68177("minecraft:melon_stem", field_57490),
            method_68177("minecraft:melon_stem", field_57491),
            method_68177("minecraft:melon_stem", field_57492),
            method_68177("minecraft:melon_stem", field_57493),
            method_68177("minecraft:melon_stem", Map.of("age", "0", "facing", "up")),
            method_68177("minecraft:melon_stem", field_57494)
        );
        putStates(
            1681,
            method_68177("minecraft:melon_stem", field_57495),
            method_68177("minecraft:melon_stem", field_57502),
            method_68177("minecraft:melon_stem", field_57503),
            method_68177("minecraft:melon_stem", field_57504),
            method_68177("minecraft:melon_stem", Map.of("age", "1", "facing", "up")),
            method_68177("minecraft:melon_stem", field_57505)
        );
        putStates(
            1682,
            method_68177("minecraft:melon_stem", field_57506),
            method_68177("minecraft:melon_stem", field_57507),
            method_68177("minecraft:melon_stem", field_57508),
            method_68177("minecraft:melon_stem", field_57114),
            method_68177("minecraft:melon_stem", Map.of("age", "2", "facing", "up")),
            method_68177("minecraft:melon_stem", field_57115)
        );
        putStates(
            1683,
            method_68177("minecraft:melon_stem", field_57116),
            method_68177("minecraft:melon_stem", Map.of("age", "3", "facing", "east")),
            method_68177("minecraft:melon_stem", Map.of("age", "3", "facing", "north")),
            method_68177("minecraft:melon_stem", Map.of("age", "3", "facing", "south")),
            method_68177("minecraft:melon_stem", Map.of("age", "3", "facing", "up")),
            method_68177("minecraft:melon_stem", Map.of("age", "3", "facing", "west"))
        );
        putStates(
            1684,
            method_68177("minecraft:melon_stem", field_57117),
            method_68177("minecraft:melon_stem", Map.of("age", "4", "facing", "east")),
            method_68177("minecraft:melon_stem", Map.of("age", "4", "facing", "north")),
            method_68177("minecraft:melon_stem", Map.of("age", "4", "facing", "south")),
            method_68177("minecraft:melon_stem", Map.of("age", "4", "facing", "up")),
            method_68177("minecraft:melon_stem", Map.of("age", "4", "facing", "west"))
        );
        putStates(
            1685,
            method_68177("minecraft:melon_stem", field_57118),
            method_68177("minecraft:melon_stem", Map.of("age", "5", "facing", "east")),
            method_68177("minecraft:melon_stem", Map.of("age", "5", "facing", "north")),
            method_68177("minecraft:melon_stem", Map.of("age", "5", "facing", "south")),
            method_68177("minecraft:melon_stem", Map.of("age", "5", "facing", "up")),
            method_68177("minecraft:melon_stem", Map.of("age", "5", "facing", "west"))
        );
        putStates(
            1686,
            method_68177("minecraft:melon_stem", field_57119),
            method_68177("minecraft:melon_stem", Map.of("age", "6", "facing", "east")),
            method_68177("minecraft:melon_stem", Map.of("age", "6", "facing", "north")),
            method_68177("minecraft:melon_stem", Map.of("age", "6", "facing", "south")),
            method_68177("minecraft:melon_stem", Map.of("age", "6", "facing", "up")),
            method_68177("minecraft:melon_stem", Map.of("age", "6", "facing", "west"))
        );
        putStates(
            1687,
            method_68177("minecraft:melon_stem", field_57120),
            method_68177("minecraft:melon_stem", Map.of("age", "7", "facing", "east")),
            method_68177("minecraft:melon_stem", Map.of("age", "7", "facing", "north")),
            method_68177("minecraft:melon_stem", Map.of("age", "7", "facing", "south")),
            method_68177("minecraft:melon_stem", Map.of("age", "7", "facing", "up")),
            method_68177("minecraft:melon_stem", Map.of("age", "7", "facing", "west"))
        );
        putStates(
            1696,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:vine", field_57483),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "false", "up", "true", "west", "false"))
        );
        putStates(
            1697,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "true", "west", "false"))
        );
        putStates(
            1698,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "false", "up", "true", "west", "true"))
        );
        putStates(
            1699,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "false", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            1700,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "true", "west", "false"))
        );
        putStates(
            1701,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "true", "west", "false"))
        );
        putStates(
            1702,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "false", "up", "true", "west", "true"))
        );
        putStates(
            1703,
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "false", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            1704,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "true", "west", "false"))
        );
        putStates(
            1705,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "true", "west", "false"))
        );
        putStates(
            1706,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "false", "up", "true", "west", "true"))
        );
        putStates(
            1707,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "false", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            1708,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "true", "west", "false"))
        );
        putStates(
            1709,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "west", "false"))
        );
        putStates(
            1710,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "false", "up", "true", "west", "true"))
        );
        putStates(
            1711,
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:vine", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "west", "true"))
        );
        putStates(
            1712,
            method_68177("minecraft:oak_fence_gate", field_57388),
            method_68177("minecraft:fence_gate", field_57388),
            method_68177("minecraft:fence_gate", field_57396)
        );
        putStates(
            1713,
            method_68177("minecraft:oak_fence_gate", field_57389),
            method_68177("minecraft:fence_gate", field_57389),
            method_68177("minecraft:fence_gate", field_57397)
        );
        putStates(
            1714,
            method_68177("minecraft:oak_fence_gate", field_57387),
            method_68177("minecraft:fence_gate", field_57387),
            method_68177("minecraft:fence_gate", field_57395)
        );
        putStates(
            1715,
            method_68177("minecraft:oak_fence_gate", field_57386),
            method_68177("minecraft:fence_gate", field_57386),
            method_68177("minecraft:fence_gate", field_57394)
        );
        putStates(
            1716,
            method_68177("minecraft:oak_fence_gate", field_57392),
            method_68177("minecraft:fence_gate", field_57392),
            method_68177("minecraft:fence_gate", field_57348)
        );
        putStates(
            1717,
            method_68177("minecraft:oak_fence_gate", field_57393),
            method_68177("minecraft:fence_gate", field_57393),
            method_68177("minecraft:fence_gate", field_57349)
        );
        putStates(
            1718,
            method_68177("minecraft:oak_fence_gate", field_57391),
            method_68177("minecraft:fence_gate", field_57391),
            method_68177("minecraft:fence_gate", field_57399)
        );
        putStates(
            1719,
            method_68177("minecraft:oak_fence_gate", field_57390),
            method_68177("minecraft:fence_gate", field_57390),
            method_68177("minecraft:fence_gate", field_57398)
        );
        putStates(
            1720,
            method_68177("minecraft:oak_fence_gate", field_57361),
            method_68177("minecraft:fence_gate", field_57361),
            method_68177("minecraft:fence_gate", field_57369)
        );
        putStates(
            1721,
            method_68177("minecraft:oak_fence_gate", field_57362),
            method_68177("minecraft:fence_gate", field_57362),
            method_68177("minecraft:fence_gate", field_57370)
        );
        putStates(
            1722,
            method_68177("minecraft:oak_fence_gate", field_57360),
            method_68177("minecraft:fence_gate", field_57360),
            method_68177("minecraft:fence_gate", field_57368)
        );
        putStates(
            1723,
            method_68177("minecraft:oak_fence_gate", field_57359),
            method_68177("minecraft:fence_gate", field_57359),
            method_68177("minecraft:fence_gate", field_57367)
        );
        putStates(
            1724,
            method_68177("minecraft:oak_fence_gate", field_57365),
            method_68177("minecraft:fence_gate", field_57365),
            method_68177("minecraft:fence_gate", field_57373)
        );
        putStates(
            1725,
            method_68177("minecraft:oak_fence_gate", field_57366),
            method_68177("minecraft:fence_gate", field_57366),
            method_68177("minecraft:fence_gate", field_57427)
        );
        putStates(
            1726,
            method_68177("minecraft:oak_fence_gate", field_57364),
            method_68177("minecraft:fence_gate", field_57364),
            method_68177("minecraft:fence_gate", field_57372)
        );
        putStates(
            1727,
            method_68177("minecraft:oak_fence_gate", field_57363),
            method_68177("minecraft:fence_gate", field_57363),
            method_68177("minecraft:fence_gate", field_57371)
        );
        putStates(
            1728,
            method_68177("minecraft:brick_stairs", field_57269),
            method_68177("minecraft:brick_stairs", field_57253),
            method_68177("minecraft:brick_stairs", field_57257),
            method_68177("minecraft:brick_stairs", field_57261),
            method_68177("minecraft:brick_stairs", field_57265),
            method_68177("minecraft:brick_stairs", field_57269)
        );
        putStates(
            1729,
            method_68177("minecraft:brick_stairs", field_57324),
            method_68177("minecraft:brick_stairs", field_57256),
            method_68177("minecraft:brick_stairs", field_57260),
            method_68177("minecraft:brick_stairs", field_57264),
            method_68177("minecraft:brick_stairs", field_57268),
            method_68177("minecraft:brick_stairs", field_57324)
        );
        putStates(
            1730,
            method_68177("minecraft:brick_stairs", field_57323),
            method_68177("minecraft:brick_stairs", field_57255),
            method_68177("minecraft:brick_stairs", field_57259),
            method_68177("minecraft:brick_stairs", field_57263),
            method_68177("minecraft:brick_stairs", field_57267),
            method_68177("minecraft:brick_stairs", field_57323)
        );
        putStates(
            1731,
            method_68177("minecraft:brick_stairs", field_57322),
            method_68177("minecraft:brick_stairs", field_57254),
            method_68177("minecraft:brick_stairs", field_57258),
            method_68177("minecraft:brick_stairs", field_57262),
            method_68177("minecraft:brick_stairs", field_57266),
            method_68177("minecraft:brick_stairs", field_57322)
        );
        putStates(
            1732,
            method_68177("minecraft:brick_stairs", field_57298),
            method_68177("minecraft:brick_stairs", field_57334),
            method_68177("minecraft:brick_stairs", field_57338),
            method_68177("minecraft:brick_stairs", field_57342),
            method_68177("minecraft:brick_stairs", field_57346),
            method_68177("minecraft:brick_stairs", field_57298)
        );
        putStates(
            1733,
            method_68177("minecraft:brick_stairs", field_57301),
            method_68177("minecraft:brick_stairs", field_57337),
            method_68177("minecraft:brick_stairs", field_57341),
            method_68177("minecraft:brick_stairs", field_57345),
            method_68177("minecraft:brick_stairs", field_57297),
            method_68177("minecraft:brick_stairs", field_57301)
        );
        putStates(
            1734,
            method_68177("minecraft:brick_stairs", field_57300),
            method_68177("minecraft:brick_stairs", field_57336),
            method_68177("minecraft:brick_stairs", field_57340),
            method_68177("minecraft:brick_stairs", field_57344),
            method_68177("minecraft:brick_stairs", field_57296),
            method_68177("minecraft:brick_stairs", field_57300)
        );
        putStates(
            1735,
            method_68177("minecraft:brick_stairs", field_57299),
            method_68177("minecraft:brick_stairs", field_57335),
            method_68177("minecraft:brick_stairs", field_57339),
            method_68177("minecraft:brick_stairs", field_57343),
            method_68177("minecraft:brick_stairs", field_57347),
            method_68177("minecraft:brick_stairs", field_57299)
        );
        putStates(
            1744,
            method_68177("minecraft:stone_brick_stairs", field_57269),
            method_68177("minecraft:stone_brick_stairs", field_57253),
            method_68177("minecraft:stone_brick_stairs", field_57257),
            method_68177("minecraft:stone_brick_stairs", field_57261),
            method_68177("minecraft:stone_brick_stairs", field_57265),
            method_68177("minecraft:stone_brick_stairs", field_57269)
        );
        putStates(
            1745,
            method_68177("minecraft:stone_brick_stairs", field_57324),
            method_68177("minecraft:stone_brick_stairs", field_57256),
            method_68177("minecraft:stone_brick_stairs", field_57260),
            method_68177("minecraft:stone_brick_stairs", field_57264),
            method_68177("minecraft:stone_brick_stairs", field_57268),
            method_68177("minecraft:stone_brick_stairs", field_57324)
        );
        putStates(
            1746,
            method_68177("minecraft:stone_brick_stairs", field_57323),
            method_68177("minecraft:stone_brick_stairs", field_57255),
            method_68177("minecraft:stone_brick_stairs", field_57259),
            method_68177("minecraft:stone_brick_stairs", field_57263),
            method_68177("minecraft:stone_brick_stairs", field_57267),
            method_68177("minecraft:stone_brick_stairs", field_57323)
        );
        putStates(
            1747,
            method_68177("minecraft:stone_brick_stairs", field_57322),
            method_68177("minecraft:stone_brick_stairs", field_57254),
            method_68177("minecraft:stone_brick_stairs", field_57258),
            method_68177("minecraft:stone_brick_stairs", field_57262),
            method_68177("minecraft:stone_brick_stairs", field_57266),
            method_68177("minecraft:stone_brick_stairs", field_57322)
        );
        putStates(
            1748,
            method_68177("minecraft:stone_brick_stairs", field_57298),
            method_68177("minecraft:stone_brick_stairs", field_57334),
            method_68177("minecraft:stone_brick_stairs", field_57338),
            method_68177("minecraft:stone_brick_stairs", field_57342),
            method_68177("minecraft:stone_brick_stairs", field_57346),
            method_68177("minecraft:stone_brick_stairs", field_57298)
        );
        putStates(
            1749,
            method_68177("minecraft:stone_brick_stairs", field_57301),
            method_68177("minecraft:stone_brick_stairs", field_57337),
            method_68177("minecraft:stone_brick_stairs", field_57341),
            method_68177("minecraft:stone_brick_stairs", field_57345),
            method_68177("minecraft:stone_brick_stairs", field_57297),
            method_68177("minecraft:stone_brick_stairs", field_57301)
        );
        putStates(
            1750,
            method_68177("minecraft:stone_brick_stairs", field_57300),
            method_68177("minecraft:stone_brick_stairs", field_57336),
            method_68177("minecraft:stone_brick_stairs", field_57340),
            method_68177("minecraft:stone_brick_stairs", field_57344),
            method_68177("minecraft:stone_brick_stairs", field_57296),
            method_68177("minecraft:stone_brick_stairs", field_57300)
        );
        putStates(
            1751,
            method_68177("minecraft:stone_brick_stairs", field_57299),
            method_68177("minecraft:stone_brick_stairs", field_57335),
            method_68177("minecraft:stone_brick_stairs", field_57339),
            method_68177("minecraft:stone_brick_stairs", field_57343),
            method_68177("minecraft:stone_brick_stairs", field_57347),
            method_68177("minecraft:stone_brick_stairs", field_57299)
        );
        putStates(
            1760,
            method_68177("minecraft:mycelium", field_57465),
            method_68177("minecraft:mycelium", field_57465),
            method_68177("minecraft:mycelium", Map.of("snowy", "true"))
        );
        putStates(1776, method_68178("minecraft:lily_pad"), method_68178("minecraft:waterlily"));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 112 and 127 before 1.13.
     */
    private static void putStatesFromBlocks112To127() {
        putStates(1792, method_68178("minecraft:nether_bricks"), method_68178("minecraft:nether_brick"));
        putStates(
            1808,
            method_68177("minecraft:nether_brick_fence", field_57484),
            method_68177("minecraft:nether_brick_fence", field_57484),
            method_68177("minecraft:nether_brick_fence", field_57456),
            method_68177("minecraft:nether_brick_fence", field_57486),
            method_68177("minecraft:nether_brick_fence", field_57458),
            method_68177("minecraft:nether_brick_fence", field_57488),
            method_68177("minecraft:nether_brick_fence", field_57460),
            method_68177("minecraft:nether_brick_fence", field_57454),
            method_68177("minecraft:nether_brick_fence", field_57462),
            method_68177("minecraft:nether_brick_fence", field_57485),
            method_68177("minecraft:nether_brick_fence", field_57457),
            method_68177("minecraft:nether_brick_fence", field_57487),
            method_68177("minecraft:nether_brick_fence", field_57459),
            method_68177("minecraft:nether_brick_fence", field_57489),
            method_68177("minecraft:nether_brick_fence", field_57461),
            method_68177("minecraft:nether_brick_fence", field_57455),
            method_68177("minecraft:nether_brick_fence", field_57463)
        );
        putStates(
            1824,
            method_68177("minecraft:nether_brick_stairs", field_57269),
            method_68177("minecraft:nether_brick_stairs", field_57253),
            method_68177("minecraft:nether_brick_stairs", field_57257),
            method_68177("minecraft:nether_brick_stairs", field_57261),
            method_68177("minecraft:nether_brick_stairs", field_57265),
            method_68177("minecraft:nether_brick_stairs", field_57269)
        );
        putStates(
            1825,
            method_68177("minecraft:nether_brick_stairs", field_57324),
            method_68177("minecraft:nether_brick_stairs", field_57256),
            method_68177("minecraft:nether_brick_stairs", field_57260),
            method_68177("minecraft:nether_brick_stairs", field_57264),
            method_68177("minecraft:nether_brick_stairs", field_57268),
            method_68177("minecraft:nether_brick_stairs", field_57324)
        );
        putStates(
            1826,
            method_68177("minecraft:nether_brick_stairs", field_57323),
            method_68177("minecraft:nether_brick_stairs", field_57255),
            method_68177("minecraft:nether_brick_stairs", field_57259),
            method_68177("minecraft:nether_brick_stairs", field_57263),
            method_68177("minecraft:nether_brick_stairs", field_57267),
            method_68177("minecraft:nether_brick_stairs", field_57323)
        );
        putStates(
            1827,
            method_68177("minecraft:nether_brick_stairs", field_57322),
            method_68177("minecraft:nether_brick_stairs", field_57254),
            method_68177("minecraft:nether_brick_stairs", field_57258),
            method_68177("minecraft:nether_brick_stairs", field_57262),
            method_68177("minecraft:nether_brick_stairs", field_57266),
            method_68177("minecraft:nether_brick_stairs", field_57322)
        );
        putStates(
            1828,
            method_68177("minecraft:nether_brick_stairs", field_57298),
            method_68177("minecraft:nether_brick_stairs", field_57334),
            method_68177("minecraft:nether_brick_stairs", field_57338),
            method_68177("minecraft:nether_brick_stairs", field_57342),
            method_68177("minecraft:nether_brick_stairs", field_57346),
            method_68177("minecraft:nether_brick_stairs", field_57298)
        );
        putStates(
            1829,
            method_68177("minecraft:nether_brick_stairs", field_57301),
            method_68177("minecraft:nether_brick_stairs", field_57337),
            method_68177("minecraft:nether_brick_stairs", field_57341),
            method_68177("minecraft:nether_brick_stairs", field_57345),
            method_68177("minecraft:nether_brick_stairs", field_57297),
            method_68177("minecraft:nether_brick_stairs", field_57301)
        );
        putStates(
            1830,
            method_68177("minecraft:nether_brick_stairs", field_57300),
            method_68177("minecraft:nether_brick_stairs", field_57336),
            method_68177("minecraft:nether_brick_stairs", field_57340),
            method_68177("minecraft:nether_brick_stairs", field_57344),
            method_68177("minecraft:nether_brick_stairs", field_57296),
            method_68177("minecraft:nether_brick_stairs", field_57300)
        );
        putStates(
            1831,
            method_68177("minecraft:nether_brick_stairs", field_57299),
            method_68177("minecraft:nether_brick_stairs", field_57335),
            method_68177("minecraft:nether_brick_stairs", field_57339),
            method_68177("minecraft:nether_brick_stairs", field_57343),
            method_68177("minecraft:nether_brick_stairs", field_57347),
            method_68177("minecraft:nether_brick_stairs", field_57299)
        );
        putStates(1840, method_68177("minecraft:nether_wart", field_57490), method_68177("minecraft:nether_wart", field_57490));
        putStates(1841, method_68177("minecraft:nether_wart", field_57495), method_68177("minecraft:nether_wart", field_57495));
        putStates(1842, method_68177("minecraft:nether_wart", field_57506), method_68177("minecraft:nether_wart", field_57506));
        putStates(1843, method_68177("minecraft:nether_wart", field_57116), method_68177("minecraft:nether_wart", field_57116));
        putStates(1856, method_68178("minecraft:enchanting_table"), method_68178("minecraft:enchanting_table"));
        putStates(
            1872,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "false", "has_bottle_2", "false")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "false", "has_bottle_2", "false"))
        );
        putStates(
            1873,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "false", "has_bottle_2", "false")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "false", "has_bottle_2", "false"))
        );
        putStates(
            1874,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "true", "has_bottle_2", "false")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "true", "has_bottle_2", "false"))
        );
        putStates(
            1875,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "true", "has_bottle_2", "false")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "true", "has_bottle_2", "false"))
        );
        putStates(
            1876,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "false", "has_bottle_2", "true")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "false", "has_bottle_2", "true"))
        );
        putStates(
            1877,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "false", "has_bottle_2", "true")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "false", "has_bottle_2", "true"))
        );
        putStates(
            1878,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "true", "has_bottle_2", "true")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "false", "has_bottle_1", "true", "has_bottle_2", "true"))
        );
        putStates(
            1879,
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "true", "has_bottle_2", "true")),
            method_68177("minecraft:brewing_stand", Map.of("has_bottle_0", "true", "has_bottle_1", "true", "has_bottle_2", "true"))
        );
        putStates(1888, method_68177("minecraft:cauldron", field_57303), method_68177("minecraft:cauldron", field_57303));
        putStates(1889, method_68177("minecraft:cauldron", field_57304), method_68177("minecraft:cauldron", field_57304));
        putStates(1890, method_68177("minecraft:cauldron", field_57311), method_68177("minecraft:cauldron", field_57311));
        putStates(1891, method_68177("minecraft:cauldron", field_57312), method_68177("minecraft:cauldron", field_57312));
        putStates(1904, method_68178("minecraft:end_portal"), method_68178("minecraft:end_portal"));
        putStates(
            1920,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "south")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "south"))
        );
        putStates(
            1921,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "west")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "west"))
        );
        putStates(
            1922,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "north")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "north"))
        );
        putStates(
            1923,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "east")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "false", "facing", "east"))
        );
        putStates(
            1924,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "south")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "south"))
        );
        putStates(
            1925,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "west")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "west"))
        );
        putStates(
            1926,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "north")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "north"))
        );
        putStates(
            1927,
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "east")),
            method_68177("minecraft:end_portal_frame", Map.of("eye", "true", "facing", "east"))
        );
        putStates(1936, method_68178("minecraft:end_stone"), method_68178("minecraft:end_stone"));
        putStates(1952, method_68178("minecraft:dragon_egg"), method_68178("minecraft:dragon_egg"));
        putStates(1968, method_68177("minecraft:redstone_lamp", field_57319), method_68178("minecraft:redstone_lamp"));
        putStates(1984, method_68177("minecraft:redstone_lamp", field_57320), method_68178("minecraft:lit_redstone_lamp"));
        putStates(2000, method_68177("minecraft:oak_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "oak")));
        putStates(2001, method_68177("minecraft:spruce_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "spruce")));
        putStates(2002, method_68177("minecraft:birch_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "birch")));
        putStates(2003, method_68177("minecraft:jungle_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "jungle")));
        putStates(2004, method_68177("minecraft:acacia_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "acacia")));
        putStates(2005, method_68177("minecraft:dark_oak_slab", field_57481), method_68177("minecraft:double_wooden_slab", Map.of("variant", "dark_oak")));
        putStates(2016, method_68177("minecraft:oak_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "oak")));
        putStates(
            2017, method_68177("minecraft:spruce_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "spruce"))
        );
        putStates(2018, method_68177("minecraft:birch_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "birch")));
        putStates(
            2019, method_68177("minecraft:jungle_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "jungle"))
        );
        putStates(
            2020, method_68177("minecraft:acacia_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "acacia"))
        );
        putStates(
            2021, method_68177("minecraft:dark_oak_slab", field_57480), method_68177("minecraft:wooden_slab", Map.of("half", "bottom", "variant", "dark_oak"))
        );
        putStates(2024, method_68177("minecraft:oak_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "oak")));
        putStates(2025, method_68177("minecraft:spruce_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "spruce")));
        putStates(2026, method_68177("minecraft:birch_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "birch")));
        putStates(2027, method_68177("minecraft:jungle_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "jungle")));
        putStates(2028, method_68177("minecraft:acacia_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "acacia")));
        putStates(
            2029, method_68177("minecraft:dark_oak_slab", field_57482), method_68177("minecraft:wooden_slab", Map.of("half", "top", "variant", "dark_oak"))
        );
        putStates(2032, method_68177("minecraft:cocoa", field_57493), method_68177("minecraft:cocoa", field_57493));
        putStates(2033, method_68177("minecraft:cocoa", field_57494), method_68177("minecraft:cocoa", field_57494));
        putStates(2034, method_68177("minecraft:cocoa", field_57492), method_68177("minecraft:cocoa", field_57492));
        putStates(2035, method_68177("minecraft:cocoa", field_57491), method_68177("minecraft:cocoa", field_57491));
        putStates(2036, method_68177("minecraft:cocoa", field_57504), method_68177("minecraft:cocoa", field_57504));
        putStates(2037, method_68177("minecraft:cocoa", field_57505), method_68177("minecraft:cocoa", field_57505));
        putStates(2038, method_68177("minecraft:cocoa", field_57503), method_68177("minecraft:cocoa", field_57503));
        putStates(2039, method_68177("minecraft:cocoa", field_57502), method_68177("minecraft:cocoa", field_57502));
        putStates(2040, method_68177("minecraft:cocoa", field_57114), method_68177("minecraft:cocoa", field_57114));
        putStates(2041, method_68177("minecraft:cocoa", field_57115), method_68177("minecraft:cocoa", field_57115));
        putStates(2042, method_68177("minecraft:cocoa", field_57508), method_68177("minecraft:cocoa", field_57508));
        putStates(2043, method_68177("minecraft:cocoa", field_57507), method_68177("minecraft:cocoa", field_57507));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 128 and 143 before 1.13.
     */
    private static void putStatesFromBlocks128To143() {
        putStates(
            2048,
            method_68177("minecraft:sandstone_stairs", field_57269),
            method_68177("minecraft:sandstone_stairs", field_57253),
            method_68177("minecraft:sandstone_stairs", field_57257),
            method_68177("minecraft:sandstone_stairs", field_57261),
            method_68177("minecraft:sandstone_stairs", field_57265),
            method_68177("minecraft:sandstone_stairs", field_57269)
        );
        putStates(
            2049,
            method_68177("minecraft:sandstone_stairs", field_57324),
            method_68177("minecraft:sandstone_stairs", field_57256),
            method_68177("minecraft:sandstone_stairs", field_57260),
            method_68177("minecraft:sandstone_stairs", field_57264),
            method_68177("minecraft:sandstone_stairs", field_57268),
            method_68177("minecraft:sandstone_stairs", field_57324)
        );
        putStates(
            2050,
            method_68177("minecraft:sandstone_stairs", field_57323),
            method_68177("minecraft:sandstone_stairs", field_57255),
            method_68177("minecraft:sandstone_stairs", field_57259),
            method_68177("minecraft:sandstone_stairs", field_57263),
            method_68177("minecraft:sandstone_stairs", field_57267),
            method_68177("minecraft:sandstone_stairs", field_57323)
        );
        putStates(
            2051,
            method_68177("minecraft:sandstone_stairs", field_57322),
            method_68177("minecraft:sandstone_stairs", field_57254),
            method_68177("minecraft:sandstone_stairs", field_57258),
            method_68177("minecraft:sandstone_stairs", field_57262),
            method_68177("minecraft:sandstone_stairs", field_57266),
            method_68177("minecraft:sandstone_stairs", field_57322)
        );
        putStates(
            2052,
            method_68177("minecraft:sandstone_stairs", field_57298),
            method_68177("minecraft:sandstone_stairs", field_57334),
            method_68177("minecraft:sandstone_stairs", field_57338),
            method_68177("minecraft:sandstone_stairs", field_57342),
            method_68177("minecraft:sandstone_stairs", field_57346),
            method_68177("minecraft:sandstone_stairs", field_57298)
        );
        putStates(
            2053,
            method_68177("minecraft:sandstone_stairs", field_57301),
            method_68177("minecraft:sandstone_stairs", field_57337),
            method_68177("minecraft:sandstone_stairs", field_57341),
            method_68177("minecraft:sandstone_stairs", field_57345),
            method_68177("minecraft:sandstone_stairs", field_57297),
            method_68177("minecraft:sandstone_stairs", field_57301)
        );
        putStates(
            2054,
            method_68177("minecraft:sandstone_stairs", field_57300),
            method_68177("minecraft:sandstone_stairs", field_57336),
            method_68177("minecraft:sandstone_stairs", field_57340),
            method_68177("minecraft:sandstone_stairs", field_57344),
            method_68177("minecraft:sandstone_stairs", field_57296),
            method_68177("minecraft:sandstone_stairs", field_57300)
        );
        putStates(
            2055,
            method_68177("minecraft:sandstone_stairs", field_57299),
            method_68177("minecraft:sandstone_stairs", field_57335),
            method_68177("minecraft:sandstone_stairs", field_57339),
            method_68177("minecraft:sandstone_stairs", field_57343),
            method_68177("minecraft:sandstone_stairs", field_57347),
            method_68177("minecraft:sandstone_stairs", field_57299)
        );
        putStates(2064, method_68178("minecraft:emerald_ore"), method_68178("minecraft:emerald_ore"));
        putStates(2082, method_68177("minecraft:ender_chest", field_57221), method_68177("minecraft:ender_chest", field_57221));
        putStates(2083, method_68177("minecraft:ender_chest", field_57192), method_68177("minecraft:ender_chest", field_57192));
        putStates(2084, method_68177("minecraft:ender_chest", field_57274), method_68177("minecraft:ender_chest", field_57274));
        putStates(2085, method_68177("minecraft:ender_chest", field_57146), method_68177("minecraft:ender_chest", field_57146));
        putStates(
            2096,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "south", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "south", "powered", "false"))
        );
        putStates(
            2097,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "west", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "west", "powered", "false"))
        );
        putStates(
            2098,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "north", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "north", "powered", "false"))
        );
        putStates(
            2099,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "east", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "east", "powered", "false"))
        );
        putStates(
            2100,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "south", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "south", "powered", "false"))
        );
        putStates(
            2101,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "west", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "west", "powered", "false"))
        );
        putStates(
            2102,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "north", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "north", "powered", "false"))
        );
        putStates(
            2103,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "east", "powered", "false")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "east", "powered", "false"))
        );
        putStates(
            2104,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "south", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "south", "powered", "true"))
        );
        putStates(
            2105,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "west", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "west", "powered", "true"))
        );
        putStates(
            2106,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "north", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "north", "powered", "true"))
        );
        putStates(
            2107,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "east", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "false", "facing", "east", "powered", "true"))
        );
        putStates(
            2108,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "south", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "south", "powered", "true"))
        );
        putStates(
            2109,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "west", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "west", "powered", "true"))
        );
        putStates(
            2110,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "north", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "north", "powered", "true"))
        );
        putStates(
            2111,
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "east", "powered", "true")),
            method_68177("minecraft:tripwire_hook", Map.of("attached", "true", "facing", "east", "powered", "true"))
        );
        putStates(
            2112,
            method_68177("minecraft:tripwire", field_57172),
            method_68177("minecraft:tripwire", field_57172),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "true")
            )
        );
        putStates(
            2113,
            method_68177("minecraft:tripwire", field_57173),
            method_68177("minecraft:tripwire", field_57173),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "true")
            )
        );
        putStates(2114, method_68177("minecraft:tripwire", field_57172));
        putStates(2115, method_68177("minecraft:tripwire", field_57173));
        putStates(
            2116,
            method_68177("minecraft:tripwire", field_57176),
            method_68177("minecraft:tripwire", field_57176),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "true")
            )
        );
        putStates(
            2117,
            method_68177("minecraft:tripwire", field_57177),
            method_68177("minecraft:tripwire", field_57177),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "false", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "true")
            )
        );
        putStates(2118, method_68177("minecraft:tripwire", field_57176));
        putStates(2119, method_68177("minecraft:tripwire", field_57177));
        putStates(
            2120,
            method_68177("minecraft:tripwire", field_57174),
            method_68177("minecraft:tripwire", field_57174),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "true")
            )
        );
        putStates(
            2121,
            method_68177("minecraft:tripwire", field_57175),
            method_68177("minecraft:tripwire", field_57175),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "false", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "true")
            )
        );
        putStates(2122, method_68177("minecraft:tripwire", field_57174));
        putStates(2123, method_68177("minecraft:tripwire", field_57175));
        putStates(
            2124,
            method_68177("minecraft:tripwire", field_57178),
            method_68177("minecraft:tripwire", field_57178),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "false", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "false", "south", "true", "west", "true")
            )
        );
        putStates(
            2125,
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "false", "north", "true", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "false", "powered", "true", "south", "true", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "false", "west", "true")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "false")
            ),
            method_68177(
                "minecraft:tripwire",
                Map.of("attached", "true", "disarmed", "true", "east", "true", "north", "true", "powered", "true", "south", "true", "west", "true")
            )
        );
        putStates(2126, method_68177("minecraft:tripwire", field_57178));
        putStates(2128, method_68178("minecraft:emerald_block"), method_68178("minecraft:emerald_block"));
        putStates(
            2144,
            method_68177("minecraft:spruce_stairs", field_57269),
            method_68177("minecraft:spruce_stairs", field_57253),
            method_68177("minecraft:spruce_stairs", field_57257),
            method_68177("minecraft:spruce_stairs", field_57261),
            method_68177("minecraft:spruce_stairs", field_57265),
            method_68177("minecraft:spruce_stairs", field_57269)
        );
        putStates(
            2145,
            method_68177("minecraft:spruce_stairs", field_57324),
            method_68177("minecraft:spruce_stairs", field_57256),
            method_68177("minecraft:spruce_stairs", field_57260),
            method_68177("minecraft:spruce_stairs", field_57264),
            method_68177("minecraft:spruce_stairs", field_57268),
            method_68177("minecraft:spruce_stairs", field_57324)
        );
        putStates(
            2146,
            method_68177("minecraft:spruce_stairs", field_57323),
            method_68177("minecraft:spruce_stairs", field_57255),
            method_68177("minecraft:spruce_stairs", field_57259),
            method_68177("minecraft:spruce_stairs", field_57263),
            method_68177("minecraft:spruce_stairs", field_57267),
            method_68177("minecraft:spruce_stairs", field_57323)
        );
        putStates(
            2147,
            method_68177("minecraft:spruce_stairs", field_57322),
            method_68177("minecraft:spruce_stairs", field_57254),
            method_68177("minecraft:spruce_stairs", field_57258),
            method_68177("minecraft:spruce_stairs", field_57262),
            method_68177("minecraft:spruce_stairs", field_57266),
            method_68177("minecraft:spruce_stairs", field_57322)
        );
        putStates(
            2148,
            method_68177("minecraft:spruce_stairs", field_57298),
            method_68177("minecraft:spruce_stairs", field_57334),
            method_68177("minecraft:spruce_stairs", field_57338),
            method_68177("minecraft:spruce_stairs", field_57342),
            method_68177("minecraft:spruce_stairs", field_57346),
            method_68177("minecraft:spruce_stairs", field_57298)
        );
        putStates(
            2149,
            method_68177("minecraft:spruce_stairs", field_57301),
            method_68177("minecraft:spruce_stairs", field_57337),
            method_68177("minecraft:spruce_stairs", field_57341),
            method_68177("minecraft:spruce_stairs", field_57345),
            method_68177("minecraft:spruce_stairs", field_57297),
            method_68177("minecraft:spruce_stairs", field_57301)
        );
        putStates(
            2150,
            method_68177("minecraft:spruce_stairs", field_57300),
            method_68177("minecraft:spruce_stairs", field_57336),
            method_68177("minecraft:spruce_stairs", field_57340),
            method_68177("minecraft:spruce_stairs", field_57344),
            method_68177("minecraft:spruce_stairs", field_57296),
            method_68177("minecraft:spruce_stairs", field_57300)
        );
        putStates(
            2151,
            method_68177("minecraft:spruce_stairs", field_57299),
            method_68177("minecraft:spruce_stairs", field_57335),
            method_68177("minecraft:spruce_stairs", field_57339),
            method_68177("minecraft:spruce_stairs", field_57343),
            method_68177("minecraft:spruce_stairs", field_57347),
            method_68177("minecraft:spruce_stairs", field_57299)
        );
        putStates(
            2160,
            method_68177("minecraft:birch_stairs", field_57269),
            method_68177("minecraft:birch_stairs", field_57253),
            method_68177("minecraft:birch_stairs", field_57257),
            method_68177("minecraft:birch_stairs", field_57261),
            method_68177("minecraft:birch_stairs", field_57265),
            method_68177("minecraft:birch_stairs", field_57269)
        );
        putStates(
            2161,
            method_68177("minecraft:birch_stairs", field_57324),
            method_68177("minecraft:birch_stairs", field_57256),
            method_68177("minecraft:birch_stairs", field_57260),
            method_68177("minecraft:birch_stairs", field_57264),
            method_68177("minecraft:birch_stairs", field_57268),
            method_68177("minecraft:birch_stairs", field_57324)
        );
        putStates(
            2162,
            method_68177("minecraft:birch_stairs", field_57323),
            method_68177("minecraft:birch_stairs", field_57255),
            method_68177("minecraft:birch_stairs", field_57259),
            method_68177("minecraft:birch_stairs", field_57263),
            method_68177("minecraft:birch_stairs", field_57267),
            method_68177("minecraft:birch_stairs", field_57323)
        );
        putStates(
            2163,
            method_68177("minecraft:birch_stairs", field_57322),
            method_68177("minecraft:birch_stairs", field_57254),
            method_68177("minecraft:birch_stairs", field_57258),
            method_68177("minecraft:birch_stairs", field_57262),
            method_68177("minecraft:birch_stairs", field_57266),
            method_68177("minecraft:birch_stairs", field_57322)
        );
        putStates(
            2164,
            method_68177("minecraft:birch_stairs", field_57298),
            method_68177("minecraft:birch_stairs", field_57334),
            method_68177("minecraft:birch_stairs", field_57338),
            method_68177("minecraft:birch_stairs", field_57342),
            method_68177("minecraft:birch_stairs", field_57346),
            method_68177("minecraft:birch_stairs", field_57298)
        );
        putStates(
            2165,
            method_68177("minecraft:birch_stairs", field_57301),
            method_68177("minecraft:birch_stairs", field_57337),
            method_68177("minecraft:birch_stairs", field_57341),
            method_68177("minecraft:birch_stairs", field_57345),
            method_68177("minecraft:birch_stairs", field_57297),
            method_68177("minecraft:birch_stairs", field_57301)
        );
        putStates(
            2166,
            method_68177("minecraft:birch_stairs", field_57300),
            method_68177("minecraft:birch_stairs", field_57336),
            method_68177("minecraft:birch_stairs", field_57340),
            method_68177("minecraft:birch_stairs", field_57344),
            method_68177("minecraft:birch_stairs", field_57296),
            method_68177("minecraft:birch_stairs", field_57300)
        );
        putStates(
            2167,
            method_68177("minecraft:birch_stairs", field_57299),
            method_68177("minecraft:birch_stairs", field_57335),
            method_68177("minecraft:birch_stairs", field_57339),
            method_68177("minecraft:birch_stairs", field_57343),
            method_68177("minecraft:birch_stairs", field_57347),
            method_68177("minecraft:birch_stairs", field_57299)
        );
        putStates(
            2176,
            method_68177("minecraft:jungle_stairs", field_57269),
            method_68177("minecraft:jungle_stairs", field_57253),
            method_68177("minecraft:jungle_stairs", field_57257),
            method_68177("minecraft:jungle_stairs", field_57261),
            method_68177("minecraft:jungle_stairs", field_57265),
            method_68177("minecraft:jungle_stairs", field_57269)
        );
        putStates(
            2177,
            method_68177("minecraft:jungle_stairs", field_57324),
            method_68177("minecraft:jungle_stairs", field_57256),
            method_68177("minecraft:jungle_stairs", field_57260),
            method_68177("minecraft:jungle_stairs", field_57264),
            method_68177("minecraft:jungle_stairs", field_57268),
            method_68177("minecraft:jungle_stairs", field_57324)
        );
        putStates(
            2178,
            method_68177("minecraft:jungle_stairs", field_57323),
            method_68177("minecraft:jungle_stairs", field_57255),
            method_68177("minecraft:jungle_stairs", field_57259),
            method_68177("minecraft:jungle_stairs", field_57263),
            method_68177("minecraft:jungle_stairs", field_57267),
            method_68177("minecraft:jungle_stairs", field_57323)
        );
        putStates(
            2179,
            method_68177("minecraft:jungle_stairs", field_57322),
            method_68177("minecraft:jungle_stairs", field_57254),
            method_68177("minecraft:jungle_stairs", field_57258),
            method_68177("minecraft:jungle_stairs", field_57262),
            method_68177("minecraft:jungle_stairs", field_57266),
            method_68177("minecraft:jungle_stairs", field_57322)
        );
        putStates(
            2180,
            method_68177("minecraft:jungle_stairs", field_57298),
            method_68177("minecraft:jungle_stairs", field_57334),
            method_68177("minecraft:jungle_stairs", field_57338),
            method_68177("minecraft:jungle_stairs", field_57342),
            method_68177("minecraft:jungle_stairs", field_57346),
            method_68177("minecraft:jungle_stairs", field_57298)
        );
        putStates(
            2181,
            method_68177("minecraft:jungle_stairs", field_57301),
            method_68177("minecraft:jungle_stairs", field_57337),
            method_68177("minecraft:jungle_stairs", field_57341),
            method_68177("minecraft:jungle_stairs", field_57345),
            method_68177("minecraft:jungle_stairs", field_57297),
            method_68177("minecraft:jungle_stairs", field_57301)
        );
        putStates(
            2182,
            method_68177("minecraft:jungle_stairs", field_57300),
            method_68177("minecraft:jungle_stairs", field_57336),
            method_68177("minecraft:jungle_stairs", field_57340),
            method_68177("minecraft:jungle_stairs", field_57344),
            method_68177("minecraft:jungle_stairs", field_57296),
            method_68177("minecraft:jungle_stairs", field_57300)
        );
        putStates(
            2183,
            method_68177("minecraft:jungle_stairs", field_57299),
            method_68177("minecraft:jungle_stairs", field_57335),
            method_68177("minecraft:jungle_stairs", field_57339),
            method_68177("minecraft:jungle_stairs", field_57343),
            method_68177("minecraft:jungle_stairs", field_57347),
            method_68177("minecraft:jungle_stairs", field_57299)
        );
        putStates(2192, method_68177("minecraft:command_block", field_57140), method_68177("minecraft:command_block", field_57140));
        putStates(2193, method_68177("minecraft:command_block", field_57216), method_68177("minecraft:command_block", field_57216));
        putStates(2194, method_68177("minecraft:command_block", field_57222), method_68177("minecraft:command_block", field_57222));
        putStates(2195, method_68177("minecraft:command_block", field_57193), method_68177("minecraft:command_block", field_57193));
        putStates(2196, method_68177("minecraft:command_block", field_57275), method_68177("minecraft:command_block", field_57275));
        putStates(2197, method_68177("minecraft:command_block", field_57147), method_68177("minecraft:command_block", field_57147));
        putStates(2200, method_68177("minecraft:command_block", field_57141), method_68177("minecraft:command_block", field_57141));
        putStates(2201, method_68177("minecraft:command_block", field_57217), method_68177("minecraft:command_block", field_57217));
        putStates(2202, method_68177("minecraft:command_block", field_57223), method_68177("minecraft:command_block", field_57223));
        putStates(2203, method_68177("minecraft:command_block", field_57194), method_68177("minecraft:command_block", field_57194));
        putStates(2204, method_68177("minecraft:command_block", field_57276), method_68177("minecraft:command_block", field_57276));
        putStates(2205, method_68177("minecraft:command_block", field_57148), method_68177("minecraft:command_block", field_57148));
        putStates(2208, method_68178("minecraft:beacon"), method_68178("minecraft:beacon"));
        putStates(
            2224,
            method_68177("minecraft:cobblestone_wall", field_57483),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "false", "north", "true", "south", "true", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "true", "north", "false", "south", "true", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "true", "north", "true", "south", "false", "up", "true", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "true", "up", "false", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "true", "north", "true", "south", "true", "up", "false", "variant", "cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "variant", "cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall", Map.of("east", "true", "north", "true", "south", "true", "up", "true", "variant", "cobblestone", "west", "true")
            )
        );
        putStates(
            2225,
            method_68177("minecraft:mossy_cobblestone_wall", field_57483),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "false", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "false", "north", "true", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "false", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "false", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "true", "up", "false", "variant", "mossy_cobblestone", "west", "true")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "false")
            ),
            method_68177(
                "minecraft:cobblestone_wall",
                Map.of("east", "true", "north", "true", "south", "true", "up", "true", "variant", "mossy_cobblestone", "west", "true")
            )
        );
        putStates(
            2240,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "0")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "0"))
        );
        putStates(
            2241,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "1")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "1"))
        );
        putStates(
            2242,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "2")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "2"))
        );
        putStates(
            2243,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "3")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "3"))
        );
        putStates(
            2244,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "4")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "4"))
        );
        putStates(
            2245,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "5")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "5"))
        );
        putStates(
            2246,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "6")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "6"))
        );
        putStates(
            2247,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "7")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "7"))
        );
        putStates(
            2248,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "8")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "8"))
        );
        putStates(
            2249,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "9")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "9"))
        );
        putStates(
            2250,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "10")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "10"))
        );
        putStates(
            2251,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "11")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "11"))
        );
        putStates(
            2252,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "12")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "12"))
        );
        putStates(
            2253,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "13")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "13"))
        );
        putStates(
            2254,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "14")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "14"))
        );
        putStates(
            2255,
            method_68178("minecraft:potted_cactus"),
            method_68177("minecraft:flower_pot", Map.of("contents", "acacia_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "allium", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "birch_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "blue_orchid", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "cactus", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dandelion", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dark_oak_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "dead_bush", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "empty", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "fern", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "houstonia", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "jungle_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_brown", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "mushroom_red", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oak_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "orange_tulip", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "oxeye_daisy", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "pink_tulip", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "red_tulip", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "rose", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "spruce_sapling", "legacy_data", "15")),
            method_68177("minecraft:flower_pot", Map.of("contents", "white_tulip", "legacy_data", "15"))
        );
        putStates(2256, method_68177("minecraft:carrots", field_57490), method_68177("minecraft:carrots", field_57490));
        putStates(2257, method_68177("minecraft:carrots", field_57495), method_68177("minecraft:carrots", field_57495));
        putStates(2258, method_68177("minecraft:carrots", field_57506), method_68177("minecraft:carrots", field_57506));
        putStates(2259, method_68177("minecraft:carrots", field_57116), method_68177("minecraft:carrots", field_57116));
        putStates(2260, method_68177("minecraft:carrots", field_57117), method_68177("minecraft:carrots", field_57117));
        putStates(2261, method_68177("minecraft:carrots", field_57118), method_68177("minecraft:carrots", field_57118));
        putStates(2262, method_68177("minecraft:carrots", field_57119), method_68177("minecraft:carrots", field_57119));
        putStates(2263, method_68177("minecraft:carrots", field_57120), method_68177("minecraft:carrots", field_57120));
        putStates(2272, method_68177("minecraft:potatoes", field_57490), method_68177("minecraft:potatoes", field_57490));
        putStates(2273, method_68177("minecraft:potatoes", field_57495), method_68177("minecraft:potatoes", field_57495));
        putStates(2274, method_68177("minecraft:potatoes", field_57506), method_68177("minecraft:potatoes", field_57506));
        putStates(2275, method_68177("minecraft:potatoes", field_57116), method_68177("minecraft:potatoes", field_57116));
        putStates(2276, method_68177("minecraft:potatoes", field_57117), method_68177("minecraft:potatoes", field_57117));
        putStates(2277, method_68177("minecraft:potatoes", field_57118), method_68177("minecraft:potatoes", field_57118));
        putStates(2278, method_68177("minecraft:potatoes", field_57119), method_68177("minecraft:potatoes", field_57119));
        putStates(2279, method_68177("minecraft:potatoes", field_57120), method_68177("minecraft:potatoes", field_57120));
        putStates(2288, method_68177("minecraft:oak_button", field_57179), method_68177("minecraft:wooden_button", field_57144));
        putStates(2289, method_68177("minecraft:oak_button", field_57183), method_68177("minecraft:wooden_button", field_57219));
        putStates(2290, method_68177("minecraft:oak_button", field_57186), method_68177("minecraft:wooden_button", field_57295));
        putStates(2291, method_68177("minecraft:oak_button", field_57185), method_68177("minecraft:wooden_button", field_57213));
        putStates(2292, method_68177("minecraft:oak_button", field_57184), method_68177("minecraft:wooden_button", field_57242));
        putStates(2293, method_68177("minecraft:oak_button", field_57181), method_68177("minecraft:wooden_button", field_57272));
        putStates(2296, method_68177("minecraft:oak_button", field_57180), method_68177("minecraft:wooden_button", field_57145));
        putStates(2297, method_68177("minecraft:oak_button", field_57187), method_68177("minecraft:wooden_button", field_57220));
        putStates(2298, method_68177("minecraft:oak_button", field_57190), method_68177("minecraft:wooden_button", field_57244));
        putStates(2299, method_68177("minecraft:oak_button", field_57189), method_68177("minecraft:wooden_button", field_57214));
        putStates(2300, method_68177("minecraft:oak_button", field_57188), method_68177("minecraft:wooden_button", field_57243));
        putStates(2301, method_68177("minecraft:oak_button", field_57182), method_68177("minecraft:wooden_button", field_57273));
    }

    /**
     * Adds states to flatten from the blocks which had numeric IDs between 144 and 159 before 1.13.
     */
    private static void putStatesFromBlocks144To159() {
        putStates(
            2304,
            method_68177("%%FILTER_ME%%", Map.of("facing", "down", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "down", "nodrop", "false"))
        );
        putStates(
            2305,
            method_68177("%%FILTER_ME%%", Map.of("facing", "up", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "up", "nodrop", "false"))
        );
        putStates(
            2306,
            method_68177("%%FILTER_ME%%", Map.of("facing", "north", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "north", "nodrop", "false"))
        );
        putStates(
            2307,
            method_68177("%%FILTER_ME%%", Map.of("facing", "south", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "south", "nodrop", "false"))
        );
        putStates(
            2308,
            method_68177("%%FILTER_ME%%", Map.of("facing", "west", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "west", "nodrop", "false"))
        );
        putStates(
            2309,
            method_68177("%%FILTER_ME%%", Map.of("facing", "east", "nodrop", "false")),
            method_68177("minecraft:skull", Map.of("facing", "east", "nodrop", "false"))
        );
        putStates(
            2312,
            method_68177("%%FILTER_ME%%", Map.of("facing", "down", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "down", "nodrop", "true"))
        );
        putStates(
            2313,
            method_68177("%%FILTER_ME%%", Map.of("facing", "up", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "up", "nodrop", "true"))
        );
        putStates(
            2314,
            method_68177("%%FILTER_ME%%", Map.of("facing", "north", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "north", "nodrop", "true"))
        );
        putStates(
            2315,
            method_68177("%%FILTER_ME%%", Map.of("facing", "south", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "south", "nodrop", "true"))
        );
        putStates(
            2316,
            method_68177("%%FILTER_ME%%", Map.of("facing", "west", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "west", "nodrop", "true"))
        );
        putStates(
            2317,
            method_68177("%%FILTER_ME%%", Map.of("facing", "east", "nodrop", "true")),
            method_68177("minecraft:skull", Map.of("facing", "east", "nodrop", "true"))
        );
        putStates(2320, method_68177("minecraft:anvil", field_57192), method_68177("minecraft:anvil", Map.of("damage", "0", "facing", "south")));
        putStates(2321, method_68177("minecraft:anvil", field_57274), method_68177("minecraft:anvil", Map.of("damage", "0", "facing", "west")));
        putStates(2322, method_68177("minecraft:anvil", field_57221), method_68177("minecraft:anvil", Map.of("damage", "0", "facing", "north")));
        putStates(2323, method_68177("minecraft:anvil", field_57146), method_68177("minecraft:anvil", Map.of("damage", "0", "facing", "east")));
        putStates(2324, method_68177("minecraft:chipped_anvil", field_57192), method_68177("minecraft:anvil", Map.of("damage", "1", "facing", "south")));
        putStates(2325, method_68177("minecraft:chipped_anvil", field_57274), method_68177("minecraft:anvil", Map.of("damage", "1", "facing", "west")));
        putStates(2326, method_68177("minecraft:chipped_anvil", field_57221), method_68177("minecraft:anvil", Map.of("damage", "1", "facing", "north")));
        putStates(2327, method_68177("minecraft:chipped_anvil", field_57146), method_68177("minecraft:anvil", Map.of("damage", "1", "facing", "east")));
        putStates(2328, method_68177("minecraft:damaged_anvil", field_57192), method_68177("minecraft:anvil", Map.of("damage", "2", "facing", "south")));
        putStates(2329, method_68177("minecraft:damaged_anvil", field_57274), method_68177("minecraft:anvil", Map.of("damage", "2", "facing", "west")));
        putStates(2330, method_68177("minecraft:damaged_anvil", field_57221), method_68177("minecraft:anvil", Map.of("damage", "2", "facing", "north")));
        putStates(2331, method_68177("minecraft:damaged_anvil", field_57146), method_68177("minecraft:anvil", Map.of("damage", "2", "facing", "east")));
        putStates(
            2338, method_68177("minecraft:trapped_chest", Map.of("facing", "north", "type", "single")), method_68177("minecraft:trapped_chest", field_57221)
        );
        putStates(
            2339, method_68177("minecraft:trapped_chest", Map.of("facing", "south", "type", "single")), method_68177("minecraft:trapped_chest", field_57192)
        );
        putStates(
            2340, method_68177("minecraft:trapped_chest", Map.of("facing", "west", "type", "single")), method_68177("minecraft:trapped_chest", field_57274)
        );
        putStates(
            2341, method_68177("minecraft:trapped_chest", Map.of("facing", "east", "type", "single")), method_68177("minecraft:trapped_chest", field_57146)
        );
        putStates(
            2352, method_68177("minecraft:light_weighted_pressure_plate", field_57436), method_68177("minecraft:light_weighted_pressure_plate", field_57436)
        );
        putStates(
            2353, method_68177("minecraft:light_weighted_pressure_plate", field_57437), method_68177("minecraft:light_weighted_pressure_plate", field_57437)
        );
        putStates(
            2354, method_68177("minecraft:light_weighted_pressure_plate", field_57444), method_68177("minecraft:light_weighted_pressure_plate", field_57444)
        );
        putStates(
            2355, method_68177("minecraft:light_weighted_pressure_plate", field_57445), method_68177("minecraft:light_weighted_pressure_plate", field_57445)
        );
        putStates(
            2356, method_68177("minecraft:light_weighted_pressure_plate", field_57446), method_68177("minecraft:light_weighted_pressure_plate", field_57446)
        );
        putStates(
            2357, method_68177("minecraft:light_weighted_pressure_plate", field_57447), method_68177("minecraft:light_weighted_pressure_plate", field_57447)
        );
        putStates(
            2358, method_68177("minecraft:light_weighted_pressure_plate", field_57448), method_68177("minecraft:light_weighted_pressure_plate", field_57448)
        );
        putStates(
            2359, method_68177("minecraft:light_weighted_pressure_plate", field_57449), method_68177("minecraft:light_weighted_pressure_plate", field_57449)
        );
        putStates(
            2360, method_68177("minecraft:light_weighted_pressure_plate", field_57450), method_68177("minecraft:light_weighted_pressure_plate", field_57450)
        );
        putStates(
            2361, method_68177("minecraft:light_weighted_pressure_plate", field_57451), method_68177("minecraft:light_weighted_pressure_plate", field_57451)
        );
        putStates(
            2362, method_68177("minecraft:light_weighted_pressure_plate", field_57438), method_68177("minecraft:light_weighted_pressure_plate", field_57438)
        );
        putStates(
            2363, method_68177("minecraft:light_weighted_pressure_plate", field_57439), method_68177("minecraft:light_weighted_pressure_plate", field_57439)
        );
        putStates(
            2364, method_68177("minecraft:light_weighted_pressure_plate", field_57440), method_68177("minecraft:light_weighted_pressure_plate", field_57440)
        );
        putStates(
            2365, method_68177("minecraft:light_weighted_pressure_plate", field_57441), method_68177("minecraft:light_weighted_pressure_plate", field_57441)
        );
        putStates(
            2366, method_68177("minecraft:light_weighted_pressure_plate", field_57442), method_68177("minecraft:light_weighted_pressure_plate", field_57442)
        );
        putStates(
            2367, method_68177("minecraft:light_weighted_pressure_plate", field_57443), method_68177("minecraft:light_weighted_pressure_plate", field_57443)
        );
        putStates(
            2368, method_68177("minecraft:heavy_weighted_pressure_plate", field_57436), method_68177("minecraft:heavy_weighted_pressure_plate", field_57436)
        );
        putStates(
            2369, method_68177("minecraft:heavy_weighted_pressure_plate", field_57437), method_68177("minecraft:heavy_weighted_pressure_plate", field_57437)
        );
        putStates(
            2370, method_68177("minecraft:heavy_weighted_pressure_plate", field_57444), method_68177("minecraft:heavy_weighted_pressure_plate", field_57444)
        );
        putStates(
            2371, method_68177("minecraft:heavy_weighted_pressure_plate", field_57445), method_68177("minecraft:heavy_weighted_pressure_plate", field_57445)
        );
        putStates(
            2372, method_68177("minecraft:heavy_weighted_pressure_plate", field_57446), method_68177("minecraft:heavy_weighted_pressure_plate", field_57446)
        );
        putStates(
            2373, method_68177("minecraft:heavy_weighted_pressure_plate", field_57447), method_68177("minecraft:heavy_weighted_pressure_plate", field_57447)
        );
        putStates(
            2374, method_68177("minecraft:heavy_weighted_pressure_plate", field_57448), method_68177("minecraft:heavy_weighted_pressure_plate", field_57448)
        );
        putStates(
            2375, method_68177("minecraft:heavy_weighted_pressure_plate", field_57449), method_68177("minecraft:heavy_weighted_pressure_plate", field_57449)
        );
        putStates(
            2376, method_68177("minecraft:heavy_weighted_pressure_plate", field_57450), method_68177("minecraft:heavy_weighted_pressure_plate", field_57450)
        );
        putStates(
            2377, method_68177("minecraft:heavy_weighted_pressure_plate", field_57451), method_68177("minecraft:heavy_weighted_pressure_plate", field_57451)
        );
        putStates(
            2378, method_68177("minecraft:heavy_weighted_pressure_plate", field_57438), method_68177("minecraft:heavy_weighted_pressure_plate", field_57438)
        );
        putStates(
            2379, method_68177("minecraft:heavy_weighted_pressure_plate", field_57439), method_68177("minecraft:heavy_weighted_pressure_plate", field_57439)
        );
        putStates(
            2380, method_68177("minecraft:heavy_weighted_pressure_plate", field_57440), method_68177("minecraft:heavy_weighted_pressure_plate", field_57440)
        );
        putStates(
            2381, method_68177("minecraft:heavy_weighted_pressure_plate", field_57441), method_68177("minecraft:heavy_weighted_pressure_plate", field_57441)
        );
        putStates(
            2382, method_68177("minecraft:heavy_weighted_pressure_plate", field_57442), method_68177("minecraft:heavy_weighted_pressure_plate", field_57442)
        );
        putStates(
            2383, method_68177("minecraft:heavy_weighted_pressure_plate", field_57443), method_68177("minecraft:heavy_weighted_pressure_plate", field_57443)
        );
        putStates(2384, method_68177("minecraft:comparator", field_57352), method_68177("minecraft:unpowered_comparator", field_57352));
        putStates(2385, method_68177("minecraft:comparator", field_57353), method_68177("minecraft:unpowered_comparator", field_57353));
        putStates(2386, method_68177("minecraft:comparator", field_57351), method_68177("minecraft:unpowered_comparator", field_57351));
        putStates(2387, method_68177("minecraft:comparator", field_57350), method_68177("minecraft:unpowered_comparator", field_57350));
        putStates(2388, method_68177("minecraft:comparator", field_57356), method_68177("minecraft:unpowered_comparator", field_57356));
        putStates(2389, method_68177("minecraft:comparator", field_57357), method_68177("minecraft:unpowered_comparator", field_57357));
        putStates(2390, method_68177("minecraft:comparator", field_57355), method_68177("minecraft:unpowered_comparator", field_57355));
        putStates(2391, method_68177("minecraft:comparator", field_57354), method_68177("minecraft:unpowered_comparator", field_57354));
        putStates(2392, method_68177("minecraft:comparator", field_57430), method_68177("minecraft:unpowered_comparator", field_57430));
        putStates(2393, method_68177("minecraft:comparator", field_57431), method_68177("minecraft:unpowered_comparator", field_57431));
        putStates(2394, method_68177("minecraft:comparator", field_57429), method_68177("minecraft:unpowered_comparator", field_57429));
        putStates(2395, method_68177("minecraft:comparator", field_57428), method_68177("minecraft:unpowered_comparator", field_57428));
        putStates(2396, method_68177("minecraft:comparator", field_57434), method_68177("minecraft:unpowered_comparator", field_57434));
        putStates(2397, method_68177("minecraft:comparator", field_57435), method_68177("minecraft:unpowered_comparator", field_57435));
        putStates(2398, method_68177("minecraft:comparator", field_57433), method_68177("minecraft:unpowered_comparator", field_57433));
        putStates(2399, method_68177("minecraft:comparator", field_57432), method_68177("minecraft:unpowered_comparator", field_57432));
        putStates(2400, method_68177("minecraft:comparator", field_57352), method_68177("minecraft:powered_comparator", field_57352));
        putStates(2401, method_68177("minecraft:comparator", field_57353), method_68177("minecraft:powered_comparator", field_57353));
        putStates(2402, method_68177("minecraft:comparator", field_57351), method_68177("minecraft:powered_comparator", field_57351));
        putStates(2403, method_68177("minecraft:comparator", field_57350), method_68177("minecraft:powered_comparator", field_57350));
        putStates(2404, method_68177("minecraft:comparator", field_57356), method_68177("minecraft:powered_comparator", field_57356));
        putStates(2405, method_68177("minecraft:comparator", field_57357), method_68177("minecraft:powered_comparator", field_57357));
        putStates(2406, method_68177("minecraft:comparator", field_57355), method_68177("minecraft:powered_comparator", field_57355));
        putStates(2407, method_68177("minecraft:comparator", field_57354), method_68177("minecraft:powered_comparator", field_57354));
        putStates(2408, method_68177("minecraft:comparator", field_57430), method_68177("minecraft:powered_comparator", field_57430));
        putStates(2409, method_68177("minecraft:comparator", field_57431), method_68177("minecraft:powered_comparator", field_57431));
        putStates(2410, method_68177("minecraft:comparator", field_57429), method_68177("minecraft:powered_comparator", field_57429));
        putStates(2411, method_68177("minecraft:comparator", field_57428), method_68177("minecraft:powered_comparator", field_57428));
        putStates(2412, method_68177("minecraft:comparator", field_57434), method_68177("minecraft:powered_comparator", field_57434));
        putStates(2413, method_68177("minecraft:comparator", field_57435), method_68177("minecraft:powered_comparator", field_57435));
        putStates(2414, method_68177("minecraft:comparator", field_57433), method_68177("minecraft:powered_comparator", field_57433));
        putStates(2415, method_68177("minecraft:comparator", field_57432), method_68177("minecraft:powered_comparator", field_57432));
        putStates(
            2416,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "0")),
            method_68177("minecraft:daylight_detector", field_57436)
        );
        putStates(
            2417,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "1")),
            method_68177("minecraft:daylight_detector", field_57437)
        );
        putStates(
            2418,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "2")),
            method_68177("minecraft:daylight_detector", field_57444)
        );
        putStates(
            2419,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "3")),
            method_68177("minecraft:daylight_detector", field_57445)
        );
        putStates(
            2420,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "4")),
            method_68177("minecraft:daylight_detector", field_57446)
        );
        putStates(
            2421,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "5")),
            method_68177("minecraft:daylight_detector", field_57447)
        );
        putStates(
            2422,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "6")),
            method_68177("minecraft:daylight_detector", field_57448)
        );
        putStates(
            2423,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "7")),
            method_68177("minecraft:daylight_detector", field_57449)
        );
        putStates(
            2424,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "8")),
            method_68177("minecraft:daylight_detector", field_57450)
        );
        putStates(
            2425,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "9")),
            method_68177("minecraft:daylight_detector", field_57451)
        );
        putStates(
            2426,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "10")),
            method_68177("minecraft:daylight_detector", field_57438)
        );
        putStates(
            2427,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "11")),
            method_68177("minecraft:daylight_detector", field_57439)
        );
        putStates(
            2428,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "12")),
            method_68177("minecraft:daylight_detector", field_57440)
        );
        putStates(
            2429,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "13")),
            method_68177("minecraft:daylight_detector", field_57441)
        );
        putStates(
            2430,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "14")),
            method_68177("minecraft:daylight_detector", field_57442)
        );
        putStates(
            2431,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "false", "power", "15")),
            method_68177("minecraft:daylight_detector", field_57443)
        );
        putStates(2432, method_68178("minecraft:redstone_block"), method_68178("minecraft:redstone_block"));
        putStates(2448, method_68178("minecraft:nether_quartz_ore"), method_68178("minecraft:quartz_ore"));
        putStates(
            2464,
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "down")),
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "down"))
        );
        putStates(
            2466,
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "north")),
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "north"))
        );
        putStates(
            2467,
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "south")),
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "south"))
        );
        putStates(
            2468,
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "west")),
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "west"))
        );
        putStates(
            2469,
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "east")),
            method_68177("minecraft:hopper", Map.of("enabled", "true", "facing", "east"))
        );
        putStates(
            2472,
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "down")),
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "down"))
        );
        putStates(
            2474,
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "north")),
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "north"))
        );
        putStates(
            2475,
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "south")),
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "south"))
        );
        putStates(
            2476,
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "west")),
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "west"))
        );
        putStates(
            2477,
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "east")),
            method_68177("minecraft:hopper", Map.of("enabled", "false", "facing", "east"))
        );
        putStates(2480, method_68178("minecraft:quartz_block"), method_68177("minecraft:quartz_block", Map.of("variant", "default")));
        putStates(2481, method_68178("minecraft:chiseled_quartz_block"), method_68177("minecraft:quartz_block", Map.of("variant", "chiseled")));
        putStates(2482, method_68177("minecraft:quartz_pillar", field_57124), method_68177("minecraft:quartz_block", Map.of("variant", "lines_y")));
        putStates(2483, method_68177("minecraft:quartz_pillar", field_57123), method_68177("minecraft:quartz_block", Map.of("variant", "lines_x")));
        putStates(2484, method_68177("minecraft:quartz_pillar", field_57125), method_68177("minecraft:quartz_block", Map.of("variant", "lines_z")));
        putStates(
            2496,
            method_68177("minecraft:quartz_stairs", field_57269),
            method_68177("minecraft:quartz_stairs", field_57253),
            method_68177("minecraft:quartz_stairs", field_57257),
            method_68177("minecraft:quartz_stairs", field_57261),
            method_68177("minecraft:quartz_stairs", field_57265),
            method_68177("minecraft:quartz_stairs", field_57269)
        );
        putStates(
            2497,
            method_68177("minecraft:quartz_stairs", field_57324),
            method_68177("minecraft:quartz_stairs", field_57256),
            method_68177("minecraft:quartz_stairs", field_57260),
            method_68177("minecraft:quartz_stairs", field_57264),
            method_68177("minecraft:quartz_stairs", field_57268),
            method_68177("minecraft:quartz_stairs", field_57324)
        );
        putStates(
            2498,
            method_68177("minecraft:quartz_stairs", field_57323),
            method_68177("minecraft:quartz_stairs", field_57255),
            method_68177("minecraft:quartz_stairs", field_57259),
            method_68177("minecraft:quartz_stairs", field_57263),
            method_68177("minecraft:quartz_stairs", field_57267),
            method_68177("minecraft:quartz_stairs", field_57323)
        );
        putStates(
            2499,
            method_68177("minecraft:quartz_stairs", field_57322),
            method_68177("minecraft:quartz_stairs", field_57254),
            method_68177("minecraft:quartz_stairs", field_57258),
            method_68177("minecraft:quartz_stairs", field_57262),
            method_68177("minecraft:quartz_stairs", field_57266),
            method_68177("minecraft:quartz_stairs", field_57322)
        );
        putStates(
            2500,
            method_68177("minecraft:quartz_stairs", field_57298),
            method_68177("minecraft:quartz_stairs", field_57334),
            method_68177("minecraft:quartz_stairs", field_57338),
            method_68177("minecraft:quartz_stairs", field_57342),
            method_68177("minecraft:quartz_stairs", field_57346),
            method_68177("minecraft:quartz_stairs", field_57298)
        );
        putStates(
            2501,
            method_68177("minecraft:quartz_stairs", field_57301),
            method_68177("minecraft:quartz_stairs", field_57337),
            method_68177("minecraft:quartz_stairs", field_57341),
            method_68177("minecraft:quartz_stairs", field_57345),
            method_68177("minecraft:quartz_stairs", field_57297),
            method_68177("minecraft:quartz_stairs", field_57301)
        );
        putStates(
            2502,
            method_68177("minecraft:quartz_stairs", field_57300),
            method_68177("minecraft:quartz_stairs", field_57336),
            method_68177("minecraft:quartz_stairs", field_57340),
            method_68177("minecraft:quartz_stairs", field_57344),
            method_68177("minecraft:quartz_stairs", field_57296),
            method_68177("minecraft:quartz_stairs", field_57300)
        );
        putStates(
            2503,
            method_68177("minecraft:quartz_stairs", field_57299),
            method_68177("minecraft:quartz_stairs", field_57335),
            method_68177("minecraft:quartz_stairs", field_57339),
            method_68177("minecraft:quartz_stairs", field_57343),
            method_68177("minecraft:quartz_stairs", field_57347),
            method_68177("minecraft:quartz_stairs", field_57299)
        );
        putStates(2512, method_68177("minecraft:activator_rail", field_57426), method_68177("minecraft:activator_rail", field_57426));
        putStates(2513, method_68177("minecraft:activator_rail", field_57424), method_68177("minecraft:activator_rail", field_57424));
        putStates(2514, method_68177("minecraft:activator_rail", field_57416), method_68177("minecraft:activator_rail", field_57416));
        putStates(2515, method_68177("minecraft:activator_rail", field_57422), method_68177("minecraft:activator_rail", field_57422));
        putStates(2516, method_68177("minecraft:activator_rail", field_57418), method_68177("minecraft:activator_rail", field_57418));
        putStates(2517, method_68177("minecraft:activator_rail", field_57420), method_68177("minecraft:activator_rail", field_57420));
        putStates(2520, method_68177("minecraft:activator_rail", field_57464), method_68177("minecraft:activator_rail", field_57464));
        putStates(2521, method_68177("minecraft:activator_rail", field_57425), method_68177("minecraft:activator_rail", field_57425));
        putStates(2522, method_68177("minecraft:activator_rail", field_57417), method_68177("minecraft:activator_rail", field_57417));
        putStates(2523, method_68177("minecraft:activator_rail", field_57423), method_68177("minecraft:activator_rail", field_57423));
        putStates(2524, method_68177("minecraft:activator_rail", field_57419), method_68177("minecraft:activator_rail", field_57419));
        putStates(2525, method_68177("minecraft:activator_rail", field_57421), method_68177("minecraft:activator_rail", field_57421));
        putStates(2528, method_68177("minecraft:dropper", field_57468), method_68177("minecraft:dropper", field_57468));
        putStates(2529, method_68177("minecraft:dropper", field_57472), method_68177("minecraft:dropper", field_57472));
        putStates(2530, method_68177("minecraft:dropper", field_57470), method_68177("minecraft:dropper", field_57470));
        putStates(2531, method_68177("minecraft:dropper", field_57471), method_68177("minecraft:dropper", field_57471));
        putStates(2532, method_68177("minecraft:dropper", field_57473), method_68177("minecraft:dropper", field_57473));
        putStates(2533, method_68177("minecraft:dropper", field_57469), method_68177("minecraft:dropper", field_57469));
        putStates(2536, method_68177("minecraft:dropper", field_57474), method_68177("minecraft:dropper", field_57474));
        putStates(2537, method_68177("minecraft:dropper", field_57478), method_68177("minecraft:dropper", field_57478));
        putStates(2538, method_68177("minecraft:dropper", field_57476), method_68177("minecraft:dropper", field_57476));
        putStates(2539, method_68177("minecraft:dropper", field_57477), method_68177("minecraft:dropper", field_57477));
        putStates(2540, method_68177("minecraft:dropper", field_57479), method_68177("minecraft:dropper", field_57479));
        putStates(2541, method_68177("minecraft:dropper", field_57475), method_68177("minecraft:dropper", field_57475));
        putStates(2544, method_68178("minecraft:white_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57170));
        putStates(2545, method_68178("minecraft:orange_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57139));
        putStates(2546, method_68178("minecraft:magenta_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57138));
        putStates(2547, method_68178("minecraft:light_blue_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57136));
        putStates(2548, method_68178("minecraft:yellow_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57171));
        putStates(2549, method_68178("minecraft:lime_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57137));
        putStates(2550, method_68178("minecraft:pink_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57166));
        putStates(2551, method_68178("minecraft:gray_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57134));
        putStates(2552, method_68178("minecraft:light_gray_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57169));
        putStates(2553, method_68178("minecraft:cyan_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57133));
        putStates(2554, method_68178("minecraft:purple_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57167));
        putStates(2555, method_68178("minecraft:blue_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57131));
        putStates(2556, method_68178("minecraft:brown_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57132));
        putStates(2557, method_68178("minecraft:green_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57135));
        putStates(2558, method_68178("minecraft:red_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57168));
        putStates(2559, method_68178("minecraft:black_terracotta"), method_68177("minecraft:stained_hardened_clay", field_57130));
    }

    private static void method_68181() {
        putStates(
            2560,
            method_68177("minecraft:white_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "white", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2561,
            method_68177("minecraft:orange_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "orange", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2562,
            method_68177("minecraft:magenta_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "magenta", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2563,
            method_68177("minecraft:light_blue_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "light_blue", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2564,
            method_68177("minecraft:yellow_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "yellow", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2565,
            method_68177("minecraft:lime_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "lime", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2566,
            method_68177("minecraft:pink_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "pink", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2567,
            method_68177("minecraft:gray_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "gray", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2568,
            method_68177("minecraft:light_gray_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "silver", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2569,
            method_68177("minecraft:cyan_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "cyan", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2570,
            method_68177("minecraft:purple_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "purple", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2571,
            method_68177("minecraft:blue_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "blue", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2572,
            method_68177("minecraft:brown_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "brown", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2573,
            method_68177("minecraft:green_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "green", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2574,
            method_68177("minecraft:red_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "red", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2575,
            method_68177("minecraft:black_stained_glass_pane", field_57484),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "false", "north", "true", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "false", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "false", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "false", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "false", "south", "true", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "true", "south", "false", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "true", "south", "false", "west", "true")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "true", "south", "true", "west", "false")),
            method_68177("minecraft:stained_glass_pane", Map.of("color", "black", "east", "true", "north", "true", "south", "true", "west", "true"))
        );
        putStates(
            2576,
            method_68177("minecraft:acacia_leaves", field_57127),
            method_68177("minecraft:leaves2", Map.of("check_decay", "false", "decayable", "true", "variant", "acacia"))
        );
        putStates(
            2577,
            method_68177("minecraft:dark_oak_leaves", field_57127),
            method_68177("minecraft:leaves2", Map.of("check_decay", "false", "decayable", "true", "variant", "dark_oak"))
        );
        putStates(
            2580,
            method_68177("minecraft:acacia_leaves", field_57126),
            method_68177("minecraft:leaves2", Map.of("check_decay", "false", "decayable", "false", "variant", "acacia"))
        );
        putStates(
            2581,
            method_68177("minecraft:dark_oak_leaves", field_57126),
            method_68177("minecraft:leaves2", Map.of("check_decay", "false", "decayable", "false", "variant", "dark_oak"))
        );
        putStates(
            2584,
            method_68177("minecraft:acacia_leaves", field_57129),
            method_68177("minecraft:leaves2", Map.of("check_decay", "true", "decayable", "true", "variant", "acacia"))
        );
        putStates(
            2585,
            method_68177("minecraft:dark_oak_leaves", field_57129),
            method_68177("minecraft:leaves2", Map.of("check_decay", "true", "decayable", "true", "variant", "dark_oak"))
        );
        putStates(
            2588,
            method_68177("minecraft:acacia_leaves", field_57128),
            method_68177("minecraft:leaves2", Map.of("check_decay", "true", "decayable", "false", "variant", "acacia"))
        );
        putStates(
            2589,
            method_68177("minecraft:dark_oak_leaves", field_57128),
            method_68177("minecraft:leaves2", Map.of("check_decay", "true", "decayable", "false", "variant", "dark_oak"))
        );
        putStates(2592, method_68177("minecraft:acacia_log", field_57124), method_68177("minecraft:log2", Map.of("axis", "y", "variant", "acacia")));
        putStates(2593, method_68177("minecraft:dark_oak_log", field_57124), method_68177("minecraft:log2", Map.of("axis", "y", "variant", "dark_oak")));
        putStates(2596, method_68177("minecraft:acacia_log", field_57123), method_68177("minecraft:log2", Map.of("axis", "x", "variant", "acacia")));
        putStates(2597, method_68177("minecraft:dark_oak_log", field_57123), method_68177("minecraft:log2", Map.of("axis", "x", "variant", "dark_oak")));
        putStates(2600, method_68177("minecraft:acacia_log", field_57125), method_68177("minecraft:log2", Map.of("axis", "z", "variant", "acacia")));
        putStates(2601, method_68177("minecraft:dark_oak_log", field_57125), method_68177("minecraft:log2", Map.of("axis", "z", "variant", "dark_oak")));
        putStates(2604, method_68178("minecraft:acacia_bark"), method_68177("minecraft:log2", Map.of("axis", "none", "variant", "acacia")));
        putStates(2605, method_68178("minecraft:dark_oak_bark"), method_68177("minecraft:log2", Map.of("axis", "none", "variant", "dark_oak")));
        putStates(
            2608,
            method_68177("minecraft:acacia_stairs", field_57269),
            method_68177("minecraft:acacia_stairs", field_57253),
            method_68177("minecraft:acacia_stairs", field_57257),
            method_68177("minecraft:acacia_stairs", field_57261),
            method_68177("minecraft:acacia_stairs", field_57265),
            method_68177("minecraft:acacia_stairs", field_57269)
        );
        putStates(
            2609,
            method_68177("minecraft:acacia_stairs", field_57324),
            method_68177("minecraft:acacia_stairs", field_57256),
            method_68177("minecraft:acacia_stairs", field_57260),
            method_68177("minecraft:acacia_stairs", field_57264),
            method_68177("minecraft:acacia_stairs", field_57268),
            method_68177("minecraft:acacia_stairs", field_57324)
        );
        putStates(
            2610,
            method_68177("minecraft:acacia_stairs", field_57323),
            method_68177("minecraft:acacia_stairs", field_57255),
            method_68177("minecraft:acacia_stairs", field_57259),
            method_68177("minecraft:acacia_stairs", field_57263),
            method_68177("minecraft:acacia_stairs", field_57267),
            method_68177("minecraft:acacia_stairs", field_57323)
        );
        putStates(
            2611,
            method_68177("minecraft:acacia_stairs", field_57322),
            method_68177("minecraft:acacia_stairs", field_57254),
            method_68177("minecraft:acacia_stairs", field_57258),
            method_68177("minecraft:acacia_stairs", field_57262),
            method_68177("minecraft:acacia_stairs", field_57266),
            method_68177("minecraft:acacia_stairs", field_57322)
        );
        putStates(
            2612,
            method_68177("minecraft:acacia_stairs", field_57298),
            method_68177("minecraft:acacia_stairs", field_57334),
            method_68177("minecraft:acacia_stairs", field_57338),
            method_68177("minecraft:acacia_stairs", field_57342),
            method_68177("minecraft:acacia_stairs", field_57346),
            method_68177("minecraft:acacia_stairs", field_57298)
        );
        putStates(
            2613,
            method_68177("minecraft:acacia_stairs", field_57301),
            method_68177("minecraft:acacia_stairs", field_57337),
            method_68177("minecraft:acacia_stairs", field_57341),
            method_68177("minecraft:acacia_stairs", field_57345),
            method_68177("minecraft:acacia_stairs", field_57297),
            method_68177("minecraft:acacia_stairs", field_57301)
        );
        putStates(
            2614,
            method_68177("minecraft:acacia_stairs", field_57300),
            method_68177("minecraft:acacia_stairs", field_57336),
            method_68177("minecraft:acacia_stairs", field_57340),
            method_68177("minecraft:acacia_stairs", field_57344),
            method_68177("minecraft:acacia_stairs", field_57296),
            method_68177("minecraft:acacia_stairs", field_57300)
        );
        putStates(
            2615,
            method_68177("minecraft:acacia_stairs", field_57299),
            method_68177("minecraft:acacia_stairs", field_57335),
            method_68177("minecraft:acacia_stairs", field_57339),
            method_68177("minecraft:acacia_stairs", field_57343),
            method_68177("minecraft:acacia_stairs", field_57347),
            method_68177("minecraft:acacia_stairs", field_57299)
        );
        putStates(
            2624,
            method_68177("minecraft:dark_oak_stairs", field_57269),
            method_68177("minecraft:dark_oak_stairs", field_57253),
            method_68177("minecraft:dark_oak_stairs", field_57257),
            method_68177("minecraft:dark_oak_stairs", field_57261),
            method_68177("minecraft:dark_oak_stairs", field_57265),
            method_68177("minecraft:dark_oak_stairs", field_57269)
        );
        putStates(
            2625,
            method_68177("minecraft:dark_oak_stairs", field_57324),
            method_68177("minecraft:dark_oak_stairs", field_57256),
            method_68177("minecraft:dark_oak_stairs", field_57260),
            method_68177("minecraft:dark_oak_stairs", field_57264),
            method_68177("minecraft:dark_oak_stairs", field_57268),
            method_68177("minecraft:dark_oak_stairs", field_57324)
        );
        putStates(
            2626,
            method_68177("minecraft:dark_oak_stairs", field_57323),
            method_68177("minecraft:dark_oak_stairs", field_57255),
            method_68177("minecraft:dark_oak_stairs", field_57259),
            method_68177("minecraft:dark_oak_stairs", field_57263),
            method_68177("minecraft:dark_oak_stairs", field_57267),
            method_68177("minecraft:dark_oak_stairs", field_57323)
        );
        putStates(
            2627,
            method_68177("minecraft:dark_oak_stairs", field_57322),
            method_68177("minecraft:dark_oak_stairs", field_57254),
            method_68177("minecraft:dark_oak_stairs", field_57258),
            method_68177("minecraft:dark_oak_stairs", field_57262),
            method_68177("minecraft:dark_oak_stairs", field_57266),
            method_68177("minecraft:dark_oak_stairs", field_57322)
        );
        putStates(
            2628,
            method_68177("minecraft:dark_oak_stairs", field_57298),
            method_68177("minecraft:dark_oak_stairs", field_57334),
            method_68177("minecraft:dark_oak_stairs", field_57338),
            method_68177("minecraft:dark_oak_stairs", field_57342),
            method_68177("minecraft:dark_oak_stairs", field_57346),
            method_68177("minecraft:dark_oak_stairs", field_57298)
        );
        putStates(
            2629,
            method_68177("minecraft:dark_oak_stairs", field_57301),
            method_68177("minecraft:dark_oak_stairs", field_57337),
            method_68177("minecraft:dark_oak_stairs", field_57341),
            method_68177("minecraft:dark_oak_stairs", field_57345),
            method_68177("minecraft:dark_oak_stairs", field_57297),
            method_68177("minecraft:dark_oak_stairs", field_57301)
        );
        putStates(
            2630,
            method_68177("minecraft:dark_oak_stairs", field_57300),
            method_68177("minecraft:dark_oak_stairs", field_57336),
            method_68177("minecraft:dark_oak_stairs", field_57340),
            method_68177("minecraft:dark_oak_stairs", field_57344),
            method_68177("minecraft:dark_oak_stairs", field_57296),
            method_68177("minecraft:dark_oak_stairs", field_57300)
        );
        putStates(
            2631,
            method_68177("minecraft:dark_oak_stairs", field_57299),
            method_68177("minecraft:dark_oak_stairs", field_57335),
            method_68177("minecraft:dark_oak_stairs", field_57339),
            method_68177("minecraft:dark_oak_stairs", field_57343),
            method_68177("minecraft:dark_oak_stairs", field_57347),
            method_68177("minecraft:dark_oak_stairs", field_57299)
        );
        putStates(2640, method_68178("minecraft:slime_block"), method_68178("minecraft:slime"));
        putStates(2656, method_68178("minecraft:barrier"), method_68178("minecraft:barrier"));
        putStates(2672, method_68177("minecraft:iron_trapdoor", field_57246), method_68177("minecraft:iron_trapdoor", field_57246));
        putStates(2673, method_68177("minecraft:iron_trapdoor", field_57247), method_68177("minecraft:iron_trapdoor", field_57247));
        putStates(2674, method_68177("minecraft:iron_trapdoor", field_57248), method_68177("minecraft:iron_trapdoor", field_57248));
        putStates(2675, method_68177("minecraft:iron_trapdoor", field_57245), method_68177("minecraft:iron_trapdoor", field_57245));
        putStates(2676, method_68177("minecraft:iron_trapdoor", field_57250), method_68177("minecraft:iron_trapdoor", field_57250));
        putStates(2677, method_68177("minecraft:iron_trapdoor", field_57251), method_68177("minecraft:iron_trapdoor", field_57251));
        putStates(2678, method_68177("minecraft:iron_trapdoor", field_57252), method_68177("minecraft:iron_trapdoor", field_57252));
        putStates(2679, method_68177("minecraft:iron_trapdoor", field_57249), method_68177("minecraft:iron_trapdoor", field_57249));
        putStates(2680, method_68177("minecraft:iron_trapdoor", field_57327), method_68177("minecraft:iron_trapdoor", field_57327));
        putStates(2681, method_68177("minecraft:iron_trapdoor", field_57328), method_68177("minecraft:iron_trapdoor", field_57328));
        putStates(2682, method_68177("minecraft:iron_trapdoor", field_57329), method_68177("minecraft:iron_trapdoor", field_57329));
        putStates(2683, method_68177("minecraft:iron_trapdoor", field_57326), method_68177("minecraft:iron_trapdoor", field_57326));
        putStates(2684, method_68177("minecraft:iron_trapdoor", field_57331), method_68177("minecraft:iron_trapdoor", field_57331));
        putStates(2685, method_68177("minecraft:iron_trapdoor", field_57332), method_68177("minecraft:iron_trapdoor", field_57332));
        putStates(2686, method_68177("minecraft:iron_trapdoor", field_57333), method_68177("minecraft:iron_trapdoor", field_57333));
        putStates(2687, method_68177("minecraft:iron_trapdoor", field_57330), method_68177("minecraft:iron_trapdoor", field_57330));
        putStates(2688, method_68178("minecraft:prismarine"), method_68177("minecraft:prismarine", Map.of("variant", "prismarine")));
        putStates(2689, method_68178("minecraft:prismarine_bricks"), method_68177("minecraft:prismarine", Map.of("variant", "prismarine_bricks")));
        putStates(2690, method_68178("minecraft:dark_prismarine"), method_68177("minecraft:prismarine", Map.of("variant", "dark_prismarine")));
        putStates(2704, method_68178("minecraft:sea_lantern"), method_68178("minecraft:sea_lantern"));
        putStates(2720, method_68177("minecraft:hay_block", field_57124), method_68177("minecraft:hay_block", field_57124));
        putStates(2724, method_68177("minecraft:hay_block", field_57123), method_68177("minecraft:hay_block", field_57123));
        putStates(2728, method_68177("minecraft:hay_block", field_57125), method_68177("minecraft:hay_block", field_57125));
        putStates(2736, method_68178("minecraft:white_carpet"), method_68177("minecraft:carpet", field_57170));
        putStates(2737, method_68178("minecraft:orange_carpet"), method_68177("minecraft:carpet", field_57139));
        putStates(2738, method_68178("minecraft:magenta_carpet"), method_68177("minecraft:carpet", field_57138));
        putStates(2739, method_68178("minecraft:light_blue_carpet"), method_68177("minecraft:carpet", field_57136));
        putStates(2740, method_68178("minecraft:yellow_carpet"), method_68177("minecraft:carpet", field_57171));
        putStates(2741, method_68178("minecraft:lime_carpet"), method_68177("minecraft:carpet", field_57137));
        putStates(2742, method_68178("minecraft:pink_carpet"), method_68177("minecraft:carpet", field_57166));
        putStates(2743, method_68178("minecraft:gray_carpet"), method_68177("minecraft:carpet", field_57134));
        putStates(2744, method_68178("minecraft:light_gray_carpet"), method_68177("minecraft:carpet", field_57169));
        putStates(2745, method_68178("minecraft:cyan_carpet"), method_68177("minecraft:carpet", field_57133));
        putStates(2746, method_68178("minecraft:purple_carpet"), method_68177("minecraft:carpet", field_57167));
        putStates(2747, method_68178("minecraft:blue_carpet"), method_68177("minecraft:carpet", field_57131));
        putStates(2748, method_68178("minecraft:brown_carpet"), method_68177("minecraft:carpet", field_57132));
        putStates(2749, method_68178("minecraft:green_carpet"), method_68177("minecraft:carpet", field_57135));
        putStates(2750, method_68178("minecraft:red_carpet"), method_68177("minecraft:carpet", field_57168));
        putStates(2751, method_68178("minecraft:black_carpet"), method_68177("minecraft:carpet", field_57130));
        putStates(2752, method_68178("minecraft:terracotta"), method_68178("minecraft:hardened_clay"));
        putStates(2768, method_68178("minecraft:coal_block"), method_68178("minecraft:coal_block"));
        putStates(2784, method_68178("minecraft:packed_ice"), method_68178("minecraft:packed_ice"));
        putStates(
            2800,
            method_68177("minecraft:sunflower", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "sunflower"))
        );
        putStates(
            2801,
            method_68177("minecraft:lilac", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "syringa")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "syringa")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "syringa")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "syringa"))
        );
        putStates(
            2802,
            method_68177("minecraft:tall_grass", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "double_grass"))
        );
        putStates(
            2803,
            method_68177("minecraft:large_fern", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "double_fern"))
        );
        putStates(
            2804,
            method_68177("minecraft:rose_bush", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "double_rose"))
        );
        putStates(
            2805,
            method_68177("minecraft:peony", field_57325),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "lower", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "lower", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "lower", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "lower", "variant", "paeonia"))
        );
        putStates(
            2808,
            method_68177("minecraft:peony", field_57302),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "south", "half", "upper", "variant", "syringa"))
        );
        putStates(
            2809,
            method_68177("minecraft:peony", field_57302),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "west", "half", "upper", "variant", "syringa"))
        );
        putStates(
            2810,
            method_68177("minecraft:peony", field_57302),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "north", "half", "upper", "variant", "syringa"))
        );
        putStates(
            2811,
            method_68177("minecraft:peony", field_57302),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "double_fern")),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "double_grass")),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "double_rose")),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "paeonia")),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "sunflower")),
            method_68177("minecraft:double_plant", Map.of("facing", "east", "half", "upper", "variant", "syringa"))
        );
    }

    private static void method_68182() {
        putStates(2816, method_68177("minecraft:white_banner", field_57452), method_68177("minecraft:standing_banner", field_57452));
        putStates(2817, method_68177("minecraft:white_banner", field_57401), method_68177("minecraft:standing_banner", field_57401));
        putStates(2818, method_68177("minecraft:white_banner", field_57408), method_68177("minecraft:standing_banner", field_57408));
        putStates(2819, method_68177("minecraft:white_banner", field_57409), method_68177("minecraft:standing_banner", field_57409));
        putStates(2820, method_68177("minecraft:white_banner", field_57410), method_68177("minecraft:standing_banner", field_57410));
        putStates(2821, method_68177("minecraft:white_banner", field_57411), method_68177("minecraft:standing_banner", field_57411));
        putStates(2822, method_68177("minecraft:white_banner", field_57412), method_68177("minecraft:standing_banner", field_57412));
        putStates(2823, method_68177("minecraft:white_banner", field_57413), method_68177("minecraft:standing_banner", field_57413));
        putStates(2824, method_68177("minecraft:white_banner", field_57414), method_68177("minecraft:standing_banner", field_57414));
        putStates(2825, method_68177("minecraft:white_banner", field_57415), method_68177("minecraft:standing_banner", field_57415));
        putStates(2826, method_68177("minecraft:white_banner", field_57402), method_68177("minecraft:standing_banner", field_57402));
        putStates(2827, method_68177("minecraft:white_banner", field_57403), method_68177("minecraft:standing_banner", field_57403));
        putStates(2828, method_68177("minecraft:white_banner", field_57404), method_68177("minecraft:standing_banner", field_57404));
        putStates(2829, method_68177("minecraft:white_banner", field_57405), method_68177("minecraft:standing_banner", field_57405));
        putStates(2830, method_68177("minecraft:white_banner", field_57406), method_68177("minecraft:standing_banner", field_57406));
        putStates(2831, method_68177("minecraft:white_banner", field_57407), method_68177("minecraft:standing_banner", field_57407));
        putStates(2834, method_68177("minecraft:white_wall_banner", field_57221), method_68177("minecraft:wall_banner", field_57221));
        putStates(2835, method_68177("minecraft:white_wall_banner", field_57192), method_68177("minecraft:wall_banner", field_57192));
        putStates(2836, method_68177("minecraft:white_wall_banner", field_57274), method_68177("minecraft:wall_banner", field_57274));
        putStates(2837, method_68177("minecraft:white_wall_banner", field_57146), method_68177("minecraft:wall_banner", field_57146));
        putStates(
            2848,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "0")),
            method_68177("minecraft:daylight_detector_inverted", field_57436)
        );
        putStates(
            2849,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "1")),
            method_68177("minecraft:daylight_detector_inverted", field_57437)
        );
        putStates(
            2850,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "2")),
            method_68177("minecraft:daylight_detector_inverted", field_57444)
        );
        putStates(
            2851,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "3")),
            method_68177("minecraft:daylight_detector_inverted", field_57445)
        );
        putStates(
            2852,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "4")),
            method_68177("minecraft:daylight_detector_inverted", field_57446)
        );
        putStates(
            2853,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "5")),
            method_68177("minecraft:daylight_detector_inverted", field_57447)
        );
        putStates(
            2854,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "6")),
            method_68177("minecraft:daylight_detector_inverted", field_57448)
        );
        putStates(
            2855,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "7")),
            method_68177("minecraft:daylight_detector_inverted", field_57449)
        );
        putStates(
            2856,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "8")),
            method_68177("minecraft:daylight_detector_inverted", field_57450)
        );
        putStates(
            2857,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "9")),
            method_68177("minecraft:daylight_detector_inverted", field_57451)
        );
        putStates(
            2858,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "10")),
            method_68177("minecraft:daylight_detector_inverted", field_57438)
        );
        putStates(
            2859,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "11")),
            method_68177("minecraft:daylight_detector_inverted", field_57439)
        );
        putStates(
            2860,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "12")),
            method_68177("minecraft:daylight_detector_inverted", field_57440)
        );
        putStates(
            2861,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "13")),
            method_68177("minecraft:daylight_detector_inverted", field_57441)
        );
        putStates(
            2862,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "14")),
            method_68177("minecraft:daylight_detector_inverted", field_57442)
        );
        putStates(
            2863,
            method_68177("minecraft:daylight_detector", Map.of("inverted", "true", "power", "15")),
            method_68177("minecraft:daylight_detector_inverted", field_57443)
        );
        putStates(2864, method_68178("minecraft:red_sandstone"), method_68177("minecraft:red_sandstone", Map.of("type", "red_sandstone")));
        putStates(2865, method_68178("minecraft:chiseled_red_sandstone"), method_68177("minecraft:red_sandstone", Map.of("type", "chiseled_red_sandstone")));
        putStates(2866, method_68178("minecraft:cut_red_sandstone"), method_68177("minecraft:red_sandstone", Map.of("type", "smooth_red_sandstone")));
        putStates(
            2880,
            method_68177("minecraft:red_sandstone_stairs", field_57269),
            method_68177("minecraft:red_sandstone_stairs", field_57253),
            method_68177("minecraft:red_sandstone_stairs", field_57257),
            method_68177("minecraft:red_sandstone_stairs", field_57261),
            method_68177("minecraft:red_sandstone_stairs", field_57265),
            method_68177("minecraft:red_sandstone_stairs", field_57269)
        );
        putStates(
            2881,
            method_68177("minecraft:red_sandstone_stairs", field_57324),
            method_68177("minecraft:red_sandstone_stairs", field_57256),
            method_68177("minecraft:red_sandstone_stairs", field_57260),
            method_68177("minecraft:red_sandstone_stairs", field_57264),
            method_68177("minecraft:red_sandstone_stairs", field_57268),
            method_68177("minecraft:red_sandstone_stairs", field_57324)
        );
        putStates(
            2882,
            method_68177("minecraft:red_sandstone_stairs", field_57323),
            method_68177("minecraft:red_sandstone_stairs", field_57255),
            method_68177("minecraft:red_sandstone_stairs", field_57259),
            method_68177("minecraft:red_sandstone_stairs", field_57263),
            method_68177("minecraft:red_sandstone_stairs", field_57267),
            method_68177("minecraft:red_sandstone_stairs", field_57323)
        );
        putStates(
            2883,
            method_68177("minecraft:red_sandstone_stairs", field_57322),
            method_68177("minecraft:red_sandstone_stairs", field_57254),
            method_68177("minecraft:red_sandstone_stairs", field_57258),
            method_68177("minecraft:red_sandstone_stairs", field_57262),
            method_68177("minecraft:red_sandstone_stairs", field_57266),
            method_68177("minecraft:red_sandstone_stairs", field_57322)
        );
        putStates(
            2884,
            method_68177("minecraft:red_sandstone_stairs", field_57298),
            method_68177("minecraft:red_sandstone_stairs", field_57334),
            method_68177("minecraft:red_sandstone_stairs", field_57338),
            method_68177("minecraft:red_sandstone_stairs", field_57342),
            method_68177("minecraft:red_sandstone_stairs", field_57346),
            method_68177("minecraft:red_sandstone_stairs", field_57298)
        );
        putStates(
            2885,
            method_68177("minecraft:red_sandstone_stairs", field_57301),
            method_68177("minecraft:red_sandstone_stairs", field_57337),
            method_68177("minecraft:red_sandstone_stairs", field_57341),
            method_68177("minecraft:red_sandstone_stairs", field_57345),
            method_68177("minecraft:red_sandstone_stairs", field_57297),
            method_68177("minecraft:red_sandstone_stairs", field_57301)
        );
        putStates(
            2886,
            method_68177("minecraft:red_sandstone_stairs", field_57300),
            method_68177("minecraft:red_sandstone_stairs", field_57336),
            method_68177("minecraft:red_sandstone_stairs", field_57340),
            method_68177("minecraft:red_sandstone_stairs", field_57344),
            method_68177("minecraft:red_sandstone_stairs", field_57296),
            method_68177("minecraft:red_sandstone_stairs", field_57300)
        );
        putStates(
            2887,
            method_68177("minecraft:red_sandstone_stairs", field_57299),
            method_68177("minecraft:red_sandstone_stairs", field_57335),
            method_68177("minecraft:red_sandstone_stairs", field_57339),
            method_68177("minecraft:red_sandstone_stairs", field_57343),
            method_68177("minecraft:red_sandstone_stairs", field_57347),
            method_68177("minecraft:red_sandstone_stairs", field_57299)
        );
        putStates(
            2896,
            method_68177("minecraft:red_sandstone_slab", field_57481),
            method_68177("minecraft:double_stone_slab2", Map.of("seamless", "false", "variant", "red_sandstone"))
        );
        putStates(
            2904,
            method_68178("minecraft:smooth_red_sandstone"),
            method_68177("minecraft:double_stone_slab2", Map.of("seamless", "true", "variant", "red_sandstone"))
        );
        putStates(
            2912,
            method_68177("minecraft:red_sandstone_slab", field_57480),
            method_68177("minecraft:stone_slab2", Map.of("half", "bottom", "variant", "red_sandstone"))
        );
        putStates(
            2920,
            method_68177("minecraft:red_sandstone_slab", field_57482),
            method_68177("minecraft:stone_slab2", Map.of("half", "top", "variant", "red_sandstone"))
        );
        putStates(
            2928,
            method_68177("minecraft:spruce_fence_gate", field_57388),
            method_68177("minecraft:spruce_fence_gate", field_57388),
            method_68177("minecraft:spruce_fence_gate", field_57396)
        );
        putStates(
            2929,
            method_68177("minecraft:spruce_fence_gate", field_57389),
            method_68177("minecraft:spruce_fence_gate", field_57389),
            method_68177("minecraft:spruce_fence_gate", field_57397)
        );
        putStates(
            2930,
            method_68177("minecraft:spruce_fence_gate", field_57387),
            method_68177("minecraft:spruce_fence_gate", field_57387),
            method_68177("minecraft:spruce_fence_gate", field_57395)
        );
        putStates(
            2931,
            method_68177("minecraft:spruce_fence_gate", field_57386),
            method_68177("minecraft:spruce_fence_gate", field_57386),
            method_68177("minecraft:spruce_fence_gate", field_57394)
        );
        putStates(
            2932,
            method_68177("minecraft:spruce_fence_gate", field_57392),
            method_68177("minecraft:spruce_fence_gate", field_57392),
            method_68177("minecraft:spruce_fence_gate", field_57348)
        );
        putStates(
            2933,
            method_68177("minecraft:spruce_fence_gate", field_57393),
            method_68177("minecraft:spruce_fence_gate", field_57393),
            method_68177("minecraft:spruce_fence_gate", field_57349)
        );
        putStates(
            2934,
            method_68177("minecraft:spruce_fence_gate", field_57391),
            method_68177("minecraft:spruce_fence_gate", field_57391),
            method_68177("minecraft:spruce_fence_gate", field_57399)
        );
        putStates(
            2935,
            method_68177("minecraft:spruce_fence_gate", field_57390),
            method_68177("minecraft:spruce_fence_gate", field_57390),
            method_68177("minecraft:spruce_fence_gate", field_57398)
        );
        putStates(
            2936,
            method_68177("minecraft:spruce_fence_gate", field_57361),
            method_68177("minecraft:spruce_fence_gate", field_57361),
            method_68177("minecraft:spruce_fence_gate", field_57369)
        );
        putStates(
            2937,
            method_68177("minecraft:spruce_fence_gate", field_57362),
            method_68177("minecraft:spruce_fence_gate", field_57362),
            method_68177("minecraft:spruce_fence_gate", field_57370)
        );
        putStates(
            2938,
            method_68177("minecraft:spruce_fence_gate", field_57360),
            method_68177("minecraft:spruce_fence_gate", field_57360),
            method_68177("minecraft:spruce_fence_gate", field_57368)
        );
        putStates(
            2939,
            method_68177("minecraft:spruce_fence_gate", field_57359),
            method_68177("minecraft:spruce_fence_gate", field_57359),
            method_68177("minecraft:spruce_fence_gate", field_57367)
        );
        putStates(
            2940,
            method_68177("minecraft:spruce_fence_gate", field_57365),
            method_68177("minecraft:spruce_fence_gate", field_57365),
            method_68177("minecraft:spruce_fence_gate", field_57373)
        );
        putStates(
            2941,
            method_68177("minecraft:spruce_fence_gate", field_57366),
            method_68177("minecraft:spruce_fence_gate", field_57366),
            method_68177("minecraft:spruce_fence_gate", field_57427)
        );
        putStates(
            2942,
            method_68177("minecraft:spruce_fence_gate", field_57364),
            method_68177("minecraft:spruce_fence_gate", field_57364),
            method_68177("minecraft:spruce_fence_gate", field_57372)
        );
        putStates(
            2943,
            method_68177("minecraft:spruce_fence_gate", field_57363),
            method_68177("minecraft:spruce_fence_gate", field_57363),
            method_68177("minecraft:spruce_fence_gate", field_57371)
        );
        putStates(
            2944,
            method_68177("minecraft:birch_fence_gate", field_57388),
            method_68177("minecraft:birch_fence_gate", field_57388),
            method_68177("minecraft:birch_fence_gate", field_57396)
        );
        putStates(
            2945,
            method_68177("minecraft:birch_fence_gate", field_57389),
            method_68177("minecraft:birch_fence_gate", field_57389),
            method_68177("minecraft:birch_fence_gate", field_57397)
        );
        putStates(
            2946,
            method_68177("minecraft:birch_fence_gate", field_57387),
            method_68177("minecraft:birch_fence_gate", field_57387),
            method_68177("minecraft:birch_fence_gate", field_57395)
        );
        putStates(
            2947,
            method_68177("minecraft:birch_fence_gate", field_57386),
            method_68177("minecraft:birch_fence_gate", field_57386),
            method_68177("minecraft:birch_fence_gate", field_57394)
        );
        putStates(
            2948,
            method_68177("minecraft:birch_fence_gate", field_57392),
            method_68177("minecraft:birch_fence_gate", field_57392),
            method_68177("minecraft:birch_fence_gate", field_57348)
        );
        putStates(
            2949,
            method_68177("minecraft:birch_fence_gate", field_57393),
            method_68177("minecraft:birch_fence_gate", field_57393),
            method_68177("minecraft:birch_fence_gate", field_57349)
        );
        putStates(
            2950,
            method_68177("minecraft:birch_fence_gate", field_57391),
            method_68177("minecraft:birch_fence_gate", field_57391),
            method_68177("minecraft:birch_fence_gate", field_57399)
        );
        putStates(
            2951,
            method_68177("minecraft:birch_fence_gate", field_57390),
            method_68177("minecraft:birch_fence_gate", field_57390),
            method_68177("minecraft:birch_fence_gate", field_57398)
        );
        putStates(
            2952,
            method_68177("minecraft:birch_fence_gate", field_57361),
            method_68177("minecraft:birch_fence_gate", field_57361),
            method_68177("minecraft:birch_fence_gate", field_57369)
        );
        putStates(
            2953,
            method_68177("minecraft:birch_fence_gate", field_57362),
            method_68177("minecraft:birch_fence_gate", field_57362),
            method_68177("minecraft:birch_fence_gate", field_57370)
        );
        putStates(
            2954,
            method_68177("minecraft:birch_fence_gate", field_57360),
            method_68177("minecraft:birch_fence_gate", field_57360),
            method_68177("minecraft:birch_fence_gate", field_57368)
        );
        putStates(
            2955,
            method_68177("minecraft:birch_fence_gate", field_57359),
            method_68177("minecraft:birch_fence_gate", field_57359),
            method_68177("minecraft:birch_fence_gate", field_57367)
        );
        putStates(
            2956,
            method_68177("minecraft:birch_fence_gate", field_57365),
            method_68177("minecraft:birch_fence_gate", field_57365),
            method_68177("minecraft:birch_fence_gate", field_57373)
        );
        putStates(
            2957,
            method_68177("minecraft:birch_fence_gate", field_57366),
            method_68177("minecraft:birch_fence_gate", field_57366),
            method_68177("minecraft:birch_fence_gate", field_57427)
        );
        putStates(
            2958,
            method_68177("minecraft:birch_fence_gate", field_57364),
            method_68177("minecraft:birch_fence_gate", field_57364),
            method_68177("minecraft:birch_fence_gate", field_57372)
        );
        putStates(
            2959,
            method_68177("minecraft:birch_fence_gate", field_57363),
            method_68177("minecraft:birch_fence_gate", field_57363),
            method_68177("minecraft:birch_fence_gate", field_57371)
        );
        putStates(
            2960,
            method_68177("minecraft:jungle_fence_gate", field_57388),
            method_68177("minecraft:jungle_fence_gate", field_57388),
            method_68177("minecraft:jungle_fence_gate", field_57396)
        );
        putStates(
            2961,
            method_68177("minecraft:jungle_fence_gate", field_57389),
            method_68177("minecraft:jungle_fence_gate", field_57389),
            method_68177("minecraft:jungle_fence_gate", field_57397)
        );
        putStates(
            2962,
            method_68177("minecraft:jungle_fence_gate", field_57387),
            method_68177("minecraft:jungle_fence_gate", field_57387),
            method_68177("minecraft:jungle_fence_gate", field_57395)
        );
        putStates(
            2963,
            method_68177("minecraft:jungle_fence_gate", field_57386),
            method_68177("minecraft:jungle_fence_gate", field_57386),
            method_68177("minecraft:jungle_fence_gate", field_57394)
        );
        putStates(
            2964,
            method_68177("minecraft:jungle_fence_gate", field_57392),
            method_68177("minecraft:jungle_fence_gate", field_57392),
            method_68177("minecraft:jungle_fence_gate", field_57348)
        );
        putStates(
            2965,
            method_68177("minecraft:jungle_fence_gate", field_57393),
            method_68177("minecraft:jungle_fence_gate", field_57393),
            method_68177("minecraft:jungle_fence_gate", field_57349)
        );
        putStates(
            2966,
            method_68177("minecraft:jungle_fence_gate", field_57391),
            method_68177("minecraft:jungle_fence_gate", field_57391),
            method_68177("minecraft:jungle_fence_gate", field_57399)
        );
        putStates(
            2967,
            method_68177("minecraft:jungle_fence_gate", field_57390),
            method_68177("minecraft:jungle_fence_gate", field_57390),
            method_68177("minecraft:jungle_fence_gate", field_57398)
        );
        putStates(
            2968,
            method_68177("minecraft:jungle_fence_gate", field_57361),
            method_68177("minecraft:jungle_fence_gate", field_57361),
            method_68177("minecraft:jungle_fence_gate", field_57369)
        );
        putStates(
            2969,
            method_68177("minecraft:jungle_fence_gate", field_57362),
            method_68177("minecraft:jungle_fence_gate", field_57362),
            method_68177("minecraft:jungle_fence_gate", field_57370)
        );
        putStates(
            2970,
            method_68177("minecraft:jungle_fence_gate", field_57360),
            method_68177("minecraft:jungle_fence_gate", field_57360),
            method_68177("minecraft:jungle_fence_gate", field_57368)
        );
        putStates(
            2971,
            method_68177("minecraft:jungle_fence_gate", field_57359),
            method_68177("minecraft:jungle_fence_gate", field_57359),
            method_68177("minecraft:jungle_fence_gate", field_57367)
        );
        putStates(
            2972,
            method_68177("minecraft:jungle_fence_gate", field_57365),
            method_68177("minecraft:jungle_fence_gate", field_57365),
            method_68177("minecraft:jungle_fence_gate", field_57373)
        );
        putStates(
            2973,
            method_68177("minecraft:jungle_fence_gate", field_57366),
            method_68177("minecraft:jungle_fence_gate", field_57366),
            method_68177("minecraft:jungle_fence_gate", field_57427)
        );
        putStates(
            2974,
            method_68177("minecraft:jungle_fence_gate", field_57364),
            method_68177("minecraft:jungle_fence_gate", field_57364),
            method_68177("minecraft:jungle_fence_gate", field_57372)
        );
        putStates(
            2975,
            method_68177("minecraft:jungle_fence_gate", field_57363),
            method_68177("minecraft:jungle_fence_gate", field_57363),
            method_68177("minecraft:jungle_fence_gate", field_57371)
        );
        putStates(
            2976,
            method_68177("minecraft:dark_oak_fence_gate", field_57388),
            method_68177("minecraft:dark_oak_fence_gate", field_57388),
            method_68177("minecraft:dark_oak_fence_gate", field_57396)
        );
        putStates(
            2977,
            method_68177("minecraft:dark_oak_fence_gate", field_57389),
            method_68177("minecraft:dark_oak_fence_gate", field_57389),
            method_68177("minecraft:dark_oak_fence_gate", field_57397)
        );
        putStates(
            2978,
            method_68177("minecraft:dark_oak_fence_gate", field_57387),
            method_68177("minecraft:dark_oak_fence_gate", field_57387),
            method_68177("minecraft:dark_oak_fence_gate", field_57395)
        );
        putStates(
            2979,
            method_68177("minecraft:dark_oak_fence_gate", field_57386),
            method_68177("minecraft:dark_oak_fence_gate", field_57386),
            method_68177("minecraft:dark_oak_fence_gate", field_57394)
        );
        putStates(
            2980,
            method_68177("minecraft:dark_oak_fence_gate", field_57392),
            method_68177("minecraft:dark_oak_fence_gate", field_57392),
            method_68177("minecraft:dark_oak_fence_gate", field_57348)
        );
        putStates(
            2981,
            method_68177("minecraft:dark_oak_fence_gate", field_57393),
            method_68177("minecraft:dark_oak_fence_gate", field_57393),
            method_68177("minecraft:dark_oak_fence_gate", field_57349)
        );
        putStates(
            2982,
            method_68177("minecraft:dark_oak_fence_gate", field_57391),
            method_68177("minecraft:dark_oak_fence_gate", field_57391),
            method_68177("minecraft:dark_oak_fence_gate", field_57399)
        );
        putStates(
            2983,
            method_68177("minecraft:dark_oak_fence_gate", field_57390),
            method_68177("minecraft:dark_oak_fence_gate", field_57390),
            method_68177("minecraft:dark_oak_fence_gate", field_57398)
        );
        putStates(
            2984,
            method_68177("minecraft:dark_oak_fence_gate", field_57361),
            method_68177("minecraft:dark_oak_fence_gate", field_57361),
            method_68177("minecraft:dark_oak_fence_gate", field_57369)
        );
        putStates(
            2985,
            method_68177("minecraft:dark_oak_fence_gate", field_57362),
            method_68177("minecraft:dark_oak_fence_gate", field_57362),
            method_68177("minecraft:dark_oak_fence_gate", field_57370)
        );
        putStates(
            2986,
            method_68177("minecraft:dark_oak_fence_gate", field_57360),
            method_68177("minecraft:dark_oak_fence_gate", field_57360),
            method_68177("minecraft:dark_oak_fence_gate", field_57368)
        );
        putStates(
            2987,
            method_68177("minecraft:dark_oak_fence_gate", field_57359),
            method_68177("minecraft:dark_oak_fence_gate", field_57359),
            method_68177("minecraft:dark_oak_fence_gate", field_57367)
        );
        putStates(
            2988,
            method_68177("minecraft:dark_oak_fence_gate", field_57365),
            method_68177("minecraft:dark_oak_fence_gate", field_57365),
            method_68177("minecraft:dark_oak_fence_gate", field_57373)
        );
        putStates(
            2989,
            method_68177("minecraft:dark_oak_fence_gate", field_57366),
            method_68177("minecraft:dark_oak_fence_gate", field_57366),
            method_68177("minecraft:dark_oak_fence_gate", field_57427)
        );
        putStates(
            2990,
            method_68177("minecraft:dark_oak_fence_gate", field_57364),
            method_68177("minecraft:dark_oak_fence_gate", field_57364),
            method_68177("minecraft:dark_oak_fence_gate", field_57372)
        );
        putStates(
            2991,
            method_68177("minecraft:dark_oak_fence_gate", field_57363),
            method_68177("minecraft:dark_oak_fence_gate", field_57363),
            method_68177("minecraft:dark_oak_fence_gate", field_57371)
        );
        putStates(
            2992,
            method_68177("minecraft:acacia_fence_gate", field_57388),
            method_68177("minecraft:acacia_fence_gate", field_57388),
            method_68177("minecraft:acacia_fence_gate", field_57396)
        );
        putStates(
            2993,
            method_68177("minecraft:acacia_fence_gate", field_57389),
            method_68177("minecraft:acacia_fence_gate", field_57389),
            method_68177("minecraft:acacia_fence_gate", field_57397)
        );
        putStates(
            2994,
            method_68177("minecraft:acacia_fence_gate", field_57387),
            method_68177("minecraft:acacia_fence_gate", field_57387),
            method_68177("minecraft:acacia_fence_gate", field_57395)
        );
        putStates(
            2995,
            method_68177("minecraft:acacia_fence_gate", field_57386),
            method_68177("minecraft:acacia_fence_gate", field_57386),
            method_68177("minecraft:acacia_fence_gate", field_57394)
        );
        putStates(
            2996,
            method_68177("minecraft:acacia_fence_gate", field_57392),
            method_68177("minecraft:acacia_fence_gate", field_57392),
            method_68177("minecraft:acacia_fence_gate", field_57348)
        );
        putStates(
            2997,
            method_68177("minecraft:acacia_fence_gate", field_57393),
            method_68177("minecraft:acacia_fence_gate", field_57393),
            method_68177("minecraft:acacia_fence_gate", field_57349)
        );
        putStates(
            2998,
            method_68177("minecraft:acacia_fence_gate", field_57391),
            method_68177("minecraft:acacia_fence_gate", field_57391),
            method_68177("minecraft:acacia_fence_gate", field_57399)
        );
        putStates(
            2999,
            method_68177("minecraft:acacia_fence_gate", field_57390),
            method_68177("minecraft:acacia_fence_gate", field_57390),
            method_68177("minecraft:acacia_fence_gate", field_57398)
        );
        putStates(
            3000,
            method_68177("minecraft:acacia_fence_gate", field_57361),
            method_68177("minecraft:acacia_fence_gate", field_57361),
            method_68177("minecraft:acacia_fence_gate", field_57369)
        );
        putStates(
            3001,
            method_68177("minecraft:acacia_fence_gate", field_57362),
            method_68177("minecraft:acacia_fence_gate", field_57362),
            method_68177("minecraft:acacia_fence_gate", field_57370)
        );
        putStates(
            3002,
            method_68177("minecraft:acacia_fence_gate", field_57360),
            method_68177("minecraft:acacia_fence_gate", field_57360),
            method_68177("minecraft:acacia_fence_gate", field_57368)
        );
        putStates(
            3003,
            method_68177("minecraft:acacia_fence_gate", field_57359),
            method_68177("minecraft:acacia_fence_gate", field_57359),
            method_68177("minecraft:acacia_fence_gate", field_57367)
        );
        putStates(
            3004,
            method_68177("minecraft:acacia_fence_gate", field_57365),
            method_68177("minecraft:acacia_fence_gate", field_57365),
            method_68177("minecraft:acacia_fence_gate", field_57373)
        );
        putStates(
            3005,
            method_68177("minecraft:acacia_fence_gate", field_57366),
            method_68177("minecraft:acacia_fence_gate", field_57366),
            method_68177("minecraft:acacia_fence_gate", field_57427)
        );
        putStates(
            3006,
            method_68177("minecraft:acacia_fence_gate", field_57364),
            method_68177("minecraft:acacia_fence_gate", field_57364),
            method_68177("minecraft:acacia_fence_gate", field_57372)
        );
        putStates(
            3007,
            method_68177("minecraft:acacia_fence_gate", field_57363),
            method_68177("minecraft:acacia_fence_gate", field_57363),
            method_68177("minecraft:acacia_fence_gate", field_57371)
        );
        putStates(
            3008,
            method_68177("minecraft:spruce_fence", field_57484),
            method_68177("minecraft:spruce_fence", field_57484),
            method_68177("minecraft:spruce_fence", field_57456),
            method_68177("minecraft:spruce_fence", field_57486),
            method_68177("minecraft:spruce_fence", field_57458),
            method_68177("minecraft:spruce_fence", field_57488),
            method_68177("minecraft:spruce_fence", field_57460),
            method_68177("minecraft:spruce_fence", field_57454),
            method_68177("minecraft:spruce_fence", field_57462),
            method_68177("minecraft:spruce_fence", field_57485),
            method_68177("minecraft:spruce_fence", field_57457),
            method_68177("minecraft:spruce_fence", field_57487),
            method_68177("minecraft:spruce_fence", field_57459),
            method_68177("minecraft:spruce_fence", field_57489),
            method_68177("minecraft:spruce_fence", field_57461),
            method_68177("minecraft:spruce_fence", field_57455),
            method_68177("minecraft:spruce_fence", field_57463)
        );
        putStates(
            3024,
            method_68177("minecraft:birch_fence", field_57484),
            method_68177("minecraft:birch_fence", field_57484),
            method_68177("minecraft:birch_fence", field_57456),
            method_68177("minecraft:birch_fence", field_57486),
            method_68177("minecraft:birch_fence", field_57458),
            method_68177("minecraft:birch_fence", field_57488),
            method_68177("minecraft:birch_fence", field_57460),
            method_68177("minecraft:birch_fence", field_57454),
            method_68177("minecraft:birch_fence", field_57462),
            method_68177("minecraft:birch_fence", field_57485),
            method_68177("minecraft:birch_fence", field_57457),
            method_68177("minecraft:birch_fence", field_57487),
            method_68177("minecraft:birch_fence", field_57459),
            method_68177("minecraft:birch_fence", field_57489),
            method_68177("minecraft:birch_fence", field_57461),
            method_68177("minecraft:birch_fence", field_57455),
            method_68177("minecraft:birch_fence", field_57463)
        );
        putStates(
            3040,
            method_68177("minecraft:jungle_fence", field_57484),
            method_68177("minecraft:jungle_fence", field_57484),
            method_68177("minecraft:jungle_fence", field_57456),
            method_68177("minecraft:jungle_fence", field_57486),
            method_68177("minecraft:jungle_fence", field_57458),
            method_68177("minecraft:jungle_fence", field_57488),
            method_68177("minecraft:jungle_fence", field_57460),
            method_68177("minecraft:jungle_fence", field_57454),
            method_68177("minecraft:jungle_fence", field_57462),
            method_68177("minecraft:jungle_fence", field_57485),
            method_68177("minecraft:jungle_fence", field_57457),
            method_68177("minecraft:jungle_fence", field_57487),
            method_68177("minecraft:jungle_fence", field_57459),
            method_68177("minecraft:jungle_fence", field_57489),
            method_68177("minecraft:jungle_fence", field_57461),
            method_68177("minecraft:jungle_fence", field_57455),
            method_68177("minecraft:jungle_fence", field_57463)
        );
        putStates(
            3056,
            method_68177("minecraft:dark_oak_fence", field_57484),
            method_68177("minecraft:dark_oak_fence", field_57484),
            method_68177("minecraft:dark_oak_fence", field_57456),
            method_68177("minecraft:dark_oak_fence", field_57486),
            method_68177("minecraft:dark_oak_fence", field_57458),
            method_68177("minecraft:dark_oak_fence", field_57488),
            method_68177("minecraft:dark_oak_fence", field_57460),
            method_68177("minecraft:dark_oak_fence", field_57454),
            method_68177("minecraft:dark_oak_fence", field_57462),
            method_68177("minecraft:dark_oak_fence", field_57485),
            method_68177("minecraft:dark_oak_fence", field_57457),
            method_68177("minecraft:dark_oak_fence", field_57487),
            method_68177("minecraft:dark_oak_fence", field_57459),
            method_68177("minecraft:dark_oak_fence", field_57489),
            method_68177("minecraft:dark_oak_fence", field_57461),
            method_68177("minecraft:dark_oak_fence", field_57455),
            method_68177("minecraft:dark_oak_fence", field_57463)
        );
    }

    private static void method_68183() {
        putStates(
            3072,
            method_68177("minecraft:acacia_fence", field_57484),
            method_68177("minecraft:acacia_fence", field_57484),
            method_68177("minecraft:acacia_fence", field_57456),
            method_68177("minecraft:acacia_fence", field_57486),
            method_68177("minecraft:acacia_fence", field_57458),
            method_68177("minecraft:acacia_fence", field_57488),
            method_68177("minecraft:acacia_fence", field_57460),
            method_68177("minecraft:acacia_fence", field_57454),
            method_68177("minecraft:acacia_fence", field_57462),
            method_68177("minecraft:acacia_fence", field_57485),
            method_68177("minecraft:acacia_fence", field_57457),
            method_68177("minecraft:acacia_fence", field_57487),
            method_68177("minecraft:acacia_fence", field_57459),
            method_68177("minecraft:acacia_fence", field_57489),
            method_68177("minecraft:acacia_fence", field_57461),
            method_68177("minecraft:acacia_fence", field_57455),
            method_68177("minecraft:acacia_fence", field_57463)
        );
        putStates(
            3088,
            method_68177("minecraft:spruce_door", field_57153),
            method_68177("minecraft:spruce_door", field_57151),
            method_68177("minecraft:spruce_door", field_57155),
            method_68177("minecraft:spruce_door", field_57153),
            method_68177("minecraft:spruce_door", field_57157)
        );
        putStates(
            3089,
            method_68177("minecraft:spruce_door", field_57199),
            method_68177("minecraft:spruce_door", field_57197),
            method_68177("minecraft:spruce_door", field_57201),
            method_68177("minecraft:spruce_door", field_57199),
            method_68177("minecraft:spruce_door", field_57203)
        );
        putStates(
            3090,
            method_68177("minecraft:spruce_door", field_57281),
            method_68177("minecraft:spruce_door", field_57279),
            method_68177("minecraft:spruce_door", field_57283),
            method_68177("minecraft:spruce_door", field_57281),
            method_68177("minecraft:spruce_door", field_57285)
        );
        putStates(
            3091,
            method_68177("minecraft:spruce_door", field_57228),
            method_68177("minecraft:spruce_door", field_57226),
            method_68177("minecraft:spruce_door", field_57230),
            method_68177("minecraft:spruce_door", field_57228),
            method_68177("minecraft:spruce_door", field_57232)
        );
        putStates(
            3092,
            method_68177("minecraft:spruce_door", field_57161),
            method_68177("minecraft:spruce_door", field_57159),
            method_68177("minecraft:spruce_door", field_57163),
            method_68177("minecraft:spruce_door", field_57161),
            method_68177("minecraft:spruce_door", field_57165)
        );
        putStates(
            3093,
            method_68177("minecraft:spruce_door", field_57207),
            method_68177("minecraft:spruce_door", field_57205),
            method_68177("minecraft:spruce_door", field_57209),
            method_68177("minecraft:spruce_door", field_57207),
            method_68177("minecraft:spruce_door", field_57211)
        );
        putStates(
            3094,
            method_68177("minecraft:spruce_door", field_57289),
            method_68177("minecraft:spruce_door", field_57287),
            method_68177("minecraft:spruce_door", field_57291),
            method_68177("minecraft:spruce_door", field_57289),
            method_68177("minecraft:spruce_door", field_57293)
        );
        putStates(
            3095,
            method_68177("minecraft:spruce_door", field_57236),
            method_68177("minecraft:spruce_door", field_57234),
            method_68177("minecraft:spruce_door", field_57238),
            method_68177("minecraft:spruce_door", field_57236),
            method_68177("minecraft:spruce_door", field_57240)
        );
        putStates(
            3096,
            method_68177("minecraft:spruce_door", field_57152),
            method_68177("minecraft:spruce_door", field_57152),
            method_68177("minecraft:spruce_door", field_57160),
            method_68177("minecraft:spruce_door", field_57227),
            method_68177("minecraft:spruce_door", field_57235),
            method_68177("minecraft:spruce_door", field_57198),
            method_68177("minecraft:spruce_door", field_57206),
            method_68177("minecraft:spruce_door", field_57280),
            method_68177("minecraft:spruce_door", field_57288)
        );
        putStates(
            3097,
            method_68177("minecraft:spruce_door", field_57154),
            method_68177("minecraft:spruce_door", field_57154),
            method_68177("minecraft:spruce_door", field_57162),
            method_68177("minecraft:spruce_door", field_57229),
            method_68177("minecraft:spruce_door", field_57237),
            method_68177("minecraft:spruce_door", field_57200),
            method_68177("minecraft:spruce_door", field_57208),
            method_68177("minecraft:spruce_door", field_57282),
            method_68177("minecraft:spruce_door", field_57290)
        );
        putStates(
            3098,
            method_68177("minecraft:spruce_door", field_57156),
            method_68177("minecraft:spruce_door", field_57156),
            method_68177("minecraft:spruce_door", field_57164),
            method_68177("minecraft:spruce_door", field_57231),
            method_68177("minecraft:spruce_door", field_57239),
            method_68177("minecraft:spruce_door", field_57202),
            method_68177("minecraft:spruce_door", field_57210),
            method_68177("minecraft:spruce_door", field_57284),
            method_68177("minecraft:spruce_door", field_57292)
        );
        putStates(
            3099,
            method_68177("minecraft:spruce_door", field_57158),
            method_68177("minecraft:spruce_door", field_57158),
            method_68177("minecraft:spruce_door", field_57218),
            method_68177("minecraft:spruce_door", field_57233),
            method_68177("minecraft:spruce_door", field_57241),
            method_68177("minecraft:spruce_door", field_57204),
            method_68177("minecraft:spruce_door", field_57212),
            method_68177("minecraft:spruce_door", field_57286),
            method_68177("minecraft:spruce_door", field_57294)
        );
        putStates(
            3104,
            method_68177("minecraft:birch_door", field_57153),
            method_68177("minecraft:birch_door", field_57151),
            method_68177("minecraft:birch_door", field_57155),
            method_68177("minecraft:birch_door", field_57153),
            method_68177("minecraft:birch_door", field_57157)
        );
        putStates(
            3105,
            method_68177("minecraft:birch_door", field_57199),
            method_68177("minecraft:birch_door", field_57197),
            method_68177("minecraft:birch_door", field_57201),
            method_68177("minecraft:birch_door", field_57199),
            method_68177("minecraft:birch_door", field_57203)
        );
        putStates(
            3106,
            method_68177("minecraft:birch_door", field_57281),
            method_68177("minecraft:birch_door", field_57279),
            method_68177("minecraft:birch_door", field_57283),
            method_68177("minecraft:birch_door", field_57281),
            method_68177("minecraft:birch_door", field_57285)
        );
        putStates(
            3107,
            method_68177("minecraft:birch_door", field_57228),
            method_68177("minecraft:birch_door", field_57226),
            method_68177("minecraft:birch_door", field_57230),
            method_68177("minecraft:birch_door", field_57228),
            method_68177("minecraft:birch_door", field_57232)
        );
        putStates(
            3108,
            method_68177("minecraft:birch_door", field_57161),
            method_68177("minecraft:birch_door", field_57159),
            method_68177("minecraft:birch_door", field_57163),
            method_68177("minecraft:birch_door", field_57161),
            method_68177("minecraft:birch_door", field_57165)
        );
        putStates(
            3109,
            method_68177("minecraft:birch_door", field_57207),
            method_68177("minecraft:birch_door", field_57205),
            method_68177("minecraft:birch_door", field_57209),
            method_68177("minecraft:birch_door", field_57207),
            method_68177("minecraft:birch_door", field_57211)
        );
        putStates(
            3110,
            method_68177("minecraft:birch_door", field_57289),
            method_68177("minecraft:birch_door", field_57287),
            method_68177("minecraft:birch_door", field_57291),
            method_68177("minecraft:birch_door", field_57289),
            method_68177("minecraft:birch_door", field_57293)
        );
        putStates(
            3111,
            method_68177("minecraft:birch_door", field_57236),
            method_68177("minecraft:birch_door", field_57234),
            method_68177("minecraft:birch_door", field_57238),
            method_68177("minecraft:birch_door", field_57236),
            method_68177("minecraft:birch_door", field_57240)
        );
        putStates(
            3112,
            method_68177("minecraft:birch_door", field_57152),
            method_68177("minecraft:birch_door", field_57152),
            method_68177("minecraft:birch_door", field_57160),
            method_68177("minecraft:birch_door", field_57227),
            method_68177("minecraft:birch_door", field_57235),
            method_68177("minecraft:birch_door", field_57198),
            method_68177("minecraft:birch_door", field_57206),
            method_68177("minecraft:birch_door", field_57280),
            method_68177("minecraft:birch_door", field_57288)
        );
        putStates(
            3113,
            method_68177("minecraft:birch_door", field_57154),
            method_68177("minecraft:birch_door", field_57154),
            method_68177("minecraft:birch_door", field_57162),
            method_68177("minecraft:birch_door", field_57229),
            method_68177("minecraft:birch_door", field_57237),
            method_68177("minecraft:birch_door", field_57200),
            method_68177("minecraft:birch_door", field_57208),
            method_68177("minecraft:birch_door", field_57282),
            method_68177("minecraft:birch_door", field_57290)
        );
        putStates(
            3114,
            method_68177("minecraft:birch_door", field_57156),
            method_68177("minecraft:birch_door", field_57156),
            method_68177("minecraft:birch_door", field_57164),
            method_68177("minecraft:birch_door", field_57231),
            method_68177("minecraft:birch_door", field_57239),
            method_68177("minecraft:birch_door", field_57202),
            method_68177("minecraft:birch_door", field_57210),
            method_68177("minecraft:birch_door", field_57284),
            method_68177("minecraft:birch_door", field_57292)
        );
        putStates(
            3115,
            method_68177("minecraft:birch_door", field_57158),
            method_68177("minecraft:birch_door", field_57158),
            method_68177("minecraft:birch_door", field_57218),
            method_68177("minecraft:birch_door", field_57233),
            method_68177("minecraft:birch_door", field_57241),
            method_68177("minecraft:birch_door", field_57204),
            method_68177("minecraft:birch_door", field_57212),
            method_68177("minecraft:birch_door", field_57286),
            method_68177("minecraft:birch_door", field_57294)
        );
        putStates(
            3120,
            method_68177("minecraft:jungle_door", field_57153),
            method_68177("minecraft:jungle_door", field_57151),
            method_68177("minecraft:jungle_door", field_57155),
            method_68177("minecraft:jungle_door", field_57153),
            method_68177("minecraft:jungle_door", field_57157)
        );
        putStates(
            3121,
            method_68177("minecraft:jungle_door", field_57199),
            method_68177("minecraft:jungle_door", field_57197),
            method_68177("minecraft:jungle_door", field_57201),
            method_68177("minecraft:jungle_door", field_57199),
            method_68177("minecraft:jungle_door", field_57203)
        );
        putStates(
            3122,
            method_68177("minecraft:jungle_door", field_57281),
            method_68177("minecraft:jungle_door", field_57279),
            method_68177("minecraft:jungle_door", field_57283),
            method_68177("minecraft:jungle_door", field_57281),
            method_68177("minecraft:jungle_door", field_57285)
        );
        putStates(
            3123,
            method_68177("minecraft:jungle_door", field_57228),
            method_68177("minecraft:jungle_door", field_57226),
            method_68177("minecraft:jungle_door", field_57230),
            method_68177("minecraft:jungle_door", field_57228),
            method_68177("minecraft:jungle_door", field_57232)
        );
        putStates(
            3124,
            method_68177("minecraft:jungle_door", field_57161),
            method_68177("minecraft:jungle_door", field_57159),
            method_68177("minecraft:jungle_door", field_57163),
            method_68177("minecraft:jungle_door", field_57161),
            method_68177("minecraft:jungle_door", field_57165)
        );
        putStates(
            3125,
            method_68177("minecraft:jungle_door", field_57207),
            method_68177("minecraft:jungle_door", field_57205),
            method_68177("minecraft:jungle_door", field_57209),
            method_68177("minecraft:jungle_door", field_57207),
            method_68177("minecraft:jungle_door", field_57211)
        );
        putStates(
            3126,
            method_68177("minecraft:jungle_door", field_57289),
            method_68177("minecraft:jungle_door", field_57287),
            method_68177("minecraft:jungle_door", field_57291),
            method_68177("minecraft:jungle_door", field_57289),
            method_68177("minecraft:jungle_door", field_57293)
        );
        putStates(
            3127,
            method_68177("minecraft:jungle_door", field_57236),
            method_68177("minecraft:jungle_door", field_57234),
            method_68177("minecraft:jungle_door", field_57238),
            method_68177("minecraft:jungle_door", field_57236),
            method_68177("minecraft:jungle_door", field_57240)
        );
        putStates(
            3128,
            method_68177("minecraft:jungle_door", field_57152),
            method_68177("minecraft:jungle_door", field_57152),
            method_68177("minecraft:jungle_door", field_57160),
            method_68177("minecraft:jungle_door", field_57227),
            method_68177("minecraft:jungle_door", field_57235),
            method_68177("minecraft:jungle_door", field_57198),
            method_68177("minecraft:jungle_door", field_57206),
            method_68177("minecraft:jungle_door", field_57280),
            method_68177("minecraft:jungle_door", field_57288)
        );
        putStates(
            3129,
            method_68177("minecraft:jungle_door", field_57154),
            method_68177("minecraft:jungle_door", field_57154),
            method_68177("minecraft:jungle_door", field_57162),
            method_68177("minecraft:jungle_door", field_57229),
            method_68177("minecraft:jungle_door", field_57237),
            method_68177("minecraft:jungle_door", field_57200),
            method_68177("minecraft:jungle_door", field_57208),
            method_68177("minecraft:jungle_door", field_57282),
            method_68177("minecraft:jungle_door", field_57290)
        );
        putStates(
            3130,
            method_68177("minecraft:jungle_door", field_57156),
            method_68177("minecraft:jungle_door", field_57156),
            method_68177("minecraft:jungle_door", field_57164),
            method_68177("minecraft:jungle_door", field_57231),
            method_68177("minecraft:jungle_door", field_57239),
            method_68177("minecraft:jungle_door", field_57202),
            method_68177("minecraft:jungle_door", field_57210),
            method_68177("minecraft:jungle_door", field_57284),
            method_68177("minecraft:jungle_door", field_57292)
        );
        putStates(
            3131,
            method_68177("minecraft:jungle_door", field_57158),
            method_68177("minecraft:jungle_door", field_57158),
            method_68177("minecraft:jungle_door", field_57218),
            method_68177("minecraft:jungle_door", field_57233),
            method_68177("minecraft:jungle_door", field_57241),
            method_68177("minecraft:jungle_door", field_57204),
            method_68177("minecraft:jungle_door", field_57212),
            method_68177("minecraft:jungle_door", field_57286),
            method_68177("minecraft:jungle_door", field_57294)
        );
        putStates(
            3136,
            method_68177("minecraft:acacia_door", field_57153),
            method_68177("minecraft:acacia_door", field_57151),
            method_68177("minecraft:acacia_door", field_57155),
            method_68177("minecraft:acacia_door", field_57153),
            method_68177("minecraft:acacia_door", field_57157)
        );
        putStates(
            3137,
            method_68177("minecraft:acacia_door", field_57199),
            method_68177("minecraft:acacia_door", field_57197),
            method_68177("minecraft:acacia_door", field_57201),
            method_68177("minecraft:acacia_door", field_57199),
            method_68177("minecraft:acacia_door", field_57203)
        );
        putStates(
            3138,
            method_68177("minecraft:acacia_door", field_57281),
            method_68177("minecraft:acacia_door", field_57279),
            method_68177("minecraft:acacia_door", field_57283),
            method_68177("minecraft:acacia_door", field_57281),
            method_68177("minecraft:acacia_door", field_57285)
        );
        putStates(
            3139,
            method_68177("minecraft:acacia_door", field_57228),
            method_68177("minecraft:acacia_door", field_57226),
            method_68177("minecraft:acacia_door", field_57230),
            method_68177("minecraft:acacia_door", field_57228),
            method_68177("minecraft:acacia_door", field_57232)
        );
        putStates(
            3140,
            method_68177("minecraft:acacia_door", field_57161),
            method_68177("minecraft:acacia_door", field_57159),
            method_68177("minecraft:acacia_door", field_57163),
            method_68177("minecraft:acacia_door", field_57161),
            method_68177("minecraft:acacia_door", field_57165)
        );
        putStates(
            3141,
            method_68177("minecraft:acacia_door", field_57207),
            method_68177("minecraft:acacia_door", field_57205),
            method_68177("minecraft:acacia_door", field_57209),
            method_68177("minecraft:acacia_door", field_57207),
            method_68177("minecraft:acacia_door", field_57211)
        );
        putStates(
            3142,
            method_68177("minecraft:acacia_door", field_57289),
            method_68177("minecraft:acacia_door", field_57287),
            method_68177("minecraft:acacia_door", field_57291),
            method_68177("minecraft:acacia_door", field_57289),
            method_68177("minecraft:acacia_door", field_57293)
        );
        putStates(
            3143,
            method_68177("minecraft:acacia_door", field_57236),
            method_68177("minecraft:acacia_door", field_57234),
            method_68177("minecraft:acacia_door", field_57238),
            method_68177("minecraft:acacia_door", field_57236),
            method_68177("minecraft:acacia_door", field_57240)
        );
        putStates(
            3144,
            method_68177("minecraft:acacia_door", field_57152),
            method_68177("minecraft:acacia_door", field_57152),
            method_68177("minecraft:acacia_door", field_57160),
            method_68177("minecraft:acacia_door", field_57227),
            method_68177("minecraft:acacia_door", field_57235),
            method_68177("minecraft:acacia_door", field_57198),
            method_68177("minecraft:acacia_door", field_57206),
            method_68177("minecraft:acacia_door", field_57280),
            method_68177("minecraft:acacia_door", field_57288)
        );
        putStates(
            3145,
            method_68177("minecraft:acacia_door", field_57154),
            method_68177("minecraft:acacia_door", field_57154),
            method_68177("minecraft:acacia_door", field_57162),
            method_68177("minecraft:acacia_door", field_57229),
            method_68177("minecraft:acacia_door", field_57237),
            method_68177("minecraft:acacia_door", field_57200),
            method_68177("minecraft:acacia_door", field_57208),
            method_68177("minecraft:acacia_door", field_57282),
            method_68177("minecraft:acacia_door", field_57290)
        );
        putStates(
            3146,
            method_68177("minecraft:acacia_door", field_57156),
            method_68177("minecraft:acacia_door", field_57156),
            method_68177("minecraft:acacia_door", field_57164),
            method_68177("minecraft:acacia_door", field_57231),
            method_68177("minecraft:acacia_door", field_57239),
            method_68177("minecraft:acacia_door", field_57202),
            method_68177("minecraft:acacia_door", field_57210),
            method_68177("minecraft:acacia_door", field_57284),
            method_68177("minecraft:acacia_door", field_57292)
        );
        putStates(
            3147,
            method_68177("minecraft:acacia_door", field_57158),
            method_68177("minecraft:acacia_door", field_57158),
            method_68177("minecraft:acacia_door", field_57218),
            method_68177("minecraft:acacia_door", field_57233),
            method_68177("minecraft:acacia_door", field_57241),
            method_68177("minecraft:acacia_door", field_57204),
            method_68177("minecraft:acacia_door", field_57212),
            method_68177("minecraft:acacia_door", field_57286),
            method_68177("minecraft:acacia_door", field_57294)
        );
        putStates(
            3152,
            method_68177("minecraft:dark_oak_door", field_57153),
            method_68177("minecraft:dark_oak_door", field_57151),
            method_68177("minecraft:dark_oak_door", field_57155),
            method_68177("minecraft:dark_oak_door", field_57153),
            method_68177("minecraft:dark_oak_door", field_57157)
        );
        putStates(
            3153,
            method_68177("minecraft:dark_oak_door", field_57199),
            method_68177("minecraft:dark_oak_door", field_57197),
            method_68177("minecraft:dark_oak_door", field_57201),
            method_68177("minecraft:dark_oak_door", field_57199),
            method_68177("minecraft:dark_oak_door", field_57203)
        );
        putStates(
            3154,
            method_68177("minecraft:dark_oak_door", field_57281),
            method_68177("minecraft:dark_oak_door", field_57279),
            method_68177("minecraft:dark_oak_door", field_57283),
            method_68177("minecraft:dark_oak_door", field_57281),
            method_68177("minecraft:dark_oak_door", field_57285)
        );
        putStates(
            3155,
            method_68177("minecraft:dark_oak_door", field_57228),
            method_68177("minecraft:dark_oak_door", field_57226),
            method_68177("minecraft:dark_oak_door", field_57230),
            method_68177("minecraft:dark_oak_door", field_57228),
            method_68177("minecraft:dark_oak_door", field_57232)
        );
        putStates(
            3156,
            method_68177("minecraft:dark_oak_door", field_57161),
            method_68177("minecraft:dark_oak_door", field_57159),
            method_68177("minecraft:dark_oak_door", field_57163),
            method_68177("minecraft:dark_oak_door", field_57161),
            method_68177("minecraft:dark_oak_door", field_57165)
        );
        putStates(
            3157,
            method_68177("minecraft:dark_oak_door", field_57207),
            method_68177("minecraft:dark_oak_door", field_57205),
            method_68177("minecraft:dark_oak_door", field_57209),
            method_68177("minecraft:dark_oak_door", field_57207),
            method_68177("minecraft:dark_oak_door", field_57211)
        );
        putStates(
            3158,
            method_68177("minecraft:dark_oak_door", field_57289),
            method_68177("minecraft:dark_oak_door", field_57287),
            method_68177("minecraft:dark_oak_door", field_57291),
            method_68177("minecraft:dark_oak_door", field_57289),
            method_68177("minecraft:dark_oak_door", field_57293)
        );
        putStates(
            3159,
            method_68177("minecraft:dark_oak_door", field_57236),
            method_68177("minecraft:dark_oak_door", field_57234),
            method_68177("minecraft:dark_oak_door", field_57238),
            method_68177("minecraft:dark_oak_door", field_57236),
            method_68177("minecraft:dark_oak_door", field_57240)
        );
        putStates(
            3160,
            method_68177("minecraft:dark_oak_door", field_57152),
            method_68177("minecraft:dark_oak_door", field_57152),
            method_68177("minecraft:dark_oak_door", field_57160),
            method_68177("minecraft:dark_oak_door", field_57227),
            method_68177("minecraft:dark_oak_door", field_57235),
            method_68177("minecraft:dark_oak_door", field_57198),
            method_68177("minecraft:dark_oak_door", field_57206),
            method_68177("minecraft:dark_oak_door", field_57280),
            method_68177("minecraft:dark_oak_door", field_57288)
        );
        putStates(
            3161,
            method_68177("minecraft:dark_oak_door", field_57154),
            method_68177("minecraft:dark_oak_door", field_57154),
            method_68177("minecraft:dark_oak_door", field_57162),
            method_68177("minecraft:dark_oak_door", field_57229),
            method_68177("minecraft:dark_oak_door", field_57237),
            method_68177("minecraft:dark_oak_door", field_57200),
            method_68177("minecraft:dark_oak_door", field_57208),
            method_68177("minecraft:dark_oak_door", field_57282),
            method_68177("minecraft:dark_oak_door", field_57290)
        );
        putStates(
            3162,
            method_68177("minecraft:dark_oak_door", field_57156),
            method_68177("minecraft:dark_oak_door", field_57156),
            method_68177("minecraft:dark_oak_door", field_57164),
            method_68177("minecraft:dark_oak_door", field_57231),
            method_68177("minecraft:dark_oak_door", field_57239),
            method_68177("minecraft:dark_oak_door", field_57202),
            method_68177("minecraft:dark_oak_door", field_57210),
            method_68177("minecraft:dark_oak_door", field_57284),
            method_68177("minecraft:dark_oak_door", field_57292)
        );
        putStates(
            3163,
            method_68177("minecraft:dark_oak_door", field_57158),
            method_68177("minecraft:dark_oak_door", field_57158),
            method_68177("minecraft:dark_oak_door", field_57218),
            method_68177("minecraft:dark_oak_door", field_57233),
            method_68177("minecraft:dark_oak_door", field_57241),
            method_68177("minecraft:dark_oak_door", field_57204),
            method_68177("minecraft:dark_oak_door", field_57212),
            method_68177("minecraft:dark_oak_door", field_57286),
            method_68177("minecraft:dark_oak_door", field_57294)
        );
        putStates(3168, method_68177("minecraft:end_rod", field_57191), method_68177("minecraft:end_rod", field_57191));
        putStates(3169, method_68177("minecraft:end_rod", field_57215), method_68177("minecraft:end_rod", field_57215));
        putStates(3170, method_68177("minecraft:end_rod", field_57221), method_68177("minecraft:end_rod", field_57221));
        putStates(3171, method_68177("minecraft:end_rod", field_57192), method_68177("minecraft:end_rod", field_57192));
        putStates(3172, method_68177("minecraft:end_rod", field_57274), method_68177("minecraft:end_rod", field_57274));
        putStates(3173, method_68177("minecraft:end_rod", field_57146), method_68177("minecraft:end_rod", field_57146));
        putStates(
            3184,
            method_68177("minecraft:chorus_plant", field_57321),
            method_68177("minecraft:chorus_plant", field_57321),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57374),
            method_68177("minecraft:chorus_plant", field_57376),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57375),
            method_68177("minecraft:chorus_plant", field_57377),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57380),
            method_68177("minecraft:chorus_plant", field_57381),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57378),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57379),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", field_57383),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", field_57382),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "false", "east", "true", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "false", "north", "true", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "false", "south", "true", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "false", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "false", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "false", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "false", "up", "true", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "true", "up", "false", "west", "false")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "true", "up", "false", "west", "true")),
            method_68177("minecraft:chorus_plant", Map.of("down", "true", "east", "true", "north", "true", "south", "true", "up", "true", "west", "false")),
            method_68177("minecraft:chorus_plant", field_57384)
        );
        putStates(3200, method_68177("minecraft:chorus_flower", field_57490), method_68177("minecraft:chorus_flower", field_57490));
        putStates(3201, method_68177("minecraft:chorus_flower", field_57495), method_68177("minecraft:chorus_flower", field_57495));
        putStates(3202, method_68177("minecraft:chorus_flower", field_57506), method_68177("minecraft:chorus_flower", field_57506));
        putStates(3203, method_68177("minecraft:chorus_flower", field_57116), method_68177("minecraft:chorus_flower", field_57116));
        putStates(3204, method_68177("minecraft:chorus_flower", field_57117), method_68177("minecraft:chorus_flower", field_57117));
        putStates(3205, method_68177("minecraft:chorus_flower", field_57118), method_68177("minecraft:chorus_flower", field_57118));
        putStates(3216, method_68178("minecraft:purpur_block"), method_68178("minecraft:purpur_block"));
        putStates(3232, method_68177("minecraft:purpur_pillar", field_57124), method_68177("minecraft:purpur_pillar", field_57124));
        putStates(3236, method_68177("minecraft:purpur_pillar", field_57123), method_68177("minecraft:purpur_pillar", field_57123));
        putStates(3240, method_68177("minecraft:purpur_pillar", field_57125), method_68177("minecraft:purpur_pillar", field_57125));
        putStates(
            3248,
            method_68177("minecraft:purpur_stairs", field_57269),
            method_68177("minecraft:purpur_stairs", field_57253),
            method_68177("minecraft:purpur_stairs", field_57257),
            method_68177("minecraft:purpur_stairs", field_57261),
            method_68177("minecraft:purpur_stairs", field_57265),
            method_68177("minecraft:purpur_stairs", field_57269)
        );
        putStates(
            3249,
            method_68177("minecraft:purpur_stairs", field_57324),
            method_68177("minecraft:purpur_stairs", field_57256),
            method_68177("minecraft:purpur_stairs", field_57260),
            method_68177("minecraft:purpur_stairs", field_57264),
            method_68177("minecraft:purpur_stairs", field_57268),
            method_68177("minecraft:purpur_stairs", field_57324)
        );
        putStates(
            3250,
            method_68177("minecraft:purpur_stairs", field_57323),
            method_68177("minecraft:purpur_stairs", field_57255),
            method_68177("minecraft:purpur_stairs", field_57259),
            method_68177("minecraft:purpur_stairs", field_57263),
            method_68177("minecraft:purpur_stairs", field_57267),
            method_68177("minecraft:purpur_stairs", field_57323)
        );
        putStates(
            3251,
            method_68177("minecraft:purpur_stairs", field_57322),
            method_68177("minecraft:purpur_stairs", field_57254),
            method_68177("minecraft:purpur_stairs", field_57258),
            method_68177("minecraft:purpur_stairs", field_57262),
            method_68177("minecraft:purpur_stairs", field_57266),
            method_68177("minecraft:purpur_stairs", field_57322)
        );
        putStates(
            3252,
            method_68177("minecraft:purpur_stairs", field_57298),
            method_68177("minecraft:purpur_stairs", field_57334),
            method_68177("minecraft:purpur_stairs", field_57338),
            method_68177("minecraft:purpur_stairs", field_57342),
            method_68177("minecraft:purpur_stairs", field_57346),
            method_68177("minecraft:purpur_stairs", field_57298)
        );
        putStates(
            3253,
            method_68177("minecraft:purpur_stairs", field_57301),
            method_68177("minecraft:purpur_stairs", field_57337),
            method_68177("minecraft:purpur_stairs", field_57341),
            method_68177("minecraft:purpur_stairs", field_57345),
            method_68177("minecraft:purpur_stairs", field_57297),
            method_68177("minecraft:purpur_stairs", field_57301)
        );
        putStates(
            3254,
            method_68177("minecraft:purpur_stairs", field_57300),
            method_68177("minecraft:purpur_stairs", field_57336),
            method_68177("minecraft:purpur_stairs", field_57340),
            method_68177("minecraft:purpur_stairs", field_57344),
            method_68177("minecraft:purpur_stairs", field_57296),
            method_68177("minecraft:purpur_stairs", field_57300)
        );
        putStates(
            3255,
            method_68177("minecraft:purpur_stairs", field_57299),
            method_68177("minecraft:purpur_stairs", field_57335),
            method_68177("minecraft:purpur_stairs", field_57339),
            method_68177("minecraft:purpur_stairs", field_57343),
            method_68177("minecraft:purpur_stairs", field_57347),
            method_68177("minecraft:purpur_stairs", field_57299)
        );
        putStates(3264, method_68177("minecraft:purpur_slab", field_57481), method_68177("minecraft:purpur_double_slab", Map.of("variant", "default")));
        putStates(
            3280, method_68177("minecraft:purpur_slab", field_57480), method_68177("minecraft:purpur_slab", Map.of("half", "bottom", "variant", "default"))
        );
        putStates(3288, method_68177("minecraft:purpur_slab", field_57482), method_68177("minecraft:purpur_slab", Map.of("half", "top", "variant", "default")));
        putStates(3296, method_68178("minecraft:end_stone_bricks"), method_68178("minecraft:end_bricks"));
        putStates(3312, method_68177("minecraft:beetroots", field_57490), method_68177("minecraft:beetroots", field_57490));
        putStates(3313, method_68177("minecraft:beetroots", field_57495), method_68177("minecraft:beetroots", field_57495));
        putStates(3314, method_68177("minecraft:beetroots", field_57506), method_68177("minecraft:beetroots", field_57506));
        putStates(3315, method_68177("minecraft:beetroots", field_57116), method_68177("minecraft:beetroots", field_57116));
    }

    private static void method_68184() {
        putStates(3328, method_68178("minecraft:grass_path"), method_68178("minecraft:grass_path"));
        putStates(3344, method_68178("minecraft:end_gateway"), method_68178("minecraft:end_gateway"));
        putStates(3360, method_68177("minecraft:repeating_command_block", field_57140), method_68177("minecraft:repeating_command_block", field_57140));
        putStates(3361, method_68177("minecraft:repeating_command_block", field_57216), method_68177("minecraft:repeating_command_block", field_57216));
        putStates(3362, method_68177("minecraft:repeating_command_block", field_57222), method_68177("minecraft:repeating_command_block", field_57222));
        putStates(3363, method_68177("minecraft:repeating_command_block", field_57193), method_68177("minecraft:repeating_command_block", field_57193));
        putStates(3364, method_68177("minecraft:repeating_command_block", field_57275), method_68177("minecraft:repeating_command_block", field_57275));
        putStates(3365, method_68177("minecraft:repeating_command_block", field_57147), method_68177("minecraft:repeating_command_block", field_57147));
        putStates(3368, method_68177("minecraft:repeating_command_block", field_57141), method_68177("minecraft:repeating_command_block", field_57141));
        putStates(3369, method_68177("minecraft:repeating_command_block", field_57217), method_68177("minecraft:repeating_command_block", field_57217));
        putStates(3370, method_68177("minecraft:repeating_command_block", field_57223), method_68177("minecraft:repeating_command_block", field_57223));
        putStates(3371, method_68177("minecraft:repeating_command_block", field_57194), method_68177("minecraft:repeating_command_block", field_57194));
        putStates(3372, method_68177("minecraft:repeating_command_block", field_57276), method_68177("minecraft:repeating_command_block", field_57276));
        putStates(3373, method_68177("minecraft:repeating_command_block", field_57148), method_68177("minecraft:repeating_command_block", field_57148));
        putStates(3376, method_68177("minecraft:chain_command_block", field_57140), method_68177("minecraft:chain_command_block", field_57140));
        putStates(3377, method_68177("minecraft:chain_command_block", field_57216), method_68177("minecraft:chain_command_block", field_57216));
        putStates(3378, method_68177("minecraft:chain_command_block", field_57222), method_68177("minecraft:chain_command_block", field_57222));
        putStates(3379, method_68177("minecraft:chain_command_block", field_57193), method_68177("minecraft:chain_command_block", field_57193));
        putStates(3380, method_68177("minecraft:chain_command_block", field_57275), method_68177("minecraft:chain_command_block", field_57275));
        putStates(3381, method_68177("minecraft:chain_command_block", field_57147), method_68177("minecraft:chain_command_block", field_57147));
        putStates(3384, method_68177("minecraft:chain_command_block", field_57141), method_68177("minecraft:chain_command_block", field_57141));
        putStates(3385, method_68177("minecraft:chain_command_block", field_57217), method_68177("minecraft:chain_command_block", field_57217));
        putStates(3386, method_68177("minecraft:chain_command_block", field_57223), method_68177("minecraft:chain_command_block", field_57223));
        putStates(3387, method_68177("minecraft:chain_command_block", field_57194), method_68177("minecraft:chain_command_block", field_57194));
        putStates(3388, method_68177("minecraft:chain_command_block", field_57276), method_68177("minecraft:chain_command_block", field_57276));
        putStates(3389, method_68177("minecraft:chain_command_block", field_57148), method_68177("minecraft:chain_command_block", field_57148));
        putStates(3392, method_68177("minecraft:frosted_ice", field_57490), method_68177("minecraft:frosted_ice", field_57490));
        putStates(3393, method_68177("minecraft:frosted_ice", field_57495), method_68177("minecraft:frosted_ice", field_57495));
        putStates(3394, method_68177("minecraft:frosted_ice", field_57506), method_68177("minecraft:frosted_ice", field_57506));
        putStates(3395, method_68177("minecraft:frosted_ice", field_57116), method_68177("minecraft:frosted_ice", field_57116));
        putStates(3408, method_68178("minecraft:magma_block"), method_68178("minecraft:magma"));
        putStates(3424, method_68178("minecraft:nether_wart_block"), method_68178("minecraft:nether_wart_block"));
        putStates(3440, method_68178("minecraft:red_nether_bricks"), method_68178("minecraft:red_nether_brick"));
        putStates(3456, method_68177("minecraft:bone_block", field_57124), method_68177("minecraft:bone_block", field_57124));
        putStates(3460, method_68177("minecraft:bone_block", field_57123), method_68177("minecraft:bone_block", field_57123));
        putStates(3464, method_68177("minecraft:bone_block", field_57125), method_68177("minecraft:bone_block", field_57125));
        putStates(3472, method_68178("minecraft:structure_void"), method_68178("minecraft:structure_void"));
        putStates(3488, method_68177("minecraft:observer", field_57144), method_68177("minecraft:observer", field_57144));
        putStates(3489, method_68177("minecraft:observer", field_57272), method_68177("minecraft:observer", field_57272));
        putStates(3490, method_68177("minecraft:observer", field_57242), method_68177("minecraft:observer", field_57242));
        putStates(3491, method_68177("minecraft:observer", field_57213), method_68177("minecraft:observer", field_57213));
        putStates(3492, method_68177("minecraft:observer", field_57295), method_68177("minecraft:observer", field_57295));
        putStates(3493, method_68177("minecraft:observer", field_57219), method_68177("minecraft:observer", field_57219));
        putStates(3496, method_68177("minecraft:observer", field_57145), method_68177("minecraft:observer", field_57145));
        putStates(3497, method_68177("minecraft:observer", field_57273), method_68177("minecraft:observer", field_57273));
        putStates(3498, method_68177("minecraft:observer", field_57243), method_68177("minecraft:observer", field_57243));
        putStates(3499, method_68177("minecraft:observer", field_57214), method_68177("minecraft:observer", field_57214));
        putStates(3500, method_68177("minecraft:observer", field_57244), method_68177("minecraft:observer", field_57244));
        putStates(3501, method_68177("minecraft:observer", field_57220), method_68177("minecraft:observer", field_57220));
        putStates(3504, method_68177("minecraft:white_shulker_box", field_57191), method_68177("minecraft:white_shulker_box", field_57191));
        putStates(3505, method_68177("minecraft:white_shulker_box", field_57215), method_68177("minecraft:white_shulker_box", field_57215));
        putStates(3506, method_68177("minecraft:white_shulker_box", field_57221), method_68177("minecraft:white_shulker_box", field_57221));
        putStates(3507, method_68177("minecraft:white_shulker_box", field_57192), method_68177("minecraft:white_shulker_box", field_57192));
        putStates(3508, method_68177("minecraft:white_shulker_box", field_57274), method_68177("minecraft:white_shulker_box", field_57274));
        putStates(3509, method_68177("minecraft:white_shulker_box", field_57146), method_68177("minecraft:white_shulker_box", field_57146));
        putStates(3520, method_68177("minecraft:orange_shulker_box", field_57191), method_68177("minecraft:orange_shulker_box", field_57191));
        putStates(3521, method_68177("minecraft:orange_shulker_box", field_57215), method_68177("minecraft:orange_shulker_box", field_57215));
        putStates(3522, method_68177("minecraft:orange_shulker_box", field_57221), method_68177("minecraft:orange_shulker_box", field_57221));
        putStates(3523, method_68177("minecraft:orange_shulker_box", field_57192), method_68177("minecraft:orange_shulker_box", field_57192));
        putStates(3524, method_68177("minecraft:orange_shulker_box", field_57274), method_68177("minecraft:orange_shulker_box", field_57274));
        putStates(3525, method_68177("minecraft:orange_shulker_box", field_57146), method_68177("minecraft:orange_shulker_box", field_57146));
        putStates(3536, method_68177("minecraft:magenta_shulker_box", field_57191), method_68177("minecraft:magenta_shulker_box", field_57191));
        putStates(3537, method_68177("minecraft:magenta_shulker_box", field_57215), method_68177("minecraft:magenta_shulker_box", field_57215));
        putStates(3538, method_68177("minecraft:magenta_shulker_box", field_57221), method_68177("minecraft:magenta_shulker_box", field_57221));
        putStates(3539, method_68177("minecraft:magenta_shulker_box", field_57192), method_68177("minecraft:magenta_shulker_box", field_57192));
        putStates(3540, method_68177("minecraft:magenta_shulker_box", field_57274), method_68177("minecraft:magenta_shulker_box", field_57274));
        putStates(3541, method_68177("minecraft:magenta_shulker_box", field_57146), method_68177("minecraft:magenta_shulker_box", field_57146));
        putStates(3552, method_68177("minecraft:light_blue_shulker_box", field_57191), method_68177("minecraft:light_blue_shulker_box", field_57191));
        putStates(3553, method_68177("minecraft:light_blue_shulker_box", field_57215), method_68177("minecraft:light_blue_shulker_box", field_57215));
        putStates(3554, method_68177("minecraft:light_blue_shulker_box", field_57221), method_68177("minecraft:light_blue_shulker_box", field_57221));
        putStates(3555, method_68177("minecraft:light_blue_shulker_box", field_57192), method_68177("minecraft:light_blue_shulker_box", field_57192));
        putStates(3556, method_68177("minecraft:light_blue_shulker_box", field_57274), method_68177("minecraft:light_blue_shulker_box", field_57274));
        putStates(3557, method_68177("minecraft:light_blue_shulker_box", field_57146), method_68177("minecraft:light_blue_shulker_box", field_57146));
        putStates(3568, method_68177("minecraft:yellow_shulker_box", field_57191), method_68177("minecraft:yellow_shulker_box", field_57191));
        putStates(3569, method_68177("minecraft:yellow_shulker_box", field_57215), method_68177("minecraft:yellow_shulker_box", field_57215));
        putStates(3570, method_68177("minecraft:yellow_shulker_box", field_57221), method_68177("minecraft:yellow_shulker_box", field_57221));
        putStates(3571, method_68177("minecraft:yellow_shulker_box", field_57192), method_68177("minecraft:yellow_shulker_box", field_57192));
        putStates(3572, method_68177("minecraft:yellow_shulker_box", field_57274), method_68177("minecraft:yellow_shulker_box", field_57274));
        putStates(3573, method_68177("minecraft:yellow_shulker_box", field_57146), method_68177("minecraft:yellow_shulker_box", field_57146));
    }

    private static void method_68185() {
        putStates(3584, method_68177("minecraft:lime_shulker_box", field_57191), method_68177("minecraft:lime_shulker_box", field_57191));
        putStates(3585, method_68177("minecraft:lime_shulker_box", field_57215), method_68177("minecraft:lime_shulker_box", field_57215));
        putStates(3586, method_68177("minecraft:lime_shulker_box", field_57221), method_68177("minecraft:lime_shulker_box", field_57221));
        putStates(3587, method_68177("minecraft:lime_shulker_box", field_57192), method_68177("minecraft:lime_shulker_box", field_57192));
        putStates(3588, method_68177("minecraft:lime_shulker_box", field_57274), method_68177("minecraft:lime_shulker_box", field_57274));
        putStates(3589, method_68177("minecraft:lime_shulker_box", field_57146), method_68177("minecraft:lime_shulker_box", field_57146));
        putStates(3600, method_68177("minecraft:pink_shulker_box", field_57191), method_68177("minecraft:pink_shulker_box", field_57191));
        putStates(3601, method_68177("minecraft:pink_shulker_box", field_57215), method_68177("minecraft:pink_shulker_box", field_57215));
        putStates(3602, method_68177("minecraft:pink_shulker_box", field_57221), method_68177("minecraft:pink_shulker_box", field_57221));
        putStates(3603, method_68177("minecraft:pink_shulker_box", field_57192), method_68177("minecraft:pink_shulker_box", field_57192));
        putStates(3604, method_68177("minecraft:pink_shulker_box", field_57274), method_68177("minecraft:pink_shulker_box", field_57274));
        putStates(3605, method_68177("minecraft:pink_shulker_box", field_57146), method_68177("minecraft:pink_shulker_box", field_57146));
        putStates(3616, method_68177("minecraft:gray_shulker_box", field_57191), method_68177("minecraft:gray_shulker_box", field_57191));
        putStates(3617, method_68177("minecraft:gray_shulker_box", field_57215), method_68177("minecraft:gray_shulker_box", field_57215));
        putStates(3618, method_68177("minecraft:gray_shulker_box", field_57221), method_68177("minecraft:gray_shulker_box", field_57221));
        putStates(3619, method_68177("minecraft:gray_shulker_box", field_57192), method_68177("minecraft:gray_shulker_box", field_57192));
        putStates(3620, method_68177("minecraft:gray_shulker_box", field_57274), method_68177("minecraft:gray_shulker_box", field_57274));
        putStates(3621, method_68177("minecraft:gray_shulker_box", field_57146), method_68177("minecraft:gray_shulker_box", field_57146));
        putStates(3632, method_68177("minecraft:light_gray_shulker_box", field_57191), method_68177("minecraft:silver_shulker_box", field_57191));
        putStates(3633, method_68177("minecraft:light_gray_shulker_box", field_57215), method_68177("minecraft:silver_shulker_box", field_57215));
        putStates(3634, method_68177("minecraft:light_gray_shulker_box", field_57221), method_68177("minecraft:silver_shulker_box", field_57221));
        putStates(3635, method_68177("minecraft:light_gray_shulker_box", field_57192), method_68177("minecraft:silver_shulker_box", field_57192));
        putStates(3636, method_68177("minecraft:light_gray_shulker_box", field_57274), method_68177("minecraft:silver_shulker_box", field_57274));
        putStates(3637, method_68177("minecraft:light_gray_shulker_box", field_57146), method_68177("minecraft:silver_shulker_box", field_57146));
        putStates(3648, method_68177("minecraft:cyan_shulker_box", field_57191), method_68177("minecraft:cyan_shulker_box", field_57191));
        putStates(3649, method_68177("minecraft:cyan_shulker_box", field_57215), method_68177("minecraft:cyan_shulker_box", field_57215));
        putStates(3650, method_68177("minecraft:cyan_shulker_box", field_57221), method_68177("minecraft:cyan_shulker_box", field_57221));
        putStates(3651, method_68177("minecraft:cyan_shulker_box", field_57192), method_68177("minecraft:cyan_shulker_box", field_57192));
        putStates(3652, method_68177("minecraft:cyan_shulker_box", field_57274), method_68177("minecraft:cyan_shulker_box", field_57274));
        putStates(3653, method_68177("minecraft:cyan_shulker_box", field_57146), method_68177("minecraft:cyan_shulker_box", field_57146));
        putStates(3664, method_68177("minecraft:purple_shulker_box", field_57191), method_68177("minecraft:purple_shulker_box", field_57191));
        putStates(3665, method_68177("minecraft:purple_shulker_box", field_57215), method_68177("minecraft:purple_shulker_box", field_57215));
        putStates(3666, method_68177("minecraft:purple_shulker_box", field_57221), method_68177("minecraft:purple_shulker_box", field_57221));
        putStates(3667, method_68177("minecraft:purple_shulker_box", field_57192), method_68177("minecraft:purple_shulker_box", field_57192));
        putStates(3668, method_68177("minecraft:purple_shulker_box", field_57274), method_68177("minecraft:purple_shulker_box", field_57274));
        putStates(3669, method_68177("minecraft:purple_shulker_box", field_57146), method_68177("minecraft:purple_shulker_box", field_57146));
        putStates(3680, method_68177("minecraft:blue_shulker_box", field_57191), method_68177("minecraft:blue_shulker_box", field_57191));
        putStates(3681, method_68177("minecraft:blue_shulker_box", field_57215), method_68177("minecraft:blue_shulker_box", field_57215));
        putStates(3682, method_68177("minecraft:blue_shulker_box", field_57221), method_68177("minecraft:blue_shulker_box", field_57221));
        putStates(3683, method_68177("minecraft:blue_shulker_box", field_57192), method_68177("minecraft:blue_shulker_box", field_57192));
        putStates(3684, method_68177("minecraft:blue_shulker_box", field_57274), method_68177("minecraft:blue_shulker_box", field_57274));
        putStates(3685, method_68177("minecraft:blue_shulker_box", field_57146), method_68177("minecraft:blue_shulker_box", field_57146));
        putStates(3696, method_68177("minecraft:brown_shulker_box", field_57191), method_68177("minecraft:brown_shulker_box", field_57191));
        putStates(3697, method_68177("minecraft:brown_shulker_box", field_57215), method_68177("minecraft:brown_shulker_box", field_57215));
        putStates(3698, method_68177("minecraft:brown_shulker_box", field_57221), method_68177("minecraft:brown_shulker_box", field_57221));
        putStates(3699, method_68177("minecraft:brown_shulker_box", field_57192), method_68177("minecraft:brown_shulker_box", field_57192));
        putStates(3700, method_68177("minecraft:brown_shulker_box", field_57274), method_68177("minecraft:brown_shulker_box", field_57274));
        putStates(3701, method_68177("minecraft:brown_shulker_box", field_57146), method_68177("minecraft:brown_shulker_box", field_57146));
        putStates(3712, method_68177("minecraft:green_shulker_box", field_57191), method_68177("minecraft:green_shulker_box", field_57191));
        putStates(3713, method_68177("minecraft:green_shulker_box", field_57215), method_68177("minecraft:green_shulker_box", field_57215));
        putStates(3714, method_68177("minecraft:green_shulker_box", field_57221), method_68177("minecraft:green_shulker_box", field_57221));
        putStates(3715, method_68177("minecraft:green_shulker_box", field_57192), method_68177("minecraft:green_shulker_box", field_57192));
        putStates(3716, method_68177("minecraft:green_shulker_box", field_57274), method_68177("minecraft:green_shulker_box", field_57274));
        putStates(3717, method_68177("minecraft:green_shulker_box", field_57146), method_68177("minecraft:green_shulker_box", field_57146));
        putStates(3728, method_68177("minecraft:red_shulker_box", field_57191), method_68177("minecraft:red_shulker_box", field_57191));
        putStates(3729, method_68177("minecraft:red_shulker_box", field_57215), method_68177("minecraft:red_shulker_box", field_57215));
        putStates(3730, method_68177("minecraft:red_shulker_box", field_57221), method_68177("minecraft:red_shulker_box", field_57221));
        putStates(3731, method_68177("minecraft:red_shulker_box", field_57192), method_68177("minecraft:red_shulker_box", field_57192));
        putStates(3732, method_68177("minecraft:red_shulker_box", field_57274), method_68177("minecraft:red_shulker_box", field_57274));
        putStates(3733, method_68177("minecraft:red_shulker_box", field_57146), method_68177("minecraft:red_shulker_box", field_57146));
        putStates(3744, method_68177("minecraft:black_shulker_box", field_57191), method_68177("minecraft:black_shulker_box", field_57191));
        putStates(3745, method_68177("minecraft:black_shulker_box", field_57215), method_68177("minecraft:black_shulker_box", field_57215));
        putStates(3746, method_68177("minecraft:black_shulker_box", field_57221), method_68177("minecraft:black_shulker_box", field_57221));
        putStates(3747, method_68177("minecraft:black_shulker_box", field_57192), method_68177("minecraft:black_shulker_box", field_57192));
        putStates(3748, method_68177("minecraft:black_shulker_box", field_57274), method_68177("minecraft:black_shulker_box", field_57274));
        putStates(3749, method_68177("minecraft:black_shulker_box", field_57146), method_68177("minecraft:black_shulker_box", field_57146));
        putStates(3760, method_68177("minecraft:white_glazed_terracotta", field_57192), method_68177("minecraft:white_glazed_terracotta", field_57192));
        putStates(3761, method_68177("minecraft:white_glazed_terracotta", field_57274), method_68177("minecraft:white_glazed_terracotta", field_57274));
        putStates(3762, method_68177("minecraft:white_glazed_terracotta", field_57221), method_68177("minecraft:white_glazed_terracotta", field_57221));
        putStates(3763, method_68177("minecraft:white_glazed_terracotta", field_57146), method_68177("minecraft:white_glazed_terracotta", field_57146));
        putStates(3776, method_68177("minecraft:orange_glazed_terracotta", field_57192), method_68177("minecraft:orange_glazed_terracotta", field_57192));
        putStates(3777, method_68177("minecraft:orange_glazed_terracotta", field_57274), method_68177("minecraft:orange_glazed_terracotta", field_57274));
        putStates(3778, method_68177("minecraft:orange_glazed_terracotta", field_57221), method_68177("minecraft:orange_glazed_terracotta", field_57221));
        putStates(3779, method_68177("minecraft:orange_glazed_terracotta", field_57146), method_68177("minecraft:orange_glazed_terracotta", field_57146));
        putStates(3792, method_68177("minecraft:magenta_glazed_terracotta", field_57192), method_68177("minecraft:magenta_glazed_terracotta", field_57192));
        putStates(3793, method_68177("minecraft:magenta_glazed_terracotta", field_57274), method_68177("minecraft:magenta_glazed_terracotta", field_57274));
        putStates(3794, method_68177("minecraft:magenta_glazed_terracotta", field_57221), method_68177("minecraft:magenta_glazed_terracotta", field_57221));
        putStates(3795, method_68177("minecraft:magenta_glazed_terracotta", field_57146), method_68177("minecraft:magenta_glazed_terracotta", field_57146));
        putStates(
            3808, method_68177("minecraft:light_blue_glazed_terracotta", field_57192), method_68177("minecraft:light_blue_glazed_terracotta", field_57192)
        );
        putStates(
            3809, method_68177("minecraft:light_blue_glazed_terracotta", field_57274), method_68177("minecraft:light_blue_glazed_terracotta", field_57274)
        );
        putStates(
            3810, method_68177("minecraft:light_blue_glazed_terracotta", field_57221), method_68177("minecraft:light_blue_glazed_terracotta", field_57221)
        );
        putStates(
            3811, method_68177("minecraft:light_blue_glazed_terracotta", field_57146), method_68177("minecraft:light_blue_glazed_terracotta", field_57146)
        );
        putStates(3824, method_68177("minecraft:yellow_glazed_terracotta", field_57192), method_68177("minecraft:yellow_glazed_terracotta", field_57192));
        putStates(3825, method_68177("minecraft:yellow_glazed_terracotta", field_57274), method_68177("minecraft:yellow_glazed_terracotta", field_57274));
        putStates(3826, method_68177("minecraft:yellow_glazed_terracotta", field_57221), method_68177("minecraft:yellow_glazed_terracotta", field_57221));
        putStates(3827, method_68177("minecraft:yellow_glazed_terracotta", field_57146), method_68177("minecraft:yellow_glazed_terracotta", field_57146));
    }

    private static void method_68186() {
        putStates(3840, method_68177("minecraft:lime_glazed_terracotta", field_57192), method_68177("minecraft:lime_glazed_terracotta", field_57192));
        putStates(3841, method_68177("minecraft:lime_glazed_terracotta", field_57274), method_68177("minecraft:lime_glazed_terracotta", field_57274));
        putStates(3842, method_68177("minecraft:lime_glazed_terracotta", field_57221), method_68177("minecraft:lime_glazed_terracotta", field_57221));
        putStates(3843, method_68177("minecraft:lime_glazed_terracotta", field_57146), method_68177("minecraft:lime_glazed_terracotta", field_57146));
        putStates(3856, method_68177("minecraft:pink_glazed_terracotta", field_57192), method_68177("minecraft:pink_glazed_terracotta", field_57192));
        putStates(3857, method_68177("minecraft:pink_glazed_terracotta", field_57274), method_68177("minecraft:pink_glazed_terracotta", field_57274));
        putStates(3858, method_68177("minecraft:pink_glazed_terracotta", field_57221), method_68177("minecraft:pink_glazed_terracotta", field_57221));
        putStates(3859, method_68177("minecraft:pink_glazed_terracotta", field_57146), method_68177("minecraft:pink_glazed_terracotta", field_57146));
        putStates(3872, method_68177("minecraft:gray_glazed_terracotta", field_57192), method_68177("minecraft:gray_glazed_terracotta", field_57192));
        putStates(3873, method_68177("minecraft:gray_glazed_terracotta", field_57274), method_68177("minecraft:gray_glazed_terracotta", field_57274));
        putStates(3874, method_68177("minecraft:gray_glazed_terracotta", field_57221), method_68177("minecraft:gray_glazed_terracotta", field_57221));
        putStates(3875, method_68177("minecraft:gray_glazed_terracotta", field_57146), method_68177("minecraft:gray_glazed_terracotta", field_57146));
        putStates(3888, method_68177("minecraft:light_gray_glazed_terracotta", field_57192), method_68177("minecraft:silver_glazed_terracotta", field_57192));
        putStates(3889, method_68177("minecraft:light_gray_glazed_terracotta", field_57274), method_68177("minecraft:silver_glazed_terracotta", field_57274));
        putStates(3890, method_68177("minecraft:light_gray_glazed_terracotta", field_57221), method_68177("minecraft:silver_glazed_terracotta", field_57221));
        putStates(3891, method_68177("minecraft:light_gray_glazed_terracotta", field_57146), method_68177("minecraft:silver_glazed_terracotta", field_57146));
        putStates(3904, method_68177("minecraft:cyan_glazed_terracotta", field_57192), method_68177("minecraft:cyan_glazed_terracotta", field_57192));
        putStates(3905, method_68177("minecraft:cyan_glazed_terracotta", field_57274), method_68177("minecraft:cyan_glazed_terracotta", field_57274));
        putStates(3906, method_68177("minecraft:cyan_glazed_terracotta", field_57221), method_68177("minecraft:cyan_glazed_terracotta", field_57221));
        putStates(3907, method_68177("minecraft:cyan_glazed_terracotta", field_57146), method_68177("minecraft:cyan_glazed_terracotta", field_57146));
        putStates(3920, method_68177("minecraft:purple_glazed_terracotta", field_57192), method_68177("minecraft:purple_glazed_terracotta", field_57192));
        putStates(3921, method_68177("minecraft:purple_glazed_terracotta", field_57274), method_68177("minecraft:purple_glazed_terracotta", field_57274));
        putStates(3922, method_68177("minecraft:purple_glazed_terracotta", field_57221), method_68177("minecraft:purple_glazed_terracotta", field_57221));
        putStates(3923, method_68177("minecraft:purple_glazed_terracotta", field_57146), method_68177("minecraft:purple_glazed_terracotta", field_57146));
        putStates(3936, method_68177("minecraft:blue_glazed_terracotta", field_57192), method_68177("minecraft:blue_glazed_terracotta", field_57192));
        putStates(3937, method_68177("minecraft:blue_glazed_terracotta", field_57274), method_68177("minecraft:blue_glazed_terracotta", field_57274));
        putStates(3938, method_68177("minecraft:blue_glazed_terracotta", field_57221), method_68177("minecraft:blue_glazed_terracotta", field_57221));
        putStates(3939, method_68177("minecraft:blue_glazed_terracotta", field_57146), method_68177("minecraft:blue_glazed_terracotta", field_57146));
        putStates(3952, method_68177("minecraft:brown_glazed_terracotta", field_57192), method_68177("minecraft:brown_glazed_terracotta", field_57192));
        putStates(3953, method_68177("minecraft:brown_glazed_terracotta", field_57274), method_68177("minecraft:brown_glazed_terracotta", field_57274));
        putStates(3954, method_68177("minecraft:brown_glazed_terracotta", field_57221), method_68177("minecraft:brown_glazed_terracotta", field_57221));
        putStates(3955, method_68177("minecraft:brown_glazed_terracotta", field_57146), method_68177("minecraft:brown_glazed_terracotta", field_57146));
        putStates(3968, method_68177("minecraft:green_glazed_terracotta", field_57192), method_68177("minecraft:green_glazed_terracotta", field_57192));
        putStates(3969, method_68177("minecraft:green_glazed_terracotta", field_57274), method_68177("minecraft:green_glazed_terracotta", field_57274));
        putStates(3970, method_68177("minecraft:green_glazed_terracotta", field_57221), method_68177("minecraft:green_glazed_terracotta", field_57221));
        putStates(3971, method_68177("minecraft:green_glazed_terracotta", field_57146), method_68177("minecraft:green_glazed_terracotta", field_57146));
        putStates(3984, method_68177("minecraft:red_glazed_terracotta", field_57192), method_68177("minecraft:red_glazed_terracotta", field_57192));
        putStates(3985, method_68177("minecraft:red_glazed_terracotta", field_57274), method_68177("minecraft:red_glazed_terracotta", field_57274));
        putStates(3986, method_68177("minecraft:red_glazed_terracotta", field_57221), method_68177("minecraft:red_glazed_terracotta", field_57221));
        putStates(3987, method_68177("minecraft:red_glazed_terracotta", field_57146), method_68177("minecraft:red_glazed_terracotta", field_57146));
        putStates(4000, method_68177("minecraft:black_glazed_terracotta", field_57192), method_68177("minecraft:black_glazed_terracotta", field_57192));
        putStates(4001, method_68177("minecraft:black_glazed_terracotta", field_57274), method_68177("minecraft:black_glazed_terracotta", field_57274));
        putStates(4002, method_68177("minecraft:black_glazed_terracotta", field_57221), method_68177("minecraft:black_glazed_terracotta", field_57221));
        putStates(4003, method_68177("minecraft:black_glazed_terracotta", field_57146), method_68177("minecraft:black_glazed_terracotta", field_57146));
        putStates(4016, method_68178("minecraft:white_concrete"), method_68177("minecraft:concrete", field_57170));
        putStates(4017, method_68178("minecraft:orange_concrete"), method_68177("minecraft:concrete", field_57139));
        putStates(4018, method_68178("minecraft:magenta_concrete"), method_68177("minecraft:concrete", field_57138));
        putStates(4019, method_68178("minecraft:light_blue_concrete"), method_68177("minecraft:concrete", field_57136));
        putStates(4020, method_68178("minecraft:yellow_concrete"), method_68177("minecraft:concrete", field_57171));
        putStates(4021, method_68178("minecraft:lime_concrete"), method_68177("minecraft:concrete", field_57137));
        putStates(4022, method_68178("minecraft:pink_concrete"), method_68177("minecraft:concrete", field_57166));
        putStates(4023, method_68178("minecraft:gray_concrete"), method_68177("minecraft:concrete", field_57134));
        putStates(4024, method_68178("minecraft:light_gray_concrete"), method_68177("minecraft:concrete", field_57169));
        putStates(4025, method_68178("minecraft:cyan_concrete"), method_68177("minecraft:concrete", field_57133));
        putStates(4026, method_68178("minecraft:purple_concrete"), method_68177("minecraft:concrete", field_57167));
        putStates(4027, method_68178("minecraft:blue_concrete"), method_68177("minecraft:concrete", field_57131));
        putStates(4028, method_68178("minecraft:brown_concrete"), method_68177("minecraft:concrete", field_57132));
        putStates(4029, method_68178("minecraft:green_concrete"), method_68177("minecraft:concrete", field_57135));
        putStates(4030, method_68178("minecraft:red_concrete"), method_68177("minecraft:concrete", field_57168));
        putStates(4031, method_68178("minecraft:black_concrete"), method_68177("minecraft:concrete", field_57130));
        putStates(4032, method_68178("minecraft:white_concrete_powder"), method_68177("minecraft:concrete_powder", field_57170));
        putStates(4033, method_68178("minecraft:orange_concrete_powder"), method_68177("minecraft:concrete_powder", field_57139));
        putStates(4034, method_68178("minecraft:magenta_concrete_powder"), method_68177("minecraft:concrete_powder", field_57138));
        putStates(4035, method_68178("minecraft:light_blue_concrete_powder"), method_68177("minecraft:concrete_powder", field_57136));
        putStates(4036, method_68178("minecraft:yellow_concrete_powder"), method_68177("minecraft:concrete_powder", field_57171));
        putStates(4037, method_68178("minecraft:lime_concrete_powder"), method_68177("minecraft:concrete_powder", field_57137));
        putStates(4038, method_68178("minecraft:pink_concrete_powder"), method_68177("minecraft:concrete_powder", field_57166));
        putStates(4039, method_68178("minecraft:gray_concrete_powder"), method_68177("minecraft:concrete_powder", field_57134));
        putStates(4040, method_68178("minecraft:light_gray_concrete_powder"), method_68177("minecraft:concrete_powder", field_57169));
        putStates(4041, method_68178("minecraft:cyan_concrete_powder"), method_68177("minecraft:concrete_powder", field_57133));
        putStates(4042, method_68178("minecraft:purple_concrete_powder"), method_68177("minecraft:concrete_powder", field_57167));
        putStates(4043, method_68178("minecraft:blue_concrete_powder"), method_68177("minecraft:concrete_powder", field_57131));
        putStates(4044, method_68178("minecraft:brown_concrete_powder"), method_68177("minecraft:concrete_powder", field_57132));
        putStates(4045, method_68178("minecraft:green_concrete_powder"), method_68177("minecraft:concrete_powder", field_57135));
        putStates(4046, method_68178("minecraft:red_concrete_powder"), method_68177("minecraft:concrete_powder", field_57168));
        putStates(4047, method_68178("minecraft:black_concrete_powder"), method_68177("minecraft:concrete_powder", field_57130));
        putStates(4080, method_68177("minecraft:structure_block", Map.of("mode", "save")), method_68177("minecraft:structure_block", Map.of("mode", "save")));
        putStates(4081, method_68177("minecraft:structure_block", Map.of("mode", "load")), method_68177("minecraft:structure_block", Map.of("mode", "load")));
        putStates(
            4082, method_68177("minecraft:structure_block", Map.of("mode", "corner")), method_68177("minecraft:structure_block", Map.of("mode", "corner"))
        );
        putStates(4083, method_68177("minecraft:structure_block", Map.of("mode", "data")), method_68177("minecraft:structure_block", Map.of("mode", "data")));
    }

    static {
        OLD_STATE_TO_ID.defaultReturnValue(-1);
        putStatesFromBlocks0To15();
        putStatesFromBlocks16To31();
        putStatesFromBlocks32To47();
        method_68179();
        method_68180();
        putStatesFromBlocks64To79();
        putStatesFromBlocks80To95();
        putStatesFromBlocks96To111();
        putStatesFromBlocks112To127();
        putStatesFromBlocks128To143();
        putStatesFromBlocks144To159();
        method_68181();
        method_68182();
        method_68183();
        method_68184();
        method_68185();
        method_68186();
        fillEmptyStates();
    }
}

