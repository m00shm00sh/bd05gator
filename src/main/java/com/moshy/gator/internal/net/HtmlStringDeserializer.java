package com.moshy.gator.internal.net;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class HtmlStringDeserializer extends StdDeserializer<HtmlString> {
    public HtmlStringDeserializer() {
        this(null);
    }

    public HtmlStringDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public @NotNull HtmlString deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        return new HtmlString(p.getText());
    }
}
