package com.molox.createimp.item;

import com.molox.createimp.network.StreamCodecs;

import com.molox.createimp.block.template_panel.TemplatePanelPosition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import com.molox.createimp.network.RegistryFriendlyByteBuf;
import com.molox.createimp.network.ByteBufCodecs;
import com.molox.createimp.network.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

public record TemplateOrderTarget(UUID network, TemplatePanelPosition position, ItemStack display, List<ItemStack> ingredients) {

    public static final Codec<TemplateOrderTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("network").forGetter(TemplateOrderTarget::network),
            TemplatePanelPosition.CODEC.fieldOf("position").forGetter(TemplateOrderTarget::position),
            com.molox.createimp.util.StackCodec.CODEC.fieldOf("display").forGetter(TemplateOrderTarget::display),
            com.molox.createimp.util.StackCodec.CODEC.listOf().fieldOf("ingredients").forGetter(TemplateOrderTarget::ingredients)
    ).apply(instance, TemplateOrderTarget::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TemplateOrderTarget> STREAM_CODEC = StreamCodec.composite(
            StreamCodecs.UUID, TemplateOrderTarget::network,
            TemplatePanelPosition.STREAM_CODEC, TemplateOrderTarget::position,
            StreamCodecs.ITEM_STACK, TemplateOrderTarget::display,
            StreamCodecs.ITEM_STACK.apply(ByteBufCodecs.list()), TemplateOrderTarget::ingredients,
            TemplateOrderTarget::new
    );

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TemplateOrderTarget other)) {
            return false;
        }
        if (!this.network.equals(other.network) || !this.position.equals(other.position)) {
            return false;
        }
        if (!ItemStack.isSameItemSameTags(this.display, other.display)) {
            return false;
        }
        if (this.ingredients.size() != other.ingredients.size()) {
            return false;
        }
        for (int i = 0; i < this.ingredients.size(); i++) {
            if (!ItemStack.isSameItemSameTags(this.ingredients.get(i), other.ingredients.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = this.network.hashCode();
        result = 31 * result + this.position.hashCode();
        result = 31 * result + this.display.getItem().hashCode();
        return result;
    }
}