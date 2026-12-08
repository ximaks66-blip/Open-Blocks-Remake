package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLangProvider extends LanguageProvider {
    private final String locale;

    public ModLangProvider(PackOutput output, String locale) {
        super(output, OpenBlocks.MOD_ID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        switch (this.locale) {
            case "en_us" -> addEnglish();
            case "ru_ru" -> addRussian();
            default -> throw new IllegalArgumentException("Unsupported locale: " + this.locale);
        }
    }

    private void addEnglish() {
        add("itemGroup.openblocks.main", "Open Blocks Remake");
        for (DyeColor color : DyeColor.values()) {
            add(ModBlocks.ELEVATORS.get(color).get(), englishColorName(color) + " Elevator");
        }
        add(ModBlocks.SPONGE.get(), "Sponge");
        add(ModItems.SPONGE_ON_A_STICK.get(), "Sponge on a Stick");
        add(ModBlocks.FAN.get(), "Fan");
        add(ModBlocks.BEAR_TRAP.get(), "Bear Trap");
        add("fluid.openblocks.liquid_xp", "Liquid XP");
        add("fluid_type.openblocks.liquid_xp", "Liquid XP");
        add(ModItems.XP_BUCKET.get(), "XP Bucket");
        add(ModBlocks.TANK.get(), "Tank");
        add("tooltip.openblocks.tank.fluid", "%s: %s / %s mB");
        add(ModBlocks.VACUUM_HOPPER.get(), "Vacuum Hopper");
        add("container.openblocks.vacuum_hopper", "Vacuum Hopper");
        add("tooltip.openblocks.vacuum_hopper.xp", "Liquid XP: %s / %s mB");
        add(ModBlocks.XP_DRAIN.get(), "XP Drain");
        add(ModBlocks.XP_SHOWER.get(), "XP Shower");
        add(ModBlocks.GRAVE.get(), "Grave");
        add(ModItems.GLIDER_WING.get(), "Glider Wing");
        add(ModItems.HANG_GLIDER.get(), "Hang Glider");
        add(ModItems.LUGGAGE.get(), "Luggage");
        add("entity.openblocks.luggage", "Luggage");
        add("entity.openblocks.luggage.special", "Special Luggage");
        add("tooltip.openblocks.luggage.special", "Struck by lightning (54 slots)");
        add(ModItems.SLEEPING_BAG.get(), "Sleeping Bag");
        add(ModItems.DEV_NULL.get(), "/dev/null");
        add(ModBlocks.GUIDE.get(), "Building Guide");
        add(ModBlocks.ENHANCED_GUIDE.get(), "Enhanced Building Guide");
        add(ModBlocks.CANVAS.get(), "Canvas");
        add(ModBlocks.PAINT_MIXER.get(), "Paint Mixer");
        add(ModBlocks.SKY_BLOCK.get(), "Sky Block");
        add(ModBlocks.INVERTED_SKY_BLOCK.get(), "Inverted Sky Block");
        add(ModBlocks.TROPHY.get(), "Trophy");
        add("block.openblocks.trophy.named", "%s Trophy");
        add(ModItems.PAINT_CAN.get(), "Paint Can");
        add(ModItems.PAINT_BRUSH.get(), "Paint Brush");
        add(ModItems.SQUEEGEE.get(), "Squeegee");
        add("container.openblocks.paint_mixer", "Paint Mixer");
        add("button.openblocks.paint_mixer.mix", "Mix Paint");
        add("tooltip.openblocks.paint_can", "Color %s · Paint %s");
        add("tooltip.openblocks.paint_brush", "Color %s · Charges %s");
        add("message.openblocks.guide.status", "%s · X %s Y %s Z %s");
        add("command.openblocks.inventory.list.empty", "No inventory backups found for %s.");
        add("command.openblocks.inventory.list.header", "Backups for %s (%s):");
        add("command.openblocks.inventory.restore.failed", "Could not restore inventory backup for %s.");
        add("command.openblocks.inventory.restore.success", "Restored %s item stacks to %s.");
        add(ModBlocks.XP_BOTTLER.get(), "XP Bottler");
        add(ModBlocks.AUTO_ANVIL.get(), "Auto Anvil");
        add(ModBlocks.AUTO_ENCHANTMENT_TABLE.get(), "Auto Enchantment Table");
        add(ModBlocks.SPRINKLER.get(), "Sprinkler");
        add(ModBlocks.BLOCK_BREAKER.get(), "Block Breaker");
        add(ModBlocks.BLOCK_PLACER.get(), "Block Placer");
        add(ModBlocks.ITEM_CANNON.get(), "Item Cannon");
        add(ModItems.POINTER.get(), "Pointer");
        add(ModBlocks.BIG_BUTTON.get(), "Big Button");
        add(ModBlocks.TARGET.get(), "Target");
        add(ModBlocks.PATH.get(), "Path");
        add(ModBlocks.ROPE_LADDER.get(), "Rope Ladder");
        add(ModBlocks.SLIMALIZER.get(), "Slimalizer");
        add(ModBlocks.HEAL_BLOCK.get(), "Heal Block");
        add(ModItems.GOLDEN_EGG.get(), "Golden Egg");
        add("entity.openblocks.mini_me", "Mini-Me");
        add(ModItems.CURSOR.get(), "Cursor");
        add(ModItems.SONIC_GLASSES.get(), "Sonic Glasses");
        add(ModItems.CARTOGRAPHER.get(), "Cartographer");
        add(ModBlocks.PROJECTOR.get(), "Map Projector");
        add("container.openblocks.xp_bottler", "XP Bottler");
        add("container.openblocks.auto_anvil", "Auto Anvil");
        add("container.openblocks.auto_enchantment_table", "Auto Enchantment Table");
        add("message.openblocks.pointer.saved", "Saved target (%s, %s, %s)");
        add("message.openblocks.pointer.linked", "Linked Item Cannon to (%s, %s, %s)");
        add("tooltip.openblocks.pointer.target", "Target: %s, %s, %s");
        add("message.openblocks.big_button.duration", "Pulse duration: %s ticks");
        add("message.openblocks.cursor.bound", "Cursor bound to (%s, %s, %s)");
        add("message.openblocks.cursor.too_far", "Target block is too far away");
        add("message.openblocks.cursor.unloaded", "Target chunk is not loaded");
        add("tooltip.openblocks.cursor.target", "Bound: %s, %s, %s");
        add("message.openblocks.cartographer.recorded", "Height map recorded");
        add("tooltip.openblocks.cartographer.recorded", "Recorded around (%s, %s)");
        add("tooltip.openblocks.jade.grave_owner", "Owner: %s");
        add("jei.openblocks.info.paint_mixer", "Mixes Milk and CMYK dyes into colored Paint Cans.");
        add("jei.openblocks.info.xp_bottler", "Fills Glass Bottles using Liquid XP (c:experience).");
        add("jei.openblocks.info.auto_anvil", "Repairs and combines items using Liquid XP.");
        add("jei.openblocks.info.auto_enchantment_table", "Enchants items using Liquid XP and nearby bookshelves.");
        add("jei.openblocks.info.cursor", "Shift+Right-Click to bind a block, Right-Click to interact remotely.");
        add("jei.openblocks.info.item_cannon", "Launches items toward a target coordinates set by a Pointer.");
    }

    private void addRussian() {
        add("itemGroup.openblocks.main", "Open Blocks Remake");
        for (DyeColor color : DyeColor.values()) {
            add(ModBlocks.ELEVATORS.get(color).get(), russianColorName(color) + " лифт");
        }
        add(ModBlocks.SPONGE.get(), "Губка");
        add(ModItems.SPONGE_ON_A_STICK.get(), "Губка на палке");
        add(ModBlocks.FAN.get(), "Вентилятор");
        add(ModBlocks.BEAR_TRAP.get(), "Капкан");
        add("fluid.openblocks.liquid_xp", "Жидкий опыт");
        add("fluid_type.openblocks.liquid_xp", "Жидкий опыт");
        add(ModItems.XP_BUCKET.get(), "Ведро жидкого опыта");
        add(ModBlocks.TANK.get(), "Резервуар");
        add("tooltip.openblocks.tank.fluid", "%s: %s / %s мВ");
        add(ModBlocks.VACUUM_HOPPER.get(), "Вакуумная воронка");
        add("container.openblocks.vacuum_hopper", "Вакуумная воронка");
        add("tooltip.openblocks.vacuum_hopper.xp", "Жидкий опыт: %s / %s мВ");
        add(ModBlocks.XP_DRAIN.get(), "Слив опыта");
        add(ModBlocks.XP_SHOWER.get(), "Душ опыта");
        add(ModBlocks.GRAVE.get(), "Надгробие");
        add(ModItems.GLIDER_WING.get(), "Крыло дельтаплана");
        add(ModItems.HANG_GLIDER.get(), "Дельтаплан");
        add(ModItems.LUGGAGE.get(), "Багаж");
        add("entity.openblocks.luggage", "Багаж");
        add("entity.openblocks.luggage.special", "Заряженный багаж");
        add("tooltip.openblocks.luggage.special", "Удар молнии (54 слота)");
        add(ModItems.SLEEPING_BAG.get(), "Спальный мешок");
        add(ModItems.DEV_NULL.get(), "/dev/null");
        add(ModBlocks.GUIDE.get(), "Строительный гид");
        add(ModBlocks.ENHANCED_GUIDE.get(), "Улучшенный строительный гид");
        add(ModBlocks.CANVAS.get(), "Холст");
        add(ModBlocks.PAINT_MIXER.get(), "Смеситель краски");
        add(ModBlocks.SKY_BLOCK.get(), "Небесный блок");
        add(ModBlocks.INVERTED_SKY_BLOCK.get(), "Инвертированный небесный блок");
        add(ModBlocks.TROPHY.get(), "Трофей");
        add("block.openblocks.trophy.named", "Трофей: %s");
        add(ModItems.PAINT_CAN.get(), "Банка краски");
        add(ModItems.PAINT_BRUSH.get(), "Кисть");
        add(ModItems.SQUEEGEE.get(), "Скребок");
        add("container.openblocks.paint_mixer", "Смеситель краски");
        add("button.openblocks.paint_mixer.mix", "Смешать краску");
        add("tooltip.openblocks.paint_can", "Цвет %s · Краска %s");
        add("tooltip.openblocks.paint_brush", "Цвет %s · Заряды %s");
        add("message.openblocks.guide.status", "%s · X %s Y %s Z %s");
        add("command.openblocks.inventory.list.empty", "Резервные копии инвентаря для %s не найдены.");
        add("command.openblocks.inventory.list.header", "Резервные копии для %s (%s):");
        add("command.openblocks.inventory.restore.failed", "Не удалось восстановить инвентарь для %s.");
        add("command.openblocks.inventory.restore.success", "Восстановлено %s стаков предметов для %s.");
        add(ModBlocks.XP_BOTTLER.get(), "Бутылировщик опыта");
        add(ModBlocks.AUTO_ANVIL.get(), "Авто-наковальня");
        add(ModBlocks.AUTO_ENCHANTMENT_TABLE.get(), "Авто-стол зачарований");
        add(ModBlocks.SPRINKLER.get(), "Ороситель");
        add(ModBlocks.BLOCK_BREAKER.get(), "Разрушитель блоков");
        add(ModBlocks.BLOCK_PLACER.get(), "Установщик блоков");
        add(ModBlocks.ITEM_CANNON.get(), "Предметная пушка");
        add(ModItems.POINTER.get(), "Указатель");
        add(ModBlocks.BIG_BUTTON.get(), "Большая кнопка");
        add(ModBlocks.TARGET.get(), "Мишень");
        add(ModBlocks.PATH.get(), "Дорожка");
        add(ModBlocks.ROPE_LADDER.get(), "Верёвочная лестница");
        add(ModBlocks.SLIMALIZER.get(), "Слизнеанализатор");
        add(ModBlocks.HEAL_BLOCK.get(), "Блок исцеления");
        add(ModItems.GOLDEN_EGG.get(), "Золотое яйцо");
        add("entity.openblocks.mini_me", "Мини-я");
        add(ModItems.CURSOR.get(), "Курсор");
        add(ModItems.SONIC_GLASSES.get(), "Звуковые очки");
        add(ModItems.CARTOGRAPHER.get(), "Картограф");
        add(ModBlocks.PROJECTOR.get(), "Проектор карты");
        add("container.openblocks.xp_bottler", "Бутылировщик опыта");
        add("container.openblocks.auto_anvil", "Авто-наковальня");
        add("container.openblocks.auto_enchantment_table", "Авто-стол зачарований");
        add("message.openblocks.pointer.saved", "Цель сохранена (%s, %s, %s)");
        add("message.openblocks.pointer.linked", "Пушка привязана к (%s, %s, %s)");
        add("tooltip.openblocks.pointer.target", "Цель: %s, %s, %s");
        add("message.openblocks.big_button.duration", "Длительность импульса: %s тиков");
        add("message.openblocks.cursor.bound", "Курсор привязан к (%s, %s, %s)");
        add("message.openblocks.cursor.too_far", "Целевой блок слишком далеко");
        add("message.openblocks.cursor.unloaded", "Целевой чанк не загружен");
        add("tooltip.openblocks.cursor.target", "Привязка: %s, %s, %s");
        add("message.openblocks.cartographer.recorded", "Карта высот записана");
        add("tooltip.openblocks.cartographer.recorded", "Записано вокруг (%s, %s)");
        add("tooltip.openblocks.jade.grave_owner", "Владелец: %s");
        add("jei.openblocks.info.paint_mixer", "Смешивает молоко и CMYK-красители в банки краски.");
        add("jei.openblocks.info.xp_bottler", "Наполняет стеклянные пузырьки жидким опытом (c:experience).");
        add("jei.openblocks.info.auto_anvil", "Чинит и объединяет предметы с помощью жидкого опыта.");
        add("jei.openblocks.info.auto_enchantment_table", "Зачаровывает предметы за счёт жидкого опыта и книжных полок.");
        add("jei.openblocks.info.cursor", "Shift+ПКМ привязывает блок, ПКМ активирует его на расстоянии.");
        add("jei.openblocks.info.item_cannon", "Выстреливает предметы в точку, заданную Указателем.");
    }

    private static String englishColorName(DyeColor color) {
        return switch (color) {
            case WHITE -> "White";
            case ORANGE -> "Orange";
            case MAGENTA -> "Magenta";
            case LIGHT_BLUE -> "Light Blue";
            case YELLOW -> "Yellow";
            case LIME -> "Lime";
            case PINK -> "Pink";
            case GRAY -> "Gray";
            case LIGHT_GRAY -> "Light Gray";
            case CYAN -> "Cyan";
            case PURPLE -> "Purple";
            case BLUE -> "Blue";
            case BROWN -> "Brown";
            case GREEN -> "Green";
            case RED -> "Red";
            case BLACK -> "Black";
        };
    }

    private static String russianColorName(DyeColor color) {
        return switch (color) {
            case WHITE -> "Белый";
            case ORANGE -> "Оранжевый";
            case MAGENTA -> "Пурпурный";
            case LIGHT_BLUE -> "Голубой";
            case YELLOW -> "Жёлтый";
            case LIME -> "Лаймовый";
            case PINK -> "Розовый";
            case GRAY -> "Серый";
            case LIGHT_GRAY -> "Светло-серый";
            case CYAN -> "Бирюзовый";
            case PURPLE -> "Фиолетовый";
            case BLUE -> "Синий";
            case BROWN -> "Коричневый";
            case GREEN -> "Зелёный";
            case RED -> "Красный";
            case BLACK -> "Чёрный";
        };
    }
}
