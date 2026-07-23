package dev.jasonmiller.recipe_parser.fetcher;

import dev.jasonmiller.recipe_parser.exception.FetchException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PageFetcher {

    private static final Logger logger = LoggerFactory.getLogger(PageFetcher.class);
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MS = 10_000;

    public Document fetch(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("Accept-Encoding", "gzip, deflate, br")
                    .header("Connection", "keep-alive")
                    .header("Upgrade-Insecure-Requests", "1")
                    .header("Sec-Fetch-Dest", "document")
                    .header("Sec-Fetch-Mode", "navigate")
                    .header("Sec-Fetch-Site", "none")
                    .header("Sec-Fetch-User", "?1")
                    .header("Referer", "https://www.google.com/")
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .ignoreContentType(false)
                    .get();

            if (doc == null || doc.body() == null) {
                throw new FetchException(url, "Response contained no HTML body.", null);
            }

            logger.info("Successfully fetched page from {}", url);
            return doc;
        } catch (IOException e) {
            throw new FetchException(url, "Failed to retrieve the page: " + e.getMessage(), e);
        }
    }
}
