package com.moshy.gator.internal.net;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.jetbrains.annotations.NotNull;
import org.jsoup.nodes.Entities;

import java.util.Objects;

@JsonDeserialize(using = HtmlStringDeserializer.class)
public class HtmlString {
    public final @NotNull String value;

    public HtmlString(String htmlString) {
        this.value = Entities.unescape(htmlString);
    }
    private HtmlString(@NotNull String unescapedString, Object tag) {
        this.value = unescapedString;
    }
    public static HtmlString fromUnescaped(@NotNull String unescaped) {
        return new HtmlString(unescaped, null);
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof HtmlString other)) return false;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
