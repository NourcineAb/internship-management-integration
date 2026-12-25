package com.iit.internship.controller.web.support;

import java.util.Arrays;
import java.util.List;

/** Value/label pair for {@code <select>} elements. */
public record Option(String value, String label) {

    /** All constants of an enum, labelled in French through {@link UiFormat}. */
    public static <E extends Enum<E>> List<Option> of(Class<E> type, UiFormat ui) {
        return Arrays.stream(type.getEnumConstants())
                .map(constant -> new Option(constant.name(), ui.label(constant)))
                .toList();
    }
}
