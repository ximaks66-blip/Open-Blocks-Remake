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
