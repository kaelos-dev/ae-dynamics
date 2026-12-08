package net.kaelos.aedynamics.definitions;

import net.kaelos.aedynamics.AED;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AED.MOD_ID);

    @SuppressWarnings("deprecation")
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> EXTREME_PATTERN_DATA =
            DATA_COMPONENTS.registerComponentType(
                    "extreme_pattern_data",
                    builder -> builder.persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC)
            );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }

    private ModDataComponents() {}
}
