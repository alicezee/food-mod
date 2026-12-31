package com.alicezee.foodmod.nutrition;

import net.minecraft.util.StringRepresentable;

public enum Allergen implements StringRepresentable {
    MILK("milk"),
    EGG("egg"),
    WHEAT("wheat"),
    FISH("fish"),
    SOY("soy"),
    SHELLFISH("shellfish"),
    PEANUT("peanut"),
    TREE_NUT("tree_nut"),
    SESAME("sesame");

    public static final Allergen[] VALUES = values();
    private final String id;

    Allergen(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
