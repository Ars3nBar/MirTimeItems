package ru.mirtime.items;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class ItemRegistry {

    public static final List<String> ALL_IDS = new ArrayList<>();

    static {
        // 1. Базовые и Мега-артефакты (45)
        ALL_IDS.addAll(List.of(
                "cataclysm", "vampire_blade", "thor_axe", "midas_sword", "frost_staff", "gravity_mace", "soul_reaper", "snipe_bow",
                "trapka", "mega_trap", "flash_pearl", "disorient", "divine_aura", "web_bomb", "escape_feather", "cleanse_totem",
                "totem", "warden_horn", "loot_flare", "drill_pickaxe", "magnet_pickaxe", "obsidian_breaker", "spawner_silk", "farmer_hoe",
                "hermes_boots", "titan_chest", "dragon_elytra", "talisman_rage", "talisman_speed", "talisman_wealth",
                "meteor_staff", "black_hole", "bedrock_shield", "lightning_trident", "shadow_cloak",
                "vortex_hook", "nuke_tnt", "lava_prison", "midas_touch", "dragon_breath_bomb",
                "chrono_watch", "berserk_axe", "xray_compass", "auto_bridge", "phoenix_totem"
        ));

        // 2. 20 полных китов по 5 предметов (100)
        for (String kit : List.of(
                "god", "jack", "titan_set", "demon", "dragon_set", "shadow_set", "poseidon", "phoenix_set",
                "anarchist", "vampire_set", "king", "christian", "thunder_set", "guardian", "frost_set",
                "hunter", "desert_set", "wanderer", "berserk_set", "novice"
        )) {
            ALL_IDS.addAll(List.of(kit + "_helmet", kit + "_chestplate", kit + "_leggings", kit + "_boots", kit + "_weapon"));
        }

        // 3. 26 новых Сфер и Талисманов в левую руку (26)
        ALL_IDS.addAll(List.of(
                "orb_regen_1", "orb_regen_2", "orb_fire", "orb_jump", "orb_night", "orb_water", "orb_tank", "orb_assassin",
                "orb_miner", "orb_berserk", "orb_vampire", "orb_scout", "orb_paladin", "orb_feather", "orb_luck", "orb_saturation",
                "orb_gladiator", "orb_phantom", "orb_frost", "orb_storm", "orb_hero", "orb_titan", "orb_overlord", "orb_phoenix",
                "orb_abyss", "orb_mirtime"
        ));

        // 4. 30 активных Тактических Рун (30) -> Всего 201 предмет!
        ALL_IDS.addAll(List.of(
                "rune_heal_1", "rune_heal_2", "rune_strength_1", "rune_strength_2", "rune_speed_1", "rune_speed_2",
                "rune_shield_1", "rune_shield_2", "rune_dash", "rune_leap", "rune_thunder", "rune_frost",
                "rune_poison", "rune_wither", "rune_blind", "rune_levitate", "rune_invis", "rune_miner",
                "rune_diver", "rune_feed", "rune_cleanse", "rune_push", "rune_pull", "rune_berserk",
                "rune_phoenix", "rune_vampire", "rune_radar", "rune_wall", "rune_exp", "rune_mirtime"
        ));
    }

    public static boolean isKitItem(String type) {
        return type.endsWith("_helmet") || type.endsWith("_chestplate") || type.endsWith("_leggings") || type.endsWith("_boots") || type.endsWith("_weapon");
    }
    public static ItemStack create(NamespacedKey key, String id, int amount) {
        String type = id.toLowerCase();
        if (isKitItem(type)) return buildKitItem(key, type, amount);
        if (type.startsWith("orb_")) return buildOrbItem(key, type, amount);
        if (type.startsWith("rune_")) return buildRuneItem(key, type, amount);

        Material mat;
        String name;
        List<String> lore;

        switch (type) {
            case "cataclysm" -> { mat = Material.NETHER_STAR; name = "&#FF2A55&l💥 Ядерный Схлоп"; lore = List.of("&7Притягивает врагов в радиусе 10 блоков", "&7и устраивает мощный взрыв.", "", "&#00FF66▶ ПКМ для активации"); }
            case "vampire_blade" -> { mat = Material.NETHERITE_SWORD; name = "&c&l🩸 Клинок Вампира"; lore = List.of("&7Восстанавливает 30% от нанесённого", "&7урона в виде здоровья."); }
            case "thor_axe" -> { mat = Material.NETHERITE_AXE; name = "&#00E5FF&l⚡ Молот Тора"; lore = List.of("&7При ударе бьёт врага молнией", "&7и наносит дополнительный урон."); }
            case "midas_sword" -> { mat = Material.GOLDEN_SWORD; name = "&#FFD700&l🪙 Меч Мидаса"; lore = List.of("&7Даёт +1.000 Монет за каждое убийство."); }
            case "frost_staff" -> { mat = Material.BLAZE_ROD; name = "&#00E5FF&l❄ Ледяной Посох"; lore = List.of("&7Вмораживает всех врагов вокруг в лёд.", "", "&#00FF66▶ ПКМ для активации"); }
            case "gravity_mace" -> { mat = Material.MACE; name = "&d&l🌀 Грави-Булава"; lore = List.of("&7Подбрасывает всех врагов вокруг в воздух.", "", "&#00FF66▶ ПКМ для активации"); }
            case "soul_reaper" -> { mat = Material.NETHERITE_HOE; name = "&5&l☠ Коса Душ"; lore = List.of("&7Накладывает Иссушение и Слепоту."); }
            case "snipe_bow" -> { mat = Material.BOW; name = "&#00FF66&l🎯 Снайперский Лук"; lore = List.of("&7Стрелы летят по прямой без гравитации."); }
            case "trapka" -> { mat = Material.OBSIDIAN; name = "&#0055ff&l⬛ Обсидиановая Трапка"; lore = List.of("&7Клетка 5x5 с подсветкой на 18 сек.", "", "&#00FF66▶ ПКМ для активации"); }
            case "mega_trap" -> { mat = Material.CRYING_OBSIDIAN; name = "&5&l🟪 Мега-Трапка Бездны"; lore = List.of("&7Неоновый куб 7x7 на 25 сек.", "", "&#00FF66▶ ПКМ для активации"); }
            case "flash_pearl" -> { mat = Material.ENDER_PEARL; name = "&#00E5FF&l⚡ Мгновенный Пёрл"; lore = List.of("&7Телепорт в точку взгляда (до 35 бл).", "", "&#00FF66▶ ПКМ для телепорта"); }
            case "disorient" -> { mat = Material.ENDER_EYE; name = "&e&l👁 Дезориентация"; lore = List.of("&7Ослепляет и ослабляет всех вокруг на 6 сек.", "", "&#00FF66▶ ПКМ для активации"); }
            case "divine_aura" -> { mat = Material.GOLDEN_APPLE; name = "&#FFD700&l✨ Божественная Аура"; lore = List.of("&7Даёт Сопротивление IV и Регенерацию III.", "", "&#00FF66▶ ПКМ для активации"); }
            case "web_bomb" -> { mat = Material.HEART_OF_THE_SEA; name = "&#00E5FF&l🌊 Шок-Волна Импульса"; lore = List.of("&7Отбрасывает врагов в радиусе 9 блоков.", "", "&#00FF66▶ ПКМ для импульса"); }
            case "escape_feather" -> { mat = Material.FEATHER; name = "&#00FF66&l🕊 Перо Побега"; lore = List.of("&7Мощный рывок вперёд и вверх.", "", "&#00FF66▶ ПКМ для рывка"); }
            case "cleanse_totem" -> { mat = Material.TOTEM_OF_UNDYING; name = "&#00E5FF&l💧 Тотем Очищения"; lore = List.of("&7Снимает негативные эффекты и лечит 5 сердец.", "", "&#00FF66▶ ПКМ для активации"); }
            case "totem" -> { mat = Material.RESPAWN_ANCHOR; name = "&#0055ff&l☠ Тотем Призыва Босса"; lore = List.of("&7Призывает Порождение Бездны на 1 минуту.", "", "&#00FF66▶ ПКМ для призыва"); }
            case "warden_horn" -> { mat = Material.GOAT_HORN; name = "&3&l📯 Рог Бездны"; lore = List.of("&7Призывает Разорителя на 30 секунд.", "", "&#00FF66▶ ПКМ для призыва"); }
            case "loot_flare" -> { mat = Material.FIREWORK_ROCKET; name = "&#FFD700&l🎆 Сигнальная Шашка Аирдропа"; lore = List.of("&7Вызывает аирдроп с таймером 10 секунд!", "", "&#00FF66▶ ПКМ для вызова"); }
            case "drill_pickaxe" -> { mat = Material.NETHERITE_PICKAXE; name = "&#FF2A55&l⛏ Бур 3x3"; lore = List.of("&7Копает туннель 3x3x3 одним ударом."); }
            case "magnet_pickaxe" -> { mat = Material.DIAMOND_PICKAXE; name = "&#00E5FF&l🧲 Магнитная Кирка"; lore = List.of("&7Авто-переплавка руды сразу в инвентарь."); }
            case "obsidian_breaker" -> { mat = Material.GOLDEN_PICKAXE; name = "&5&l🔨 Крушитель Обсидиана"; lore = List.of("&7Ломает обсидиан с 1 удара ЛКМ (32 заряда)."); }
            case "spawner_silk" -> { mat = Material.IRON_PICKAXE; name = "&#00FF66&l🕸 Кирка Спавнеров"; lore = List.of("&7Добывает спавнер с мобом (одноразовая)."); }
            case "farmer_hoe" -> { mat = Material.DIAMOND_HOE; name = "&#00FF66&l🌾 Мотыга Фермера 5x5"; lore = List.of("&7Собирает урожай в радиусе 5x5."); }
            case "hermes_boots" -> { mat = Material.NETHERITE_BOOTS; name = "&#00E5FF&l👟 Ботинки Гермеса"; lore = List.of("&7Скорость II и иммунитет к падению."); }
            case "titan_chest" -> { mat = Material.NETHERITE_CHESTPLATE; name = "&#0055ff&l🛡 Нагрудник Титана"; lore = List.of("&7Даёт +4 сердца (28 HP) и Сопротивление."); }
            case "dragon_elytra" -> { mat = Material.ELYTRA; name = "&d&l🐉 Элитры Дракона"; lore = List.of("&7Нажмите Shift в полёте для ускорения."); }
            case "talisman_rage" -> { mat = Material.RED_DYE; name = "&c&l🔥 Талисман Ярости"; lore = List.of("&7В левой руке: Сила II."); }
            case "talisman_speed" -> { mat = Material.LIGHT_BLUE_DYE; name = "&#00E5FF&l⚡ Талисман Скорости"; lore = List.of("&7В левой руке: Скорость II и Спешка II."); }
            case "talisman_wealth" -> { mat = Material.GOLD_NUGGET; name = "&#FFD700&l💰 Талисман Богатства"; lore = List.of("&7В левой руке: x2 опыт и +250 Монет за мобов."); }
            case "meteor_staff" -> { mat = Material.FIRE_CHARGE; name = "&#FF5500&l☄ Посох Метеорита"; lore = List.of("&7Обрушивает с неба пылающий метеорит!", "", "&#00FF66▶ ПКМ для вызова метеорита"); }
            case "black_hole" -> { mat = Material.ENDER_CHEST; name = "&5&l🌌 Сингулярность"; lore = List.of("&7Затягивает врагов в центр на 5 сек.", "", "&#00FF66▶ ПКМ для запуска"); }
            case "bedrock_shield" -> { mat = Material.BEACON; name = "&#00E5FF&l🛡 Эгида Титана"; lore = List.of("&7Укреплённый купол с регенерацией на 12 сек.", "", "&#00FF66▶ ПКМ для защиты"); }
            case "lightning_trident" -> { mat = Material.TRIDENT; name = "&#00E5FF&l🔱 Трезубец Посейдона"; lore = List.of("&7Бьёт серией молний по врагам в радиусе 8 бл."); }
            case "shadow_cloak" -> { mat = Material.PHANTOM_MEMBRANE; name = "&8&l👤 Плащ Тени"; lore = List.of("&7Полная невидимость на 8 секунд.", "", "&#00FF66▶ ПКМ для ухода в тень"); }
            case "vortex_hook" -> { mat = Material.FISHING_ROD; name = "&d&l🪝 Гарпун Бездны"; lore = List.of("&7Притягивает врага из прицела (до 25 бл).", "", "&#00FF66▶ ПКМ по врагу"); }
            case "nuke_tnt" -> { mat = Material.TNT; name = "&#FF2A55&l☢ Термоядерный Заряд"; lore = List.of("&7Взрыв через 3 сек, пробивает обсидиан.", "", "&#00FF66▶ ПКМ для установки"); }
            case "lava_prison" -> { mat = Material.MAGMA_BLOCK; name = "&#FF5500&l🔥 Огненная Клетка"; lore = List.of("&7Запирает врага в клетку на 10 секунд.", "", "&#00FF66▶ ПКМ по врагу"); }
            case "midas_touch" -> { mat = Material.GOLD_INGOT; name = "&#FFD700&l✋ Рука Мидаса"; lore = List.of("&7Обращает пол в золото и забирает 5.000 Монет.", "", "&#00FF66▶ ПКМ для активации"); }
            case "dragon_breath_bomb" -> { mat = Material.DRAGON_BREATH; name = "&d&l🐉 Сфера Дыхания Дракона"; lore = List.of("&7Ядовитое облако на 8 секунд.", "", "&#00FF66▶ ПКМ для активации"); }
            case "chrono_watch" -> { mat = Material.CLOCK; name = "&#00E5FF&l⏳ Часы Хроноса"; lore = List.of("&7Возвращает на точку и восстанавливает HP через 5 сек.", "", "&#00FF66▶ ПКМ для перемотки"); }
            case "berserk_axe" -> { mat = Material.DIAMOND_AXE; name = "&c&l🪓 Секира Берсерка"; lore = List.of("&7+120% урона при здоровье ниже 4 сердец."); }
            case "xray_compass" -> { mat = Material.RECOVERY_COMPASS; name = "&#00FF66&l👁 Око Охотника"; lore = List.of("&7Подсвечивает игроков в радиусе 80 бл на 15 сек.", "", "&#00FF66▶ ПКМ для сканирования"); }
            case "auto_bridge" -> { mat = Material.CRYING_OBSIDIAN; name = "&#0055ff&l🌉 Мост Строителя"; lore = List.of("&7Строит мост из обсидиана на 20 блоков.", "", "&#00FF66▶ ПКМ для постройки"); }
            case "phoenix_totem" -> { mat = Material.BLAZE_POWDER; name = "&#FF8800&l🔥 Перо Феникса (Пассив)"; lore = List.of("&7Спасает от смерти, если лежит в инвентаре!"); }
            default -> { return null; }
        }
        return finishItem(key, type, mat, amount, name, lore, true);
    }
    private static ItemStack buildKitItem(NamespacedKey key, String type, int amount) {
        String[] parts = type.split("_");
        String slot = parts[parts.length - 1];
        String kit = type.substring(0, type.length() - slot.length() - 1);

        String title;
        String col;
        int lvl;
        boolean netherite = true;
        boolean binding = false;
        boolean vanishing = true;
        Material weaponMat = Material.NETHERITE_SWORD;

        switch (kit) {
            case "god" -> { title = "БОГА"; col = "&#e6c300"; lvl = 15; vanishing = false; }
            case "jack" -> { title = "ДЖЕКА"; col = "&#ff0000"; lvl = 15; binding = true; weaponMat = Material.MACE; }
            case "titan_set" -> { title = "ТИТАНА"; col = "&#0055ff"; lvl = 14; weaponMat = Material.NETHERITE_AXE; }
            case "dragon_set" -> { title = "ДРАКОНА"; col = "&d"; lvl = 14; }
            case "demon" -> { title = "ДЕМОНА"; col = "&#FF2A55"; lvl = 13; }
            case "berserk_set" -> { title = "БЕРСЕРКА"; col = "&c"; lvl = 13; weaponMat = Material.NETHERITE_AXE; }
            case "shadow_set" -> { title = "ТЕНИ"; col = "&8"; lvl = 12; }
            case "poseidon" -> { title = "ПОСЕЙДОНА"; col = "&#00E5FF"; lvl = 12; weaponMat = Material.TRIDENT; }
            case "phoenix_set" -> { title = "ФЕНИКСА"; col = "&#FF8800"; lvl = 12; }
            case "anarchist" -> { title = "АНАРХИСТА"; col = "&#00FF66"; lvl = 11; }
            case "vampire_set" -> { title = "ВАМПИРА"; col = "&4"; lvl = 11; }
            case "king" -> { title = "КОРОЛЯ"; col = "&#00bfff"; lvl = 10; }
            case "christian" -> { title = "ХРИСТИАНИНА"; col = "&#9400d3"; lvl = 10; netherite = false; binding = true; }
            case "thunder_set" -> { title = "ГРОМОВЕРЖЦА"; col = "&e"; lvl = 10; weaponMat = Material.NETHERITE_AXE; }
            case "guardian" -> { title = "СТРАЖА"; col = "&b"; lvl = 9; netherite = false; }
            case "frost_set" -> { title = "ЛЕДЯНОГО"; col = "&#00E5FF"; lvl = 9; netherite = false; }
            case "hunter" -> { title = "ОХОТНИКА"; col = "&a"; lvl = 8; netherite = false; weaponMat = Material.BOW; }
            case "desert_set" -> { title = "ПУСТЫННИКА"; col = "&6"; lvl = 8; netherite = false; }
            case "wanderer" -> { title = "СТРАННИКА"; col = "&3"; lvl = 7; netherite = false; vanishing = false; }
            default -> { title = "НОВИЧКА"; col = "&7"; lvl = 6; netherite = false; vanishing = false; }
        }

        if (!netherite && weaponMat == Material.NETHERITE_SWORD) weaponMat = Material.DIAMOND_SWORD;

        Material mat;
        String itemTitle;
        switch (slot) {
            case "helmet" -> { mat = netherite ? Material.NETHERITE_HELMET : Material.DIAMOND_HELMET; itemTitle = "Шлем «" + title + "» &8| " + col + "З" + lvl; }
            case "chestplate" -> { mat = netherite ? Material.NETHERITE_CHESTPLATE : Material.DIAMOND_CHESTPLATE; itemTitle = "Нагрудник «" + title + "» &8| " + col + "З" + lvl; }
            case "leggings" -> { mat = netherite ? Material.NETHERITE_LEGGINGS : Material.DIAMOND_LEGGINGS; itemTitle = "Поножи «" + title + "» &8| " + col + "З" + lvl; }
            case "boots" -> { mat = netherite ? Material.NETHERITE_BOOTS : Material.DIAMOND_BOOTS; itemTitle = "Ботинки «" + title + "» &8| " + col + "З" + lvl; }
            default -> { mat = weaponMat; itemTitle = "Оружие «" + title + "» &8| " + col + "Ур." + lvl; }
        }

        List<String> lore = new ArrayList<>();
        lore.add("&7Комплект анархии: " + col + title);
        lore.add(slot.equals("weapon") ? "&7Уровень силы: " + col + lvl : "&7Защита: " + col + lvl);
        if (binding) lore.add("&cПроклятие привязки");
        if (vanishing) lore.add("&eПроклятие утраты");

        ItemStack is = finishItem(key, type, mat, amount, col + "&l⚔ " + itemTitle, lore, false);
        ItemMeta meta = is.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            if (binding) meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
            if (vanishing) meta.addEnchant(Enchantment.VANISHING_CURSE, 1, true);
            if (!slot.equals("weapon")) {
                meta.addEnchant(Enchantment.PROTECTION, lvl, true);
                if (slot.equals("boots") && (kit.equals("god") || kit.equals("wanderer"))) meta.addEnchant(Enchantment.FEATHER_FALLING, 6, true);
                if (slot.equals("boots") && kit.equals("poseidon")) meta.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
            } else if (weaponMat == Material.MACE) {
                meta.addEnchant(Enchantment.DENSITY, lvl, true);
                meta.addEnchant(Enchantment.WIND_BURST, 3, true);
            } else if (weaponMat == Material.BOW) {
                meta.addEnchant(Enchantment.POWER, lvl, true);
                meta.addEnchant(Enchantment.INFINITY, 1, true);
            } else if (weaponMat == Material.TRIDENT) {
                meta.addEnchant(Enchantment.IMPALING, lvl, true);
                meta.addEnchant(Enchantment.LOYALTY, 3, true);
            } else {
                meta.addEnchant(Enchantment.SHARPNESS, lvl, true);
                if (kit.equals("demon") || kit.equals("phoenix_set") || kit.equals("god")) meta.addEnchant(Enchantment.FIRE_ASPECT, 3, true);
            }
            is.setItemMeta(meta);
        }
        return is;
    }
    private static ItemStack buildOrbItem(NamespacedKey key, String type, int amount) {
        Map<String, String[]> orbs = Map.ofEntries(
                Map.entry("orb_regen_1", new String[]{"&d&l🔮 Сфера Жизни I", "Регенерация I"}),
                Map.entry("orb_regen_2", new String[]{"&d&l🔮 Сфера Жизни II", "Регенерация II"}),
                Map.entry("orb_fire", new String[]{"&#FF5500&l🔮 Сфера Огня", "Огнестойкость"}),
                Map.entry("orb_jump", new String[]{"&a&l🔮 Сфера Прыжка", "Прыгучесть II"}),
                Map.entry("orb_night", new String[]{"&9&l🔮 Сфера Совы", "Ночное зрение"}),
                Map.entry("orb_water", new String[]{"&#00E5FF&l🔮 Сфера Океана", "Подводное дыхание и грация"}),
                Map.entry("orb_tank", new String[]{"&7&l🔮 Сфера Брони", "Сопротивление I и Огнестойкость"}),
                Map.entry("orb_assassin", new String[]{"&8&l🔮 Сфера Убийцы", "Скорость II и Сила I"}),
                Map.entry("orb_miner", new String[]{"&e&l🔮 Сфера Шахтёра", "Спешка III и Ночное зрение"}),
                Map.entry("orb_berserk", new String[]{"&c&l🔮 Сфера Берсерка", "Сила III при HP ниже 5 сердец"}),
                Map.entry("orb_vampire", new String[]{"&4&l🔮 Сфера Вампира", "Сила I и Регенерация I"}),
                Map.entry("orb_scout", new String[]{"&b&l🔮 Сфера Разведчика", "Скорость III и Прыгучесть II"}),
                Map.entry("orb_paladin", new String[]{"&#FFD700&l🔮 Сфера Паладина", "Сопротивление II и Регенерация I"}),
                Map.entry("orb_feather", new String[]{"&f&l🔮 Сфера Невесомости", "Плавное падение"}),
                Map.entry("orb_luck", new String[]{"&#00FF66&l🔮 Сфера Удачи", "Везучесть III"}),
                Map.entry("orb_saturation", new String[]{"&6&l🔮 Сфера Насыщения", "Бесконечная сытость"}),
                Map.entry("orb_gladiator", new String[]{"&c&l🔮 Сфера Гладиатора", "Сила II и Сопротивление I"}),
                Map.entry("orb_phantom", new String[]{"&8&l🔮 Сфера Фантома", "Невидимость при приседании (Shift)"}),
                Map.entry("orb_frost", new String[]{"&#00E5FF&l🔮 Сфера Мерзлоты", "Защита от огня и лавы"}),
                Map.entry("orb_storm", new String[]{"&9&l🔮 Сфера Шторма", "Скорость II и Грация дельфина"}),
                Map.entry("orb_hero", new String[]{"&a&l🔮 Сфера Торговца", "Герой деревни II"}),
                Map.entry("orb_titan", new String[]{"&#0055ff&l🔮 Сфера Колосса", "Сопротивление II"}),
                Map.entry("orb_overlord", new String[]{"&#FF2A55&l🔮 Сфера Владыки", "Сила II, Скорость II и Огнестойкость"}),
                Map.entry("orb_phoenix", new String[]{"&#FF8800&l🔮 Сфера Феникса", "Огнестойкость и Регенерация II"}),
                Map.entry("orb_abyss", new String[]{"&5&l🔮 Сфера Бездны", "Сила II и Ночное зрение"}),
                Map.entry("orb_mirtime", new String[]{"&#00E5FF&l⚡ Сфера MIR-TIME", "Скорость II, Регенерация II и Спешка II"})
        );
        String[] data = orbs.getOrDefault(type, new String[]{"&#00E5FF&l🔮 Сфера Анархии", "Пассивный эффект"});
        return finishItem(key, type, Material.HEART_OF_THE_SEA, amount, data[0], List.of("&7Держите в левой руке:", "&#00FF66• " + data[1]), true);
    }

    private static ItemStack buildRuneItem(NamespacedKey key, String type, int amount) {
        Map<String, String[]> runes = Map.ofEntries(
                Map.entry("rune_heal_1", new String[]{"&d&l📜 Руна Исцеления I", "Регенерация II на 10 сек"}),
                Map.entry("rune_heal_2", new String[]{"&d&l📜 Руна Исцеления II", "Регенерация III + Поглощение"}),
                Map.entry("rune_strength_1", new String[]{"&c&l📜 Руна Мощи I", "Сила II на 12 сек"}),
                Map.entry("rune_strength_2", new String[]{"&c&l📜 Руна Мощи II", "Сила III + Скорость II"}),
                Map.entry("rune_speed_1", new String[]{"&b&l📜 Руна Ветра I", "Скорость III на 15 сек"}),
                Map.entry("rune_speed_2", new String[]{"&b&l📜 Руна Ветра II", "Скорость IV + Прыгучесть III"}),
                Map.entry("rune_shield_1", new String[]{"&9&l📜 Руна Защиты I", "Сопротивление II на 12 сек"}),
                Map.entry("rune_shield_2", new String[]{"&9&l📜 Руна Защиты II", "Сопротивление III + Огнестойкость"}),
                Map.entry("rune_dash", new String[]{"&#00E5FF&l📜 Руна Рывка", "Мгновенный рывок вперёд"}),
                Map.entry("rune_leap", new String[]{"&a&l📜 Руна Прыжка", "Высокий прыжок + плавное падение"}),
                Map.entry("rune_thunder", new String[]{"&e&l📜 Руна Грома", "Удар молниями по врагам вокруг"}),
                Map.entry("rune_frost", new String[]{"&#00E5FF&l📜 Руна Стужи", "Заморозка всех врагов вокруг"}),
                Map.entry("rune_poison", new String[]{"&2&l📜 Руна Яда", "Отравление врагов в радиусе 7 бл"}),
                Map.entry("rune_wither", new String[]{"&8&l📜 Руна Иссушения", "Иссушение врагов вокруг"}),
                Map.entry("rune_blind", new String[]{"&7&l📜 Руна Тьмы", "Слепота на врагов в радиусе 8 бл"}),
                Map.entry("rune_levitate", new String[]{"&f&l📜 Руна Левитации", "Поднимает врагов в воздух"}),
                Map.entry("rune_invis", new String[]{"&8&l📜 Руна Невидимости", "Невидимость на 12 сек"}),
                Map.entry("rune_miner", new String[]{"&6&l📜 Руна Копателя", "Спешка III на 30 сек"}),
                Map.entry("rune_diver", new String[]{"&3&l📜 Руна Водолаза", "Подводное дыхание и скорость в воде"}),
                Map.entry("rune_feed", new String[]{"&e&l📜 Руна Пира", "Мгновенно восстанавливает голод"}),
                Map.entry("rune_cleanse", new String[]{"&b&l📜 Руна Очищения", "Снимает все эффекты и тушит огонь"}),
                Map.entry("rune_push", new String[]{"&d&l📜 Руна Отталкивания", "Отбрасывает всех врагов вокруг"}),
                Map.entry("rune_pull", new String[]{"&5&l📜 Руна Притяжения", "Притягивает врагов к вам"}),
                Map.entry("rune_berserk", new String[]{"&4&l📜 Руна Ярости", "Сила III на 10 сек"}),
                Map.entry("rune_phoenix", new String[]{"&#FF8800&l📜 Руна Феникса", "Огнестойкость + Регенерация II"}),
                Map.entry("rune_vampire", new String[]{"&c&l📜 Руна Вампира", "Высасывает HP у врагов вокруг"}),
                Map.entry("rune_radar", new String[]{"&#00FF66&l📜 Руна Радара", "Подсвечивает игроков в радиусе 50 бл"}),
                Map.entry("rune_wall", new String[]{"&#0055ff&l📜 Руна Барьера", "Ставит защитную клетку на 10 сек"}),
                Map.entry("rune_exp", new String[]{"&a&l📜 Руна Мудрости", "Мгновенно даёт +150 опыта"}),
                Map.entry("rune_mirtime", new String[]{"&#00E5FF&l⚡ Руна MIR-TIME", "Сила II, Скорость II, Регенерация II и Защита"})
        );
        String[] data = runes.getOrDefault(type, new String[]{"&#00E5FF&l📜 Тактическая Руна", "Активный эффект"});
        return finishItem(key, type, Material.PAPER, amount, data[0], List.of("&7Эффект: &f" + data[1], "", "&#00FF66▶ ПКМ для активации (КД 25 сек)"), true);
    }

    private static ItemStack finishItem(NamespacedKey key, String type, Material mat, int amount, String name, List<String> lore, boolean hideFlags) {
        ItemStack is = new ItemStack(mat, amount);
        ItemMeta meta = is.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(MirTimeItems.color(name));
            List<String> colored = new ArrayList<>();
            for (String s : lore) colored.add(MirTimeItems.color(s));
            meta.setLore(colored);
            meta.addEnchant(Enchantment.UNBREAKING, 5, true);
            if (hideFlags) meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, type);
            is.setItemMeta(meta);
        }
        return is;
    }
}
