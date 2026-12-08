package com.openblocks.datagen;

import com.openblocks.core.registry.ModBlocks;
import com.openblocks.core.registry.ModEntities;
import com.openblocks.core.registry.ModItems;
import com.openblocks.core.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;

/**
 * Generates Russian ({@code ru_ru}) localization strings.
 */
public class ModRuLangProvider extends FabricLanguageProvider {
    public ModRuLangProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "ru_ru", registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
        builder.add("itemGroup.openblocks.main", "OpenBlocks Modern");

        // Stage 1
        for (DyeColor color : DyeColor.values()) {
            builder.add(ModBlocks.ELEVATORS.get(color), "Лифт (" + formatColorRu(color) + ")");
        }
        builder.add(ModTags.Items.ELEVATORS, "Лифты");
        builder.add(ModBlocks.SPONGE, "Губка");
        builder.add(ModItems.SPONGE_ON_A_STICK, "Губка на палке");
        builder.add(ModBlocks.FAN, "Вентилятор");
        builder.add(ModBlocks.BEAR_TRAP, "Медвежий капкан");

        // Stage 2
        builder.add(ModBlocks.LIQUID_XP, "Жидкий опыт");
        builder.add(ModItems.LIQUID_XP_BUCKET, "Ведро жидкого опыта");
        builder.add(ModBlocks.TANK, "Резервуар");
        builder.add(ModBlocks.VACUUM_HOPPER, "Вакуумная воронка");
        builder.add(ModBlocks.XP_DRAIN, "Слив опыта");
        builder.add(ModBlocks.XP_SHOWER, "Душ опыта");
        builder.add("container.openblocks.vacuum_hopper", "Вакуумная воронка");
        builder.add("tooltip.openblocks.tank.fluid", "%s: %s / %s мБ");
        builder.add("tooltip.openblocks.vacuum_hopper.xp", "Жидкий опыт: %s / %s мБ");

        // Stage 3
        builder.add(ModBlocks.GRAVE, "Надгробие");
        builder.add(ModItems.GLIDER_WING, "Крыло дельтаплана");
        builder.add(ModItems.HANG_GLIDER, "Дельтаплан");
        builder.add(ModItems.LUGGAGE, "Чемодан");
        builder.add(ModEntities.LUGGAGE, "Чемодан");
        builder.add("entity.openblocks.luggage.special", "Заряженный чемодан");
        builder.add("tooltip.openblocks.luggage.special", "Заряженный (54 слота)");
        builder.add(ModItems.SLEEPING_BAG, "Спальник");
        builder.add(ModItems.DEV_NULL, "/dev/null");
        builder.add("tooltip.openblocks.dev_null.stored", "Фильтр: %s (%s)");
        builder.add("tooltip.openblocks.dev_null.empty", "Пусто (Shift+ПКМ для настройки)");
        builder.add("command.openblocks.inventory.list.empty", "Бэкапы инвентаря для %s не найдены.");
        builder.add("command.openblocks.inventory.list.header", "Бэкапы для %s (%s):");
        builder.add("command.openblocks.inventory.restore.failed", "Не удалось восстановить бэкап для %s.");
        builder.add("command.openblocks.inventory.restore.success", "Восстановлено %s стаков предметов для %s.");
    }

    private static String formatColorRu(DyeColor color) {
        return switch (color) {
            case WHITE -> "белый";
            case ORANGE -> "оранжевый";
            case MAGENTA -> "пурпурный";
            case LIGHT_BLUE -> "голубой";
            case YELLOW -> "жёлтый";
            case LIME -> "лаймовый";
            case PINK -> "розовый";
            case GRAY -> "серый";
            case LIGHT_GRAY -> "светло-серый";
            case CYAN -> "бирюзовый";
            case PURPLE -> "фиолетовый";
            case BLUE -> "синий";
            case BROWN -> "коричневый";
            case GREEN -> "зелёный";
            case RED -> "красный";
            case BLACK -> "чёрный";
        };
    }
}
