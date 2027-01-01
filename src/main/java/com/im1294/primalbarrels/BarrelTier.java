package com.im1294.primalbarrels;

/** The three barrel sizes. The id is the prefix of every registry name belonging to a tier. */
public enum BarrelTier {
    PRIMAL("primal", 9, 1),
    ADVANCED("advanced_primal", 7, 2),
    DEVELOPED("developed_primal", 9, 2);

    public final String id;
    public final int width;
    public final int height;

    BarrelTier(String id, int width, int height) {
        this.id = id;
        this.width = width;
        this.height = height;
    }

    public int slots() {
        return width * height;
    }
}
