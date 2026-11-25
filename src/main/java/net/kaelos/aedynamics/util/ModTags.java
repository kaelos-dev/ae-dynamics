package net.kaelos.aedynamics.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> EMPIRITIC_CRYSTAL =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "gems/empiritic_crystal"));
    }
}
