package net.kaelos.aedynamics.datagen;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.definitions.ModBlocks;
import net.kaelos.aedynamics.definitions.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    private final boolean ru;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, AED.MOD_ID, locale);
        if (!locale.equals("en_us") && !locale.equals("ru_ru")) {
            throw new IllegalArgumentException("Unsupported locale: " + locale);
        }
        this.ru = locale.equals("ru_ru");
    }

    @Override
    protected void addTranslations() {
        // ==================== Creative Tab ====================
        add("creativetab." + AED.MOD_ID + ".main", "AE Dynamics", "AE Dynamics");

        // ==================== Materials ====================
        add(ModItems.ELECTRITE_DUST.get(), "Electrite Dust", "Электритовая пыль");
        add(ModItems.ELECTRITE_INGOT.get(), "Electrite Ingot", "Электритовый слиток");
        add(ModItems.QUANTUM_DUST.get(), "Quantum Dust", "Квантовая пыль");
        add(ModItems.QUANTUM_ELECTRITE_ALLOY.get(), "Quantum-Electrite Alloy", "Квантово-электритовый сплав");
        add(ModItems.EMPIRITIC_CRYSTAL.get(), "Empiritic Crystal", "Эмпиритический кристалл");
        add(ModItems.PRINTED_EMPIRITIC_CIRCUIT.get(), "Printed Empiritic Circuit", "Отпечатанный эмпиритический контур");
        add(ModItems.EMPIRITIC_PROCESSOR.get(), "Empiritic Processor", "Эмпиритический процессор");
        add(ModItems.CENTRAL_CORE.get(), "Central Core", "Центральное ядро");

        // ==================== Storage Components ====================
        add(ModItems.CELL_COMPONENT_1M.get(), "1M ME Item Storage Component", "1М МЭ предметный компонент хранения");
        add(ModItems.CELL_COMPONENT_4M.get(), "4M ME Item Storage Component", "4М МЭ предметный компонент хранения");
        add(ModItems.CELL_COMPONENT_16M.get(), "16M ME Item Storage Component", "16М МЭ предметный компонент хранения");
        add(ModItems.CELL_COMPONENT_64M.get(), "64M ME Item Storage Component", "64М МЭ предметный компонент хранения");
        add(ModItems.CELL_COMPONENT_256M.get(), "256M ME Item Storage Component", "256М МЭ предметный компонент хранения");

        add(ModItems.FLUID_CELL_COMPONENT_1M.get(), "1M ME Fluid Storage Component", "1М МЭ жидкостный компонент хранения");
        add(ModItems.FLUID_CELL_COMPONENT_4M.get(), "4M ME Fluid Storage Component", "4М МЭ жидкостный компонент хранения");
        add(ModItems.FLUID_CELL_COMPONENT_16M.get(), "16M ME Fluid Storage Component", "16М МЭ жидкостный компонент хранения");
        add(ModItems.FLUID_CELL_COMPONENT_64M.get(), "64M ME Fluid Storage Component", "64М МЭ жидкостный компонент хранения");
        add(ModItems.FLUID_CELL_COMPONENT_256M.get(), "256M ME Fluid Storage Component", "256М МЭ жидкостный компонент хранения");

        // ==================== Storage Cells ====================
        add(ModItems.ADVANCED_ITEM_CELL_HOUSING.get(), "ME Advanced Item Cell Housing", "МЭ продвинутый корпус для предметной ячейки");
        add(ModItems.ITEM_STORAGE_CELL_1M.get(), "1M ME Item Storage Cell", "1М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_4M.get(), "4M ME Item Storage Cell", "4М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_16M.get(), "16M ME Item Storage Cell", "16М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_64M.get(), "64M ME Item Storage Cell", "64М МЭ предметная ячейка хранения");
        add(ModItems.ITEM_STORAGE_CELL_256M.get(), "256M ME Item Storage Cell", "256М МЭ предметная ячейка хранения");

        add(ModItems.ADVANCED_FLUID_CELL_HOUSING.get(), "ME Advanced Fluid Cell Housing", "МЭ продвинутый корпус для жидкостной ячейки");
        add(ModItems.FLUID_STORAGE_CELL_1M.get(), "1M ME Fluid Storage Cell", "1М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_4M.get(), "4M ME Fluid Storage Cell", "4М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_16M.get(), "16M ME Fluid Storage Cell", "16М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_64M.get(), "64M ME Fluid Storage Cell", "64М МЭ жидкостная ячейка хранения");
        add(ModItems.FLUID_STORAGE_CELL_256M.get(), "256M ME Fluid Storage Cell", "256М МЭ жидкостная ячейка хранения");

        // ==================== Cards ====================
        add(ModItems.EMPIRITIC_CARD.get(), "Empiritic Card", "Эмпиритическая карта");
        add(ModItems.MOLECULAR_STACK_CARD.get(), "Molecular Stack Card", "Карта молекулярный стак");
        add(ModItems.QUANTUM_SPEED_CARD.get(), "Quantum Acceleration Card", "Квантовая карта ускорения");
        add(ModItems.EXPANSION_CARD.get(), "Expansion Card", "Карта расширения");

        // ==================== Parts & Extreme ====================
        add(ModItems.ADVANCED_PATTERN_PROVIDER.get(), "ME Advanced Pattern Provider", "МЭ продвинутый поставщик шаблонов");
        add(ModItems.EXTREME_PATTERN.get(), "Extreme Encoded Pattern", "Закодированный экстремальный шаблон");
        add(ModItems.EXTREME_PATTERN_TERMINAL.get(), "ME Extreme Pattern Encoding Terminal", "МЭ экстремальный терминал кодировки шаблонов");

        // ==================== Blocks ====================
        add(ModBlocks.ADVANCED_CRAFTING_UNIT.get(), "Advanced Crafting Unit", "Продвинутый блок создания");
        add(ModBlocks.ADVANCED_CRAFTING_MONITOR.get(), "Advanced Crafting Monitor", "Продвинутый монитор создания");
        add(ModBlocks.CRAFTING_ACCELERATOR_9X.get(), "9x Crafting Co-Processing Unit", "Блок обработки создания 9x");
        add(ModBlocks.CRAFTING_ACCELERATOR_81X.get(), "81x Crafting Co-Processing Unit", "Блок обработки создания 81x");
        add(ModBlocks.CRAFTING_ACCELERATOR_729X.get(), "729x Crafting Co-Processing Unit", "Блок обработки создания 729x");
        add(ModBlocks.CRAFTING_STORAGE_1M.get(), "1M Crafting Storage", "Хранилище для изготовления 1М");
        add(ModBlocks.CRAFTING_STORAGE_4M.get(), "4M Crafting Storage", "Хранилище для изготовления 4М");
        add(ModBlocks.CRAFTING_STORAGE_16M.get(), "16M Crafting Storage", "Хранилище для изготовления 16М");
        add(ModBlocks.CRAFTING_STORAGE_64M.get(), "64M Crafting Storage", "Хранилище для изготовления 64М");
        add(ModBlocks.CRAFTING_STORAGE_256M.get(), "256M Crafting Storage", "Хранилище для изготовления 256М");
        add(ModBlocks.ADVANCED_PATTERN_PROVIDER.get(), "ME Advanced Pattern Provider", "МЭ продвинутый поставщик шаблонов");
        add(ModBlocks.EXTREME_MOLECULAR_ASSEMBLER.get(), "Extreme Molecular Assembler", "Экстремальный молекулярный сборщик");

        // ==================== Tooltips ====================
        add("tooltip." + AED.MOD_ID + ".molecular_stack_card",
                "Processes and transfers items in batches up to a full stack per cycle.",
                "Обрабатывает и переносит предметы пачками до целого стака за цикл.");
        add("tooltip." + AED.MOD_ID + ".quantum_speed_card",
                "Accelerates machine cycles to instant speed and boosts bus throughput.",
                "Ускоряет работу механизмов до мгновенного цикла и повышает скорость шин.");
        add("tooltip." + AED.MOD_ID + ".expansion_card",
                "Unlocks an additional row of 9 pattern slots in the Advanced Pattern Provider.",
                "Открывает дополнительный ряд из 9 слотов шаблонов в продвинутом поставщике.");

        // ==================== GUI ====================
        add("gui." + AED.MOD_ID + ".types_infinity", "Infinity", "Бесконечности");
        add("gui." + AED.MOD_ID + ".molecular_stack", "Allows machines to process items by the stack", "Позволяет механизмам обрабатывать предметы стаками");
        add("gui." + AED.MOD_ID + ".crafts", "Crafts: %s", "Создаёт: %s");
        add("gui." + AED.MOD_ID + ".invalid_pattern", "Invalid Extreme Pattern", "Некорректный экстремальный шаблон");
        add("gui." + AED.MOD_ID + ".encode_pattern", "Encode Pattern", "Закодировать шаблон");
        add("gui." + AED.MOD_ID + ".clear_grid", "Clear Grid", "Очистить сетку");
    }

    private void add(Item item, String en, String ru) {
        add(item, this.ru ? ru : en);
    }

    private void add(Block block, String en, String ru) {
        add(block, this.ru ? ru : en);
    }

    private void add(String key, String en, String ru) {
        add(key, this.ru ? ru : en);
    }
}
