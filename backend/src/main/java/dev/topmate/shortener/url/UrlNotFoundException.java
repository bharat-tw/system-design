package dev.topmate.shortener.url;

public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String code) {
        super("Short URL not found: " + code);
    }
}

