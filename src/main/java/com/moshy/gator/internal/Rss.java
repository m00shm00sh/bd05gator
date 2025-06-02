package com.moshy.gator.internal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.moshy.gator.internal.net.HtmlString;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Rss(
        @JacksonXmlElementWrapper(useWrapping = false)
        @NotNull List<@NotNull Channel> channel
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Channel(
        @NotNull HtmlString title,
        @NotNull String link,
        @NotNull HtmlString description,
        @JacksonXmlElementWrapper(useWrapping = false)
        @NotNull List<@NotNull Item> item
    ) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
        @NotNull HtmlString title,
        @NotNull String link,
        @NotNull HtmlString description,
        @NotNull String pubDate
    ) {
        public void printTitle(PrintStream out) {
            out.println(title);
        }
    }

    public static Rss fromUrl(String urlString) throws IOException {
        final var url = URI.create(urlString);
        final var request = HttpRequest.newBuilder()
                .uri(url)
                .header("User-Agent", "gator")
                .build();
        try (final var client = HttpClient.newHttpClient()) {
            final var response = client.send(request, BodyHandlers.ofInputStream());
            return new XmlMapper().readValue(response.body(), Rss.class);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
