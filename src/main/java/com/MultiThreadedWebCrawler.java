package com;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MultiThreadedWebCrawler {
    private final Set<String> visitedUrls = ConcurrentHashMap.newKeySet();
    private final AtomicInteger activeTasks = new AtomicInteger(0);
    private final ExecutorService executor;
    private final HttpClient httpClient;
    // Updated pattern to capture both absolute and relative URLs
    private final Pattern linkPattern = Pattern.compile(
            "href=[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE
    );
    private final String baseDomain;
    private final int maxDepth;

    public MultiThreadedWebCrawler(int threadCount, String baseDomain, int maxDepth) {
        this.executor = Executors.newFixedThreadPool(threadCount);
        this.httpClient = HttpClient.newBuilder()
                                    .connectTimeout(Duration.ofSeconds(10))
                                    .followRedirects(HttpClient.Redirect.NORMAL)
                                    .build();
        this.baseDomain = baseDomain;
        this.maxDepth = maxDepth;
    }

    public void crawl(String startUrl) {
        activeTasks.incrementAndGet();
        executor.submit(() -> crawlPage(startUrl, 0));

        // Wait for all tasks to complete
        while (activeTasks.get() > 0) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        shutdown();
        visitedUrls.forEach(url -> System.out.println("  - " + url));
    }

    private void crawlPage(String url, int depth) {
        try {
            // Check if already visited or max depth reached
            if (!visitedUrls.add(url) || depth >= maxDepth) {
                return;
            }

            String content = fetchPage(url);

            Set<String> links = extractLinks(content);

            for (String link : links) {
                String absoluteUrl = resolveUrl(url, link);
                if (absoluteUrl != null && isValidUrl(absoluteUrl) && !visitedUrls.contains(absoluteUrl)) {
                    activeTasks.incrementAndGet();
                    executor.submit(() -> crawlPage(absoluteUrl, depth + 1));
                }
            }
        } catch (Exception e) {
            System.err.println("Error crawling " + url + ": " + e.getMessage());
        } finally {
            activeTasks.decrementAndGet();
        }
    }

    private String fetchPage(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(URI.create(url))
                                         .timeout(Duration.ofSeconds(10))
                                         .header("User-Agent", "Mozilla/5.0 (Custom Web Crawler)")
                                         .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }

        return response.body();
    }

    private Set<String> extractLinks(String html) {
        Set<String> links = ConcurrentHashMap.newKeySet();
        Matcher matcher = linkPattern.matcher(html);

        while (matcher.find()) {
            String link = matcher.group(1).trim();
            // Filter out non-HTTP(S) links (mailto:, javascript:, etc.)
            if (!link.startsWith("javascript:") &&
                        !link.startsWith("mailto:") &&
                        !link.startsWith("#") &&
                        !link.isEmpty()) {
                links.add(link);
            }
        }

        return links;
    }

    private String resolveUrl(String baseUrl, String link) {
        try {
            URI base = URI.create(baseUrl);
            URI resolved = base.resolve(link);
            // Normalize the URL (remove fragments, etc.)
            return new URI(
                    resolved.getScheme(),
                    resolved.getAuthority(),
                    resolved.getPath(),
                    resolved.getQuery(),
                    null  // Remove fragment
            ).toString();
        } catch (Exception e) {
            System.err.println("Failed to resolve URL: " + link + " from base: " + baseUrl);
            return null;
        }
    }

    private boolean isValidUrl(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            // Check if the host contains the base domain
            return host != null && host.contains(baseDomain);
        } catch (Exception e) {
            return false;
        }
    }

    public void shutdown() {
        executor.shutdown();
    }

    public static void main(String[] args) {
        // Use just the domain name for baseDomain parameter
        MultiThreadedWebCrawler crawler = new MultiThreadedWebCrawler(
                5,                          // 5 threads
                "news.yahoo.com",          // base domain
                2                          // max depth (reduced for testing)
        );
        crawler.crawl("https://news.yahoo.com");  // Use https
    }
}
