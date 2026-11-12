package com.tictactoe;

import net.minecraft.util.StringRepresentable;

/** What is drawn in one square of the board. */
public enum Mark implements StringRepresentable {
    EMPTY("empty"),
    X("x"),
    O("o");

    private final String name;

    Mark(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
