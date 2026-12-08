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
        add("itemGroup.openblocks.main", "OpenBlocks Modern");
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
    }

    private void addRussian() {
        add("itemGroup.openblocks.main", "OpenBlocks Modern");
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
