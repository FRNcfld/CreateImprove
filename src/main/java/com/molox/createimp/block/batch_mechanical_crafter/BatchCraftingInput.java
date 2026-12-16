package com.molox.createimp.block.batch_mechanical_crafter;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class BatchCraftingInput extends net.minecraft.world.inventory.TransientCraftingContainer {

    private static final AbstractContainerMenu DUMMY_MENU = new AbstractContainerMenu(null, -1) {
        @Override
        public boolean stillValid(Player player) {
            return false;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }
    };

    public BatchCraftingInput(int width, int height, List<ItemStack> items) {
        super(DUMMY_MENU, width, height);
        if (items.size() > getContainerSize()) {
            throw new IllegalArgumentException("Too many items: " + items.size() + " > " + getContainerSize());
        }
        for (int i = 0; i < items.size(); i++) {
            setItem(i, items.get(i));
        }
    }

    public int width() {
        return getWidth();
    }

    public int height() {
        return getHeight();
    }

    public int size() {
        return getContainerSize();
    }

    public static BatchCraftingInput of(int width, int height, List<ItemStack> items) {
        return new BatchCraftingInput(width, height, items);
    }
}