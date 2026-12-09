package net.kaelos.aedynamics.event;

import appeng.client.renderer.blockentity.CraftingMonitorRenderer;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.client.render.AdvancedCraftingUnitModelProvider;
import net.kaelos.aedynamics.definitions.ModBlockEntities;
import net.kaelos.aedynamics.definitions.ModScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = AED.MOD_ID, value = Dist.CLIENT)
public class ModClient {
    @SubscribeEvent
    public static void onRegisterBlockStateModels(final RegisterBlockStateModels event) {
        event.registerModel(
                AdvancedCraftingUnitModelProvider.Unbaked.ID,
                AdvancedCraftingUnitModelProvider.Unbaked.MAP_CODEC
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ADVANCED_CRAFTING_MONITOR.get(), CraftingMonitorRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterScreens(final RegisterMenuScreensEvent event) {
        ModScreens.init(event);
    }
}
