package com.example.voiceblockremover.client;

import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class RussianBlockDictionary {
    private static final Map<String, String> MAP = new LinkedHashMap<>();

    static {
        MAP.put("песок душ", "minecraft:soul_sand");
        MAP.put("почва душ", "minecraft:soul_soil");
        MAP.put("красный песок", "minecraft:red_sand");
        MAP.put("глубинный сланец", "minecraft:deepslate");
        MAP.put("колотый сланец", "minecraft:cobbled_deepslate");
        MAP.put("адский камень", "minecraft:netherrack");
        MAP.put("незерак", "minecraft:netherrack");
        MAP.put("эндерняк", "minecraft:end_stone");
        MAP.put("камень края", "minecraft:end_stone");
        MAP.put("булыжник", "minecraft:cobblestone");
        MAP.put("камень", "minecraft:stone");
        MAP.put("земля", "minecraft:dirt");
        MAP.put("дерн", "minecraft:grass_block");
        MAP.put("дёрн", "minecraft:grass_block");
        MAP.put("трава", "minecraft:grass_block");
        MAP.put("песок", "minecraft:sand");
        MAP.put("гравий", "minecraft:gravel");
        MAP.put("глина", "minecraft:clay");
        MAP.put("андезит", "minecraft:andesite");
        MAP.put("диорит", "minecraft:diorite");
        MAP.put("гранит", "minecraft:granite");
        MAP.put("туф", "minecraft:tuff");
        MAP.put("базальт", "minecraft:basalt");
        MAP.put("обсидиан", "minecraft:obsidian");
        MAP.put("бедрок", "minecraft:bedrock");
        MAP.put("коренная порода", "minecraft:bedrock");

        MAP.put("дубовые доски", "minecraft:oak_planks");
        MAP.put("берёзовые доски", "minecraft:birch_planks");
        MAP.put("березовые доски", "minecraft:birch_planks");
        MAP.put("еловые доски", "minecraft:spruce_planks");
        MAP.put("доски", "minecraft:oak_planks");
        MAP.put("дуб", "minecraft:oak_log");
        MAP.put("бревно", "minecraft:oak_log");
        MAP.put("дерево", "minecraft:oak_log");
        MAP.put("берёза", "minecraft:birch_log");
        MAP.put("береза", "minecraft:birch_log");
        MAP.put("ель", "minecraft:spruce_log");
        MAP.put("листва", "minecraft:oak_leaves");
        MAP.put("листья", "minecraft:oak_leaves");

        MAP.put("вода", "minecraft:water");
        MAP.put("воду", "minecraft:water");
        MAP.put("лава", "minecraft:lava");
        MAP.put("лаву", "minecraft:lava");
        MAP.put("лед", "minecraft:ice");
        MAP.put("лёд", "minecraft:ice");
        MAP.put("снег", "minecraft:snow_block");
        MAP.put("стекло", "minecraft:glass");

        MAP.put("угольная руда", "minecraft:coal_ore");
        MAP.put("уголь", "minecraft:coal_ore");
        MAP.put("железная руда", "minecraft:iron_ore");
        MAP.put("железо", "minecraft:iron_ore");
        MAP.put("золотая руда", "minecraft:gold_ore");
        MAP.put("золото", "minecraft:gold_ore");
        MAP.put("алмазная руда", "minecraft:diamond_ore");
        MAP.put("алмаз", "minecraft:diamond_ore");
        MAP.put("алмазы", "minecraft:diamond_ore");
        MAP.put("верстак", "minecraft:crafting_table");
        MAP.put("печка", "minecraft:furnace");
        MAP.put("печь", "minecraft:furnace");
        MAP.put("сундук", "minecraft:chest");
        MAP.put("факел", "minecraft:torch");
        MAP.put("шерсть", "minecraft:white_wool");
        MAP.put("кирпич", "minecraft:bricks");
        MAP.put("кирпичи", "minecraft:bricks");
        MAP.put("песчаник", "minecraft:sandstone");
        MAP.put("кактус", "minecraft:cactus");
        MAP.put("тыква", "minecraft:pumpkin");
        MAP.put("арбуз", "minecraft:melon");
        MAP.put("паутина", "minecraft:cobweb");
        MAP.put("динамит", "minecraft:tnt");
        MAP.put("тнт", "minecraft:tnt");

        MAP.put("stone", "minecraft:stone");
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
        MAP.put("cobblestone", "minecraft:cobblestone");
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
