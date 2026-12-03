package net.kaelos.aedynamics.datagen;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    private final String locale;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, AED.MOD_ID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        switch (locale) {
            case "en_us" -> addEnglish();
            case "ru_ru" -> addRussian();
            default -> throw new IllegalArgumentException("Unsupported locale: " + locale);
        }
    }

    private void addEnglish() {
        add("itemGroup." + AED.MOD_ID + ".main", "AE Dynamics");

        add(ModItems.CELL_COMPONENT_1024K.get(), "1M ME Storage Component");
        add(ModItems.CELL_COMPONENT_4096K.get(), "4M ME Storage Component");
        add(ModItems.CELL_COMPONENT_16384K.get(), "16M ME Storage Component");
        add(ModItems.CELL_COMPONENT_65536K.get(), "64M ME Storage Component");
        add(ModItems.CELL_COMPONENT_262144K.get(), "256M ME Storage Component");

        add(ModItems.ITEM_STORAGE_CELL_1024K.get(), "1M ME Item Storage Cell");
        add(ModItems.ITEM_STORAGE_CELL_4096K.get(), "4M ME Item Storage Cell");
        add(ModItems.ITEM_STORAGE_CELL_16384K.get(), "16M ME Item Storage Cell");
        add(ModItems.ITEM_STORAGE_CELL_65536K.get(), "64M ME Item Storage Cell");
        add(ModItems.ITEM_STORAGE_CELL_262144K.get(), "256M ME Item Storage Cell");
        add(ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), "ME Advanced Item Cell Housing");

        add(ModItems.FLUID_STORAGE_CELL_1024K.get(), "1M ME Fluid Storage Cell");
        add(ModItems.FLUID_STORAGE_CELL_4096K.get(), "4M ME Fluid Storage Cell");
        add(ModItems.FLUID_STORAGE_CELL_16384K.get(), "16M ME Fluid Storage Cell");
        add(ModItems.FLUID_STORAGE_CELL_65536K.get(), "64M ME Fluid Storage Cell");
        add(ModItems.FLUID_STORAGE_CELL_262144K.get(), "256M ME Fluid Storage Cell");
        add(ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), "ME Advanced Fluid Cell Housing");

        add(ModItems.MOLECULAR_STACK_CARD.get(), "Molecular Stack Card");
        add(ModItems.QUANTUM_SPEED_CARD.get(), "Advanced Acceleration Card");
        add(ModItems.EXPANSION_CARD.get(), "Expansion Card");

        add(ModItems.ADVANCED_PATTERN_PROVIDER.get(), "ME Advanced Pattern Provider");
        add(ModItems.EXTREME_PATTERN.get(), "Extreme Encoded Pattern");
        add(ModItems.EXTREME_PATTERN_TERMINAL.get(), "ME Extreme Pattern Encoding Terminal");

        add(ModBlocks.ADVANCED_CRAFTING_UNIT.get(), "Advanced Crafting Unit");
        add(ModBlocks.ADVANCED_CRAFTING_MONITOR.get(), "Advanced Crafting Monitor");
        add(ModBlocks.CRAFTING_ACCELERATOR_9X.get(), "9x Crafting Co-Processing Unit");
        add(ModBlocks.CRAFTING_ACCELERATOR_81X.get(), "81x Crafting Co-Processing Unit");
        add(ModBlocks.CRAFTING_ACCELERATOR_729X.get(), "729x Crafting Co-Processing Unit");
        add(ModBlocks.CRAFTING_STORAGE_1024K.get(), "1M Crafting Storage");
        add(ModBlocks.CRAFTING_STORAGE_4096K.get(), "4M Crafting Storage");
        add(ModBlocks.CRAFTING_STORAGE_16384K.get(), "16M Crafting Storage");
        add(ModBlocks.CRAFTING_STORAGE_65536K.get(), "64M Crafting Storage");
        add(ModBlocks.CRAFTING_STORAGE_262144K.get(), "256M Crafting Storage");

        add(ModBlocks.ADVANCED_PATTERN_PROVIDER.get(), "ME Advanced Pattern Provider");
        add(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), "Extreme Molecular Assembler");

        add("gui." + AED.MOD_ID + ".types_infinity", "Infinity");
        add("gui." + AED.MOD_ID + ".molecular_stack", "Allows machines to process items by the stack");
        add("gui." + AED.MOD_ID + ".crafts", "Crafts: %s");
        add("gui." + AED.MOD_ID + ".invalid_pattern", "Invalid Extreme Pattern");
        add("gui." + AED.MOD_ID + ".encode_pattern", "Encode Pattern");
        add("gui." + AED.MOD_ID + ".clear_grid", "Clear Grid");
    }

    private void addRussian() {
        add("itemGroup." + AED.MOD_ID + ".main", "AE Dynamics");

        add(ModItems.CELL_COMPONENT_1024K.get(), "1М МЭ компонент хранения");
        add(ModItems.CELL_COMPONENT_4096K.get(), "4М МЭ компонент хранения");
        add(ModItems.CELL_COMPONENT_16384K.get(), "16М МЭ компонент хранения");
        add(ModItems.CELL_COMPONENT_65536K.get(), "64М МЭ компонент хранения");
        add(ModItems.CELL_COMPONENT_262144K.get(), "256М МЭ компонент хранения");

        add(ModItems.ITEM_STORAGE_CELL_1024K.get(), "1М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_4096K.get(), "4М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_16384K.get(), "16М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_65536K.get(), "64М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_262144K.get(), "256М МЭ предметная ячейка хранения");
        add(ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), "МЭ продвинутый корпус для предметной ячейки");

        add(ModItems.FLUID_STORAGE_CELL_1024K.get(), "1М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_4096K.get(), "4М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_16384K.get(), "16М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_65536K.get(), "64М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_262144K.get(), "256М МЭ жидкостная ячейка хранения");
        add(ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), "МЭ продвинутый корпус для жидкостной ячейки");

        add(ModItems.MOLECULAR_STACK_CARD.get(), "Карта молекулярный стак");
        add(ModItems.QUANTUM_SPEED_CARD.get(), "Продвинутая карта ускорения");
        add(ModItems.EXPANSION_CARD.get(), "Карта расширения");

        add(ModItems.ADVANCED_PATTERN_PROVIDER.get(), "МЭ продвинутый поставщик шаблонов");
        add(ModItems.EXTREME_PATTERN.get(), "Закодированный экстремальный шаблон");
        add(ModItems.EXTREME_PATTERN_TERMINAL.get(), "МЭ экстремальный терминал кодировки шаблонов");

        add(ModBlocks.ADVANCED_CRAFTING_UNIT.get(), "Продвинутый блок создания");
        add(ModBlocks.ADVANCED_CRAFTING_MONITOR.get(), "Продвинутый монитор создания");
        add(ModBlocks.CRAFTING_ACCELERATOR_9X.get(), "Блок обработки создания 9x");
        add(ModBlocks.CRAFTING_ACCELERATOR_81X.get(), "Блок обработки создания 81x");
        add(ModBlocks.CRAFTING_ACCELERATOR_729X.get(), "Блок обработки создания 729x");
        add(ModBlocks.CRAFTING_STORAGE_1024K.get(), "Хранилище для изготовления 1М");
        add(ModBlocks.CRAFTING_STORAGE_4096K.get(), "Хранилище для изготовления 4М");
        add(ModBlocks.CRAFTING_STORAGE_16384K.get(), "Хранилище для изготовления 16М");
        add(ModBlocks.CRAFTING_STORAGE_65536K.get(), "Хранилище для изготовления 64М");
        add(ModBlocks.CRAFTING_STORAGE_262144K.get(), "Хранилище для изготовления 256М");

        add(ModBlocks.ADVANCED_PATTERN_PROVIDER.get(), "МЭ продвинутый поставщик шаблонов");
        add(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), "Экстремальный молекулярный сборщик");

        add("gui." + AED.MOD_ID + ".types_infinity", "Бесконечности");
        add("gui." + AED.MOD_ID + ".molecular_stack", "Позволяет механизмам обрабатывать предметы стаками");
        add("gui." + AED.MOD_ID + ".crafts", "Создаёт: %s");
        add("gui." + AED.MOD_ID + ".invalid_pattern", "Некорректный экстремальный шаблон");
        add("gui." + AED.MOD_ID + ".encode_pattern", "Закодировать шаблон");
        add("gui." + AED.MOD_ID + ".clear_grid", "Очистить сетку");
    }
}
