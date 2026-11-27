package com.hsrg.scaffold.common.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class TreeUtils {

    private TreeUtils() {
    }

    public static <T> List<T> build(List<T> list,
                                    Function<T, String> getId,
                                    Function<T, String> getParentId,
                                    BiConsumer<T, List<T>> setChildren) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, T> nodeMap = new HashMap<>();
        Map<String, List<T>> childrenMap = new HashMap<>();
        for (T item : list) {
            String id = getId.apply(item);
            nodeMap.put(id, item);
            List<T> children = new ArrayList<>();
            childrenMap.put(id, children);
            setChildren.accept(item, children);
        }
        List<T> roots = new ArrayList<>();
        for (T item : list) {
            String parentId = getParentId.apply(item);
            if (parentId == null || parentId.isBlank() || "0".equals(parentId) || !nodeMap.containsKey(parentId)) {
                roots.add(item);
            } else {
                childrenMap.get(parentId).add(item);
            }
        }
        return roots;
    }
}
