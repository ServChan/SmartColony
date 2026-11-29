package org.lts.smartcolony.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ItemIds {
    private ItemIds() {
    }

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static Item item(String id) {
        Identifier key = Identifier.tryParse(id);
        if (key == null) {
            return Items.AIR;
        }
        return BuiltInRegistries.ITEM.getValue(key);
    }

    public static ItemStack stack(String id, int count) {
        Item item = item(id);
        if (item == Items.AIR || count <= 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, count);
    }

    public static Component name(String id) {
        ItemStack stack = stack(id, 1);
        return stack.isEmpty() ? Component.literal(id) : stack.getHoverName();
    }

    public static String potion(ItemStack stack) {
        net.minecraft.world.item.alchemy.PotionContents contents = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) {
            return "";
        }
        return contents.potion().get().unwrapKey().map(key -> key.identifier().getPath()).orElse("");
    }

    public static boolean healingPotion(ItemStack stack) {
        return stack.is(Items.POTION) && org.lts.smartcolony.core.Brewing.healing(potion(stack));
    }

    public static boolean exists(String id) {
        return item(id) != Items.AIR;
    }

    public static boolean is(ItemStack stack, String id) {
        return !stack.isEmpty() && id(stack).equals(id);
    }
}
