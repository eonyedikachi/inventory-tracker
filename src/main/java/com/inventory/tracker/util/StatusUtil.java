package com.inventory.tracker.util;

public final class StatusUtil {

    public static final String IN_STOCK = "In Stock";
    public static final String LOW_STOCK = "Low Stock";
    public static final String OUT_OF_STOCK = "Out of Stock";

    private StatusUtil() {
    }

    public static String computeStatus(int quantityInStock, int reorderLevel) {
        if (quantityInStock == 0) {
            return OUT_OF_STOCK;
        } else if (quantityInStock <= reorderLevel) {
            return LOW_STOCK;
        } else {
            return IN_STOCK;
        }
    }
}
