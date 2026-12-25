package com.iit.internship.controller.web.support;

/** One breadcrumb element. A {@code null} url renders the current page. */
public record Crumb(String label, String url) {

    public static Crumb of(String label, String url) {
        return new Crumb(label, url);
    }

    public static Crumb current(String label) {
        return new Crumb(label, null);
    }
}
