package com.reliquias;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public class ArmaduraAncestral implements ArmorMaterial {
    @Override
    public int getDurabilityForType(ArmorItem.Type tipo) {
        return 900;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type tipo) {
        return switch (tipo) {
            case HELMET -> 5;
            case CHESTPLATE -> 10;
            case LEGGINGS -> 8;
            case BOOTS -> 5;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Reliquias.LIGA.get());
    }

    @Override
    public String getName() {
        return "reliquias:ancestral";
    }

    @Override
    public float getToughness() {
        return 5F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.15F;
    }
}
