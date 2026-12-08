package net.kaelos.aedynamics.definitions;

import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.menu.ExtremePatternTerminalMenu;
import net.kaelos.aedynamics.menu.provider.AdvancedPatternProviderMenu;
import net.kaelos.aedynamics.menu.molecularassembler.ExtremeMolecularAssemblerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AED.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<AdvancedPatternProviderMenu>> ADVANCED_PATTERN_PROVIDER =
            MENUS.register("advanced_pattern_provider", () -> AdvancedPatternProviderMenu.TYPE);

    public static final DeferredHolder<MenuType<?>, MenuType<ExtremePatternTerminalMenu>> EXTREME_PATTERN_TERMINAL =
            MENUS.register("extreme_pattern_terminal", () -> ExtremePatternTerminalMenu.TYPE);

    public static final DeferredHolder<MenuType<?>, MenuType<ExtremeMolecularAssemblerMenu>> EXTREME_MOLECULAR_ASSEMBLER =
            MENUS.register("extreme_molecular_assembler", () -> ExtremeMolecularAssemblerMenu.TYPE);

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }

    private ModMenus() {}
}
