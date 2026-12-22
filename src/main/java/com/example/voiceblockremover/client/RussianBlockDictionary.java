package com.example.voiceblockremover.client;

import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class RussianBlockDictionary {
    private static final Map<String, String> MAP = new LinkedHashMap<>();

    static {
        MAP.put("песок душ", "minecraft:soul_sand");
        MAP.put("песка душ", "minecraft:soul_sand");
        MAP.put("почва душ", "minecraft:soul_soil");
        MAP.put("красный песок", "minecraft:red_sand");
        MAP.put("глубинн", "minecraft:deepslate");
        MAP.put("адский камен", "minecraft:netherrack");
        MAP.put("незерак", "minecraft:netherrack");
        MAP.put("эндерн", "minecraft:end_stone");
        MAP.put("камень края", "minecraft:end_stone");
        MAP.put("коренн", "minecraft:bedrock");
        MAP.put("угольн", "minecraft:coal_ore");
        MAP.put("железн", "minecraft:iron_ore");
        MAP.put("золот", "minecraft:gold_ore");
        MAP.put("алмаз", "minecraft:diamond_ore");
        MAP.put("изумруд", "minecraft:emerald_ore");
        MAP.put("редстоун", "minecraft:redstone_ore");
        MAP.put("лазурит", "minecraft:lapis_ore");
        MAP.put("медн", "minecraft:copper_ore");
        MAP.put("дубовые доск", "minecraft:oak_planks");
        MAP.put("березовые доск", "minecraft:birch_planks");
        MAP.put("берёзовые доск", "minecraft:birch_planks");
        MAP.put("еловые доск", "minecraft:spruce_planks");

        MAP.put("булыж", "minecraft:cobblestone");
        MAP.put("камен", "minecraft:stone");
        MAP.put("камн", "minecraft:stone");
        MAP.put("земл", "minecraft:dirt");
        MAP.put("дёрн", "minecraft:grass_block");
        MAP.put("дерн", "minecraft:grass_block");
        MAP.put("трав", "minecraft:grass_block");
        MAP.put("песчан", "minecraft:sandstone");
        MAP.put("песк", "minecraft:sand");
        MAP.put("песок", "minecraft:sand");
        MAP.put("грави", "minecraft:gravel");
        MAP.put("глин", "minecraft:clay");
        MAP.put("андезит", "minecraft:andesite");
        MAP.put("диорит", "minecraft:diorite");
        MAP.put("гранит", "minecraft:granite");
        MAP.put("туф", "minecraft:tuff");
        MAP.put("базальт", "minecraft:basalt");
        MAP.put("сланец", "minecraft:deepslate");
        MAP.put("сланц", "minecraft:deepslate");
        MAP.put("обсидиан", "minecraft:obsidian");
        MAP.put("бедрок", "minecraft:bedrock");
        MAP.put("гряз", "minecraft:mud");
        MAP.put("мох", "minecraft:moss_block");
        MAP.put("мха", "minecraft:moss_block");

        MAP.put("доск", "minecraft:oak_planks");
        MAP.put("бревн", "minecraft:oak_log");
        MAP.put("брёвн", "minecraft:oak_log");
        MAP.put("дерев", "minecraft:oak_log");
        MAP.put("дуб", "minecraft:oak_log");
        MAP.put("берёз", "minecraft:birch_log");
        MAP.put("берез", "minecraft:birch_log");
        MAP.put("ель", "minecraft:spruce_log");
        MAP.put("сосн", "minecraft:spruce_log");
        MAP.put("листв", "minecraft:oak_leaves");
        MAP.put("листь", "minecraft:oak_leaves");
        MAP.put("кактус", "minecraft:cactus");
        MAP.put("тыкв", "minecraft:pumpkin");
        MAP.put("арбуз", "minecraft:melon");
        MAP.put("паутин", "minecraft:cobweb");

        MAP.put("вод", "minecraft:water");
        MAP.put("лав", "minecraft:lava");
        MAP.put("лёд", "minecraft:ice");
        MAP.put("лед", "minecraft:ice");
        MAP.put("льда", "minecraft:ice");
        MAP.put("снег", "minecraft:snow_block");
        MAP.put("снеж", "minecraft:snow_block");
        MAP.put("стекл", "minecraft:glass");

        MAP.put("угол", "minecraft:coal_ore");
        MAP.put("угл", "minecraft:coal_ore");
        MAP.put("желез", "minecraft:iron_ore");
        MAP.put("верстак", "minecraft:crafting_table");
        MAP.put("печк", "minecraft:furnace");
        MAP.put("печ", "minecraft:furnace");
        MAP.put("сундук", "minecraft:chest");
        MAP.put("факел", "minecraft:torch");
        MAP.put("шерст", "minecraft:white_wool");
        MAP.put("кирпич", "minecraft:bricks");
        MAP.put("динамит", "minecraft:tnt");
        MAP.put("тнт", "minecraft:tnt");
        MAP.put("кварц", "minecraft:quartz_block");
        MAP.put("сено", "minecraft:hay_block");
        MAP.put("сена", "minecraft:hay_block");

        MAP.put("stone", "minecraft:stone");
        MAP.put("cobblestone", "minecraft:cobblestone");
        MAP.put("dirt", "minecraft:dirt");
        MAP.put("grass", "minecraft:grass_block");
        MAP.put("sand", "minecraft:sand");
        MAP.put("gravel", "minecraft:gravel");
        MAP.put("wood", "minecraft:oak_log");
        MAP.put("water", "minecraft:water");
        MAP.put("lava", "minecraft:lava");
        MAP.put("glass", "minecraft:glass");
        MAP.put("bedrock", "minecraft:bedrock");
        MAP.put("obsidian", "minecraft:obsidian");
        MAP.put("diamond", "minecraft:diamond_ore");
    }

    public static Identifier findMatch(String spokenText) {
        String lower = spokenText.toLowerCase().trim();
        for (Map.Entry<String, String> entry : MAP.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return Identifier.tryParse(entry.getValue());
            }
        }
        return null;
    }
}
