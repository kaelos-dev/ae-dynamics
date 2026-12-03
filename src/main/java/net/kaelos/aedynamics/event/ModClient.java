package net.kaelos.aedynamics.event;

import appeng.api.util.AEColor;
import appeng.client.render.StaticItemColor;
import appeng.client.render.crafting.CraftingCubeModel;
import appeng.client.render.crafting.CraftingMonitorRenderer;
import appeng.hooks.BuiltInModelHooks;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.client.render.AdvancedCraftingUnitModelProvider;
import net.kaelos.aedynamics.definitions.ModBlockEntities;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.definitions.ModScreens;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = AED.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClient {
    @SubscribeEvent
    public static void onConstructMod(final FMLConstructModEvent event) {
        registerModels();
    }

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(ModScreens::init);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ADVANCED_CRAFTING_MONITOR.get(), CraftingMonitorRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(final RegisterColorHandlersEvent.Item event) {
        event.register(new StaticItemColor(AEColor.TRANSPARENT), ModItems.EXTREME_PATTERN_TERMINAL.get());
    }

    public static void registerModels() {
        for (AdvancedCraftingUnitType type : AdvancedCraftingUnitType.values()) {
            BuiltInModelHooks.addBuiltInModel(
                    ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/crafting/" + type.getId() + "_formed"),
                    new CraftingCubeModel(new AdvancedCraftingUnitModelProvider(type))
            );
        }
    }
}
