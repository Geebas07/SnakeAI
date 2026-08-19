package com.example.snakeenv;

import java.util.List;

public class Utils {
    @SafeVarargs
    public static <T> void checkNullAndEmptiness(T... objs) {
        for (T obj : objs) {
            if (obj == null) {
                throw new NullPointerException("Object is null");
            }

            if (obj instanceof List<?> list && list.isEmpty()) {
                throw new IllegalStateException("List is empty");
            }
            else if (obj instanceof java.util.Set<?> set && set.isEmpty()) {
                throw new IllegalStateException("Set is empty");
            }
            else if (obj instanceof java.util.Map<?, ?> map && map.isEmpty()) {
                throw new IllegalStateException("Map is empty");
            }
        }
    }
}
