package net.kaelos.aedynamics.event;

import appeng.api.util.AEColor;
import appeng.client.render.StaticItemColor;
import appeng.client.render.crafting.CraftingCubeModel;
import appeng.client.render.crafting.CraftingMonitorRenderer;
import appeng.hooks.BuiltInModelHooks;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.unit.AdvancedCraftingUnitType;
import net.kaelos.aedynamics.client.render.AdvancedCraftingUnitModelProvider;
import net.kaelos.aedynamics.definitions.ModBlockEntities;
import net.kaelos.aedynamics.definitions.ModItems;
import net.kaelos.aedynamics.definitions.ModScreens;
import net.kaelos.aedynamics.item.storage.TieredStorageCell;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = AED.MOD_ID, value = Dist.CLIENT)
public class ModClient {
    @SubscribeEvent
    public static void onConstructMod(final FMLConstructModEvent event) {
        for (AdvancedCraftingUnitType type : AdvancedCraftingUnitType.values()) {
            BuiltInModelHooks.addBuiltInModel(
                    ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/crafting/" + type.getId() + "_formed"),
                    new CraftingCubeModel(new AdvancedCraftingUnitModelProvider(type))
            );
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(final ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        var spriteGetter = event.getTextureGetter();

        for (AdvancedCraftingUnitType type : AdvancedCraftingUnitType.values()) {
            BakedModel baked = new AdvancedCraftingUnitModelProvider(type).getBakedModel(spriteGetter);
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(type.getBlock());
            for (var entry : models.entrySet()) {
                var mrl = entry.getKey();
                if (mrl.id().equals(blockId) && mrl.getVariant().contains("formed=true")) {
                    entry.setValue(baked);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ADVANCED_CRAFTING_MONITOR.get(), CraftingMonitorRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterScreens(final RegisterMenuScreensEvent event) {
        ModScreens.init(event);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(final RegisterColorHandlersEvent.Item event) {
        event.register(
                TieredStorageCell::getColor,
                ModItems.ITEM_STORAGE_CELL_1M.get(),
                ModItems.ITEM_STORAGE_CELL_4M.get(),
                ModItems.ITEM_STORAGE_CELL_16M.get(),
                ModItems.ITEM_STORAGE_CELL_64M.get(),
                ModItems.ITEM_STORAGE_CELL_256M.get(),
                ModItems.FLUID_STORAGE_CELL_1M.get(),
                ModItems.FLUID_STORAGE_CELL_4M.get(),
                ModItems.FLUID_STORAGE_CELL_16M.get(),
                ModItems.FLUID_STORAGE_CELL_64M.get(),
                ModItems.FLUID_STORAGE_CELL_256M.get()
        );
        var terminalColor = new StaticItemColor(AEColor.TRANSPARENT);
        event.register(
                (stack, tintIndex) -> 0xFF000000 | terminalColor.getColor(stack, tintIndex),
                ModItems.EXTREME_PATTERN_TERMINAL.get()
        );
    }
}
