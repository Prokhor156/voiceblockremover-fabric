package com.example.voiceblockremover.client;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RussianBlockDictionary {
    private static final Map<String, String> MAP = new LinkedHashMap<>();
    private static final List<String> SORTED_KEYS;
    private static List<BlockEntry> dynamicIndex = null;
    private static int lastRegistrySize = -1;

    private record BlockEntry(String normalizedName, Identifier id) {}

    private static void add(String id, String... forms) {
        for (String f : forms) {
            MAP.putIfAbsent(normalize(f), id);
        }
    }

    static {
        // Основные блоки, почвы, камни, руды, жидкости, Незер и Энд (основы + падежи + сокращения)
        add("minecraft:soul_sand", "песок душ", "песка душ", "песку душ", "песком душ", "душ песок");
        add("minecraft:soul_soil", "почва душ", "почвы душ", "почву душ", "почвой душ");
        add("minecraft:red_sand", "красный песок", "красного песка", "красным песком");
        add("minecraft:red_sandstone", "красный песчаник", "красного песчаника");
        add("minecraft:sandstone", "песчаник", "песчаника", "песчанику", "песчаником", "песчан");
        add("minecraft:sand", "песок", "песка", "песку", "песком", "пески", "песков", "sand");
        add("minecraft:gravel", "гравий", "гравия", "гравию", "гравием", "грави", "gravel");
        add("minecraft:coarse_dirt", "каменистая земля", "грубая земля");
        add("minecraft:rooted_dirt", "корнистая земля");
        add("minecraft:dirt", "земля", "земли", "земле", "землю", "землей", "земл", "dirt");
        add("minecraft:grass_block", "блок травы", "дерн", "дерна", "дерном", "трава", "травы", "траву", "травой", "травка", "grass");
        add("minecraft:podzol", "подзол", "подзола", "подзолом");
        add("minecraft:mycelium", "мицелий", "мицелия", "мицелием", "грибница", "грибницу");
        add("minecraft:dirt_path", "тропинка", "тропинки", "тропинку", "дорожка");
        add("minecraft:farmland", "пашня", "пашни", "пашню", "грядка", "грядки");
        add("minecraft:mud", "грязь", "грязи", "грязью", "гряз", "mud");
        add("minecraft:clay", "глина", "глины", "глину", "глиной", "глин", "clay");
        add("minecraft:moss_block", "блок мха", "мох", "мха", "мхом", "moss");

        add("minecraft:cobbled_deepslate", "колотый глубинный сланец", "колотый сланец", "булыжный сланец");
        add("minecraft:polished_deepslate", "полированный глубинный сланец", "полированный сланец");
        add("minecraft:deepslate_bricks", "сланцевые кирпичи", "сланцевый кирпич");
        add("minecraft:deepslate", "глубинный сланец", "глубинн", "сланец", "сланца", "сланцем", "сланц", "deepslate");
        add("minecraft:mossy_cobblestone", "замшелый булыжник", "замшелого булыжника");
        add("minecraft:cobblestone", "булыжник", "булыжника", "булыжником", "булыжники", "булыж", "cobble", "cobblestone");
        add("minecraft:stone_bricks", "каменные кирпичи", "каменный кирпич");
        add("minecraft:smooth_stone", "гладкий камень", "гладкого камня");
        add("minecraft:stone", "камень", "камня", "камню", "камнем", "камни", "камней", "камен", "камешек", "stone");
        add("minecraft:polished_granite", "полированный гранит", "полированного гранита");
        add("minecraft:granite", "гранит", "гранита", "гранитом", "granite");
        add("minecraft:polished_diorite", "полированный диорит", "полированного диорита");
        add("minecraft:diorite", "диорит", "диорита", "диоритом", "diorite");
        add("minecraft:polished_andesite", "полированный андезит", "полированного андезита");
        add("minecraft:andesite", "андезит", "андезита", "андезитом", "andesite");
        add("minecraft:tuff", "туф", "туфа", "туфом", "tuff");
        add("minecraft:calcite", "кальцит", "кальцита", "кальцитом", "calcite");
        add("minecraft:dripstone_block", "капельник", "капельника", "сталактит", "сталагмит");
        add("minecraft:basalt", "базальт", "базальта", "базальтом", "basalt");
        add("minecraft:crying_obsidian", "плачущий обсидиан", "плачущего обсидиана");
        add("minecraft:obsidian", "обсидиан", "обсидиана", "обсидианом", "обс", "obsidian");
        add("minecraft:bedrock", "бедрок", "бедрока", "бедроком", "коренная порода", "коренн", "bedrock");
        add("minecraft:blackstone", "чернокамень", "чернокамня", "черный камень", "blackstone");

        add("minecraft:netherrack", "незерак", "незерака", "незераком", "незер", "незера", "адский камень", "адского камня", "netherrack", "nether");
        add("minecraft:nether_bricks", "незерские кирпичи", "адские кирпичи", "адский кирпич", "незер кирпич");
        add("minecraft:nether_wart_block", "незерский нарост", "адский нарост");
        add("minecraft:shroomlight", "грибосвет", "грибосвета", "грибосветом");
        add("minecraft:glowstone", "светокамень", "светокамня", "глоустоун", "глоустоуна", "glowstone");
        add("minecraft:magma_block", "блок магмы", "магма", "магмы", "магму", "магмой", "magma");
        add("minecraft:end_stone", "эндерняк", "эндерняка", "эндерняком", "камень края", "эндстоун", "end stone");
        add("minecraft:purpur_block", "пурпур", "пурпура", "пурпурный блок");
        add("minecraft:ancient_debris", "древние обломки", "древний обломок", "обломки", "ancient debris");
        add("minecraft:quartz_block", "кварцевый блок", "блок кварца", "кварц", "кварца", "кварцем", "quartz");

        add("minecraft:water", "вода", "воды", "воду", "водой", "водичка", "водичку", "water");
        add("minecraft:lava", "лава", "лавы", "лаву", "лавой", "лавочка", "lava");
        add("minecraft:blue_ice", "синий лед", "синего льда");
        add("minecraft:packed_ice", "плотный лед", "упакованный лед");
        add("minecraft:ice", "лед", "льда", "льду", "льдом", "льдинка", "ice");
        add("minecraft:snow_block", "снег", "снега", "снегом", "снежный блок", "блок снега", "snow");
        add("minecraft:tinted_glass", "тонированное стекло", "темное стекло");
        add("minecraft:glass", "стекло", "стекла", "стеклу", "стеклом", "стеклянный блок", "glass");

        add("minecraft:coal_ore", "угольная руда", "уголь", "угля", "углем", "coal");
        add("minecraft:coal_block", "угольный блок", "блок угля");
        add("minecraft:iron_ore", "железная руда", "железо", "железа", "железом", "iron");
        add("minecraft:iron_block", "железный блок", "блок железа");
        add("minecraft:gold_ore", "золотая руда", "золото", "золота", "золотом", "gold");
        add("minecraft:gold_block", "золотой блок", "блок золота");
        add("minecraft:diamond_ore", "алмазная руда", "алмаз", "алмаза", "алмазом", "алмазы", "алмазов", "diamond");
        add("minecraft:diamond_block", "алмазный блок", "блок алмаза", "блок алмазов");
        add("minecraft:emerald_ore", "изумрудная руда", "изумруд", "изумруда", "изумруды", "emerald");
        add("minecraft:emerald_block", "изумрудный блок", "блок изумруда");
        add("minecraft:lapis_ore", "лазуритовая руда", "лазурит", "лазурита", "lapis");
        add("minecraft:redstone_ore", "редстоуновая руда", "редстоун", "редстоуна", "redstone");
        add("minecraft:copper_ore", "медная руда", "медь", "меди", "медью", "copper");
        add("minecraft:copper_block", "медный блок", "блок меди");
        add("minecraft:netherite_block", "незеритовый блок", "блок незерита", "незерит", "незерита");
        add("minecraft:amethyst_block", "аметистовый блок", "блок аметиста", "аметист", "аметиста");

        add("minecraft:crafting_table", "верстак", "верстака", "верстаком", "верст");
        add("minecraft:furnace", "печка", "печки", "печку", "печкой", "печь", "печи", "печью");
        add("minecraft:blast_furnace", "плавильная печь", "плавильня", "домна");
        add("minecraft:smoker", "коптильня", "коптильню");
        add("minecraft:chest", "сундук", "сундука", "сундуком", "сундуки");
        add("minecraft:ender_chest", "эндер сундук", "сундук края");
        add("minecraft:barrel", "бочка", "бочки", "бочку");
        add("minecraft:anvil", "наковальня", "наковальню");
        add("minecraft:enchanting_table", "стол зачарований", "стол зачарования", "чарка");
        add("minecraft:bookshelf", "книжная полка", "книжные полки", "полка", "полки");
        add("minecraft:tnt", "динамит", "динамита", "динамитом", "тнт", "взрывчатка", "tnt");
        add("minecraft:torch", "факел", "факела", "факелом", "факелы", "torch");
        add("minecraft:lantern", "фонарь", "фонаря", "фонарем", "фонари");
        add("minecraft:bricks", "кирпич", "кирпича", "кирпичом", "кирпичи", "кирпичный блок", "bricks");
        add("minecraft:sponge", "губка", "губки", "губку");
        add("minecraft:slime_block", "блок слизи", "слизь", "слайм блок");
        add("minecraft:honey_block", "блок меда", "медовый блок", "мед");
        add("minecraft:hay_block", "сноп сена", "сено", "сена", "сеном");
        add("minecraft:cobweb", "паутина", "паутины", "паутину", "паутиной");
        add("minecraft:ladder", "лестница", "лестницу", "стремянка");
        add("minecraft:piston", "поршень", "поршня", "поршнем");
        add("minecraft:sticky_piston", "липкий поршень");
        add("minecraft:hopper", "воронка", "воронку");
        add("minecraft:cactus", "кактус", "кактуса", "кактусом", "кактусы", "cactus");
        add("minecraft:sugar_cane", "тростник", "сахарный тростник");
        add("minecraft:bamboo", "бамбук", "бамбука", "бамбуком");
        add("minecraft:pumpkin", "тыква", "тыквы", "тыкву", "pumpkin");
        add("minecraft:melon", "арбуз", "арбуза", "арбузом", "melon");
        add("minecraft:sculk", "скалк", "скалка", "скалком");
        add("minecraft:spawner", "спавнер", "спавнера", "спавнером");
        add("minecraft:cake", "торт", "торта", "тортом");
        add("minecraft:prismarine", "призмарин", "призмарина");
        add("minecraft:oak_planks", "доски", "досок", "доске", "доску", "доска", "planks");
        add("minecraft:oak_leaves", "листва", "листвы", "листву", "листья", "листьев", "leaves");
        add("minecraft:oak_log", "дуб", "дуба", "дубом", "бревно", "бревна", "бревном", "дерево", "дерева", "деревом", "древесина", "wood");
        add("minecraft:oak_door", "дверь", "двери", "дверью");
        add("minecraft:oak_trapdoor", "люк", "люка", "люком");
        add("minecraft:oak_fence", "забор", "забора", "забором");
        add("minecraft:oak_stairs", "ступеньки", "ступени", "ступенек");
        add("minecraft:oak_slab", "плита", "плиты", "плиту", "полублок", "полублоки");
        add("minecraft:white_wool", "шерсть", "шерсти", "шерстью", "wool");
        add("minecraft:white_concrete", "бетон", "бетона", "бетоном", "concrete");
        add("minecraft:terracotta", "терракота", "терракоту", "керамика", "керамику");
        add("minecraft:white_carpet", "ковер", "ковра", "ковром", "коврик");
        add("minecraft:red_bed", "кровать", "кровати", "кроватью");

        // Автоматическое расширение: 12 пород дерева x все виды блоков
        String[][] woods = {
                {"oak", "дубовый", "дубовая", "дубовое", "дубовые", "дуб"},
                {"spruce", "еловый", "еловая", "еловое", "еловые", "ель"},
                {"birch", "березовый", "березовая", "березовое", "березовые", "береза"},
                {"jungle", "тропический", "тропическая", "тропическое", "тропические", "джунгли"},
                {"acacia", "акациевый", "акациевая", "акациевое", "акациевые", "акация"},
                {"dark_oak", "темно дубовый", "темно дубовая", "темно дубовое", "темно дубовые", "темный дуб"},
                {"mangrove", "мангровый", "мангровая", "мангровое", "мангровые", "мангр"},
                {"cherry", "вишневый", "вишневая", "вишневое", "вишневые", "вишня"},
                {"pale_oak", "бледно дубовый", "бледно дубовая", "бледно дубовое", "бледно дубовые", "бледный дуб"},
                {"bamboo", "бамбуковый", "бамбуковая", "бамбуковое", "бамбуковые", "бамбук"},
                {"crimson", "багровый", "багровая", "багровое", "багровые", "багровый"},
                {"warped", "искаженный", "искаженная", "искаженное", "искаженные", "искаженный"}
        };
        for (String[] w : woods) {
            String id = w[0], m = w[1], f = w[2], n = w[3], pl = w[4], base = w[5];
            add("minecraft:" + id + "_log", m + " бревно", n + " бревно", base);
            add("minecraft:" + id + "_leaves", f + " листва", pl + " листья");
            add("minecraft:" + id + "_planks", pl + " доски", pl + " досок", f + " доска");
            add("minecraft:" + id + "_stairs", pl + " ступеньки", pl + " ступени");
            add("minecraft:" + id + "_slab", f + " плита", f + " полублок");
            add("minecraft:" + id + "_fence", m + " забор");
            add("minecraft:" + id + "_door", f + " дверь");
            add("minecraft:" + id + "_trapdoor", m + " люк");
        }

        // Автоматическое расширение: 16 цветов x шерсть/бетон/цемент/керамика/стекло/ковры/кровати/шалкеры
        String[][] colors = {
                {"white", "белый", "белая", "белое"},
                {"orange", "оранжевый", "оранжевая", "оранжевое"},
                {"magenta", "пурпурный", "пурпурная", "пурпурное"},
                {"light_blue", "голубой", "голубая", "голубое"},
                {"yellow", "желтый", "желтая", "желтое"},
                {"lime", "лаймовый", "лаймовая", "лаймовое"},
                {"pink", "розовый", "розовая", "розовое"},
                {"gray", "серый", "серая", "серое"},
                {"light_gray", "светло серый", "светло серая", "светло серое"},
                {"cyan", "бирюзовый", "бирюзовая", "бирюзовое"},
                {"purple", "фиолетовый", "фиолетовая", "фиолетовое"},
                {"blue", "синий", "синяя", "синее"},
                {"brown", "коричневый", "коричневая", "коричневое"},
                {"green", "зеленый", "зеленая", "зеленое"},
                {"red", "красный", "красная", "красное"},
                {"black", "черный", "черная", "черное"}
        };
        for (String[] c : colors) {
            String id = c[0], m = c[1], f = c[2], n = c[3];
            add("minecraft:" + id + "_concrete_powder", m + " цемент", "сухой " + m + " бетон");
            add("minecraft:" + id + "_concrete", m + " бетон");
            add("minecraft:" + id + "_wool", f + " шерсть");
            add("minecraft:" + id + "_terracotta", f + " керамика", f + " терракота");
            add("minecraft:" + id + "_stained_glass", n + " стекло");
            add("minecraft:" + id + "_carpet", m + " ковер");
            add("minecraft:" + id + "_bed", f + " кровать");
            add("minecraft:" + id + "_shulker_box", m + " шалкер");
        }

        SORTED_KEYS = new ArrayList<>(MAP.keySet());
        SORTED_KEYS.sort(Comparator.comparingInt(String::length).reversed());
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT)
                .replace('ё', 'е')
                .replaceAll("[^\\p{L}\\p{N}\\s_:]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static void ensureDynamicIndex() {
        int currentSize = Registries.BLOCK.size();
        if (dynamicIndex != null && lastRegistrySize == currentSize) return;
        lastRegistrySize = currentSize;
        List<BlockEntry> list = new ArrayList<>(currentSize);
        for (Block block : Registries.BLOCK) {
            if (block == Blocks.AIR || block == Blocks.CAVE_AIR || block == Blocks.VOID_AIR) continue;
            Identifier id = Registries.BLOCK.getId(block);
            if (id == null) continue;
            String name = normalize(block.getName().getString());
            if (name.length() >= 3) list.add(new BlockEntry(name, id));
        }
        list.sort(Comparator.comparingInt((BlockEntry e) -> e.normalizedName.length()).reversed());
        dynamicIndex = list;
    }

    public static Identifier findMatch(String spokenText) {
        String lower = normalize(spokenText);
        if (lower.length() < 2) return null;

        for (String key : SORTED_KEYS) {
            if (lower.contains(key)) {
                return Identifier.tryParse(MAP.get(key));
            }
        }

        ensureDynamicIndex();
        for (BlockEntry entry : dynamicIndex) {
            if (lower.contains(entry.normalizedName)) {
                return entry.id;
            }
        }
        return null;
    }
}
