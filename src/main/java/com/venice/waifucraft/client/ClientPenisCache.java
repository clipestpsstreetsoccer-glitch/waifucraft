package com.venice.waifucraft.client;

import java.util.HashMap;
import java.util.Map;

public class ClientPenisCache {
    private static final Map<Integer, Integer> SIZES = new HashMap<>();

    public static void set(int entityId, int size) {
        SIZES.put(entityId, size);
    }

    public static int get(int entityId) {
        return SIZES.getOrDefault(entityId, 0);
    }

    public static void remove(int entityId) {
        SIZES.remove(entityId);
    }

    public static void clear() {
        SIZES.clear();
    }
}
