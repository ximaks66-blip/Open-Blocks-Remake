package com.openblocks.datagen;

import com.openblocks.OpenBlocks;
import net.minecraft.data.PackOutput;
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
            case "en_us" -> add("itemGroup.openblocks.main", "OpenBlocks Modern");
            case "ru_ru" -> add("itemGroup.openblocks.main", "OpenBlocks Modern");
            default -> throw new IllegalArgumentException("Unsupported locale: " + this.locale);
        }
    }
}
