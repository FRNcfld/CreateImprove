package com.molox.createimp.item;

import com.molox.createimp.block.template_panel.TemplatePanelBlock;
import com.molox.createimp.block.template_panel.TemplatePanelPosition;
import com.molox.createimp.util.CodecUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 1.20.1 has no data components, so Create Improve stores its per-stack data in
 * the item's NBT tag. All keys are namespaced to avoid collisions with Create.
 */
public final class ItemData {

    private static final String LINKED_TEXT = "CreateImpLinkedText";
    private static final String LABELS = "CreateImpLabels";
    private static final String SELECTED = "CreateImpSelected";
    private static final String SEARCH = "CreateImpSearch";
    private static final String TEMPLATE_TARGET = "CreateImpTemplateTarget";
    private static final String TEMPLATE_FLUID = "CreateImpTemplateFluid";

    private ItemData() {
    }

    public static boolean hasSelectedState(ItemStack stack) {
        return getSelectedState(stack) != null;
    }

    public static NetworkSelectedState getSelectedState(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(SELECTED);
        if (tag == null || !tag.hasUUID("networkId")) {
            return null;
        }
        return new NetworkSelectedState(tag.getString("labelName"), tag.getUUID("networkId"));
    }

    public static void setSelectedState(ItemStack stack, NetworkSelectedState state) {
        if (state == null) {
            stack.removeTagKey(SELECTED);
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("labelName", state.labelName());
        tag.putUUID("networkId", state.networkId());
        stack.getOrCreateTag().put(SELECTED, tag);
    }

    public static List<NetworkLabel> getLabels(ItemStack stack) {
        List<NetworkLabel> result = new ArrayList<>();
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(LABELS, Tag.TAG_LIST)) {
            return result;
        }
        ListTag list = root.getList(LABELS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.contains("icon", Tag.TAG_COMPOUND)) {
                continue;
            }
            Optional<UUID> networkId = entry.hasUUID("networkId")
                    ? Optional.of(entry.getUUID("networkId"))
                    : Optional.empty();
            result.add(new NetworkLabel(
                    entry.getString("name"),
                    ItemStack.of(entry.getCompound("icon")),
                    networkId));
        }
        return result;
    }

    public static void setLabels(ItemStack stack, List<NetworkLabel> labels) {
        if (labels == null || labels.isEmpty()) {
            stack.removeTagKey(LABELS);
            return;
        }
        ListTag list = new ListTag();
        for (NetworkLabel label : labels) {
            CompoundTag entry = new CompoundTag();
            entry.putString("name", label.name());
            entry.put("icon", label.icon().save(new CompoundTag()));
            label.networkId().ifPresent(id -> entry.putUUID("networkId", id));
            list.add(entry);
        }
        stack.getOrCreateTag().put(LABELS, list);
    }

    public static String getSearch(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(SEARCH);
        return tag == null ? "" : tag.getString("value");
    }

    public static void setSearch(ItemStack stack, String value) {
        if (value == null || value.isEmpty()) {
            stack.removeTagKey(SEARCH);
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("value", value);
        stack.getOrCreateTag().put(SEARCH, tag);
    }

    public static List<String> getLinkedText(ItemStack stack) {
        List<String> result = new ArrayList<>();
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(LINKED_TEXT, Tag.TAG_LIST)) {
            return result;
        }
        ListTag list = root.getList(LINKED_TEXT, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    public static void setLinkedText(ItemStack stack, List<String> values) {
        if (values == null || values.isEmpty()) {
            stack.removeTagKey(LINKED_TEXT);
            return;
        }
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(net.minecraft.nbt.StringTag.valueOf(value));
        }
        stack.getOrCreateTag().put(LINKED_TEXT, list);
    }

    public static TemplateOrderTarget getTemplateTarget(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TEMPLATE_TARGET);
        if (tag == null || !tag.hasUUID("network") || !tag.contains("pos", Tag.TAG_LONG)) {
            return null;
        }
        TemplatePanelBlock.PanelSlot slot;
        try {
            slot = TemplatePanelBlock.PanelSlot.valueOf(tag.getString("slot"));
        } catch (IllegalArgumentException e) {
            return null;
        }
        TemplatePanelPosition position = new TemplatePanelPosition(BlockPos.of(tag.getLong("pos")), slot);
        ItemStack display = tag.contains("display", Tag.TAG_COMPOUND)
                ? ItemStack.of(tag.getCompound("display"))
                : ItemStack.EMPTY;
        List<ItemStack> ingredients = new ArrayList<>();
        if (tag.contains("ingredients", Tag.TAG_LIST)) {
            ListTag list = tag.getList("ingredients", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ingredients.add(ItemStack.of(list.getCompound(i)));
            }
        }
        return new TemplateOrderTarget(tag.getUUID("network"), position, display, ingredients);
    }

    public static void setTemplateTarget(ItemStack stack, TemplateOrderTarget target) {
        if (target == null) {
            stack.removeTagKey(TEMPLATE_TARGET);
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putUUID("network", target.network());
        tag.putLong("pos", target.position().pos().asLong());
        tag.putString("slot", target.position().slot().name());
        tag.put("display", target.display().save(new CompoundTag()));
        ListTag ingredients = new ListTag();
        for (ItemStack ingredient : target.ingredients()) {
            ingredients.add(ingredient.save(new CompoundTag()));
        }
        tag.put("ingredients", ingredients);
        stack.getOrCreateTag().put(TEMPLATE_TARGET, tag);
    }

    public static TemplateFluidContent getFluidContent(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TEMPLATE_FLUID);
        if (tag == null) {
            return TemplateFluidContent.empty();
        }
        return CodecUtils.decode(TemplateFluidContent.CODEC, null, tag)
                .orElse(TemplateFluidContent.empty());
    }

    public static void setFluidContent(ItemStack stack, TemplateFluidContent content) {
        if (content == null || content.isEmpty()) {
            stack.removeTagKey(TEMPLATE_FLUID);
            return;
        }
        CodecUtils.encode(TemplateFluidContent.CODEC, null, content)
                .ifPresent(encoded -> stack.getOrCreateTag().put(TEMPLATE_FLUID, encoded));
    }
}
