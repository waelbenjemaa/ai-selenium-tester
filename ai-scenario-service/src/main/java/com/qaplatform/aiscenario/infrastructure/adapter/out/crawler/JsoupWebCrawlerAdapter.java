package com.qaplatform.aiscenario.infrastructure.adapter.out.crawler;

import com.qaplatform.aiscenario.domain.exception.TargetUrlUnreachableException;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import com.qaplatform.aiscenario.domain.port.out.WebCrawlerPort;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

@Component("jsoupWebCrawlerAdapter")
public class JsoupWebCrawlerAdapter implements WebCrawlerPort {

    @Override
    public List<CrawledPageContent> crawlApplication(String targetUrl, int maxPages, PreAuthConfig authConfig) {
        List<CrawledPageContent> pages = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();
        queue.add(targetUrl);

        URI rootUri = URI.create(targetUrl);
        String rootHost = rootUri.getHost();

        while (!queue.isEmpty() && pages.size() < maxPages) {
            String currentUrl = queue.poll();
            if (!visited.add(currentUrl)) continue;
            try {
                Document doc = Jsoup.connect(currentUrl)
                        .userAgent("QA-Platform-Exhaustive-Crawler/2.0")
                        .timeout(12_000)
                        .get();

                List<CrawledPageContent.DiscoveredTab> tabs = new ArrayList<>();
                for (Element tab : doc.select("[role=tab], [data-bs-toggle=tab], .nav-tabs a, .nav-tabs button")) {
                    tabs.add(new CrawledPageContent.DiscoveredTab(
                            tab.text().trim(), buildSelectorHint(tab), List.of(), List.of()));
                    if (tabs.size() >= 20) break;
                }

                List<String> buttons = new ArrayList<>();
                for (Element btn : doc.select("button, [role=button], input[type=submit], input[type=button]")) {
                    String label = btn.text().isBlank() ? btn.attr("value") : btn.text().trim();
                    buttons.add(btn.tagName() + " '" + label + "' (" + buildSelectorHint(btn) + ")");
                    if (buttons.size() >= 40) break;
                }

                List<CrawledPageContent.DiscoveredForm> forms = new ArrayList<>();
                int idx = 1;
                for (Element form : doc.select("form")) {
                    List<String> fFields = new ArrayList<>();
                    for (Element input : form.select("input, select, textarea")) {
                        fFields.add(input.tagName() + "[type=" + input.attr("type")
                                + ",selector=" + buildSelectorHint(input) + "]");
                    }
                    forms.add(new CrawledPageContent.DiscoveredForm(buildSelectorHint(form), "Form #" + idx++, fFields));
                    if (forms.size() >= 20) break;
                }

                List<String> formFields = new ArrayList<>();
                for (Element input : doc.select("input, select, textarea")) {
                    formFields.add(input.tagName() + "[type=" + input.attr("type")
                            + ",selector=" + buildSelectorHint(input) + ",name=" + input.attr("name") + "]");
                    if (formFields.size() >= 35) break;
                }

                List<String> links = new ArrayList<>();
                for (Element link : doc.select("a[href]")) {
                    String absUrl = link.absUrl("href");
                    if (!absUrl.isBlank() && absUrl.startsWith("http")) {
                        URI linkUri = URI.create(absUrl);
                        if (rootHost != null && rootHost.equalsIgnoreCase(linkUri.getHost())) {
                            links.add(link.text().trim() + " -> " + absUrl);
                            if (!visited.contains(absUrl)) queue.add(absUrl);
                        }
                    }
                    if (links.size() >= 25) break;
                }

                String path = URI.create(currentUrl).getPath();
                pages.add(new CrawledPageContent(
                        currentUrl,
                        doc.title().isBlank() ? currentUrl : doc.title(),
                        (path == null || path.isBlank()) ? "/" : path,
                        buttons, formFields, tabs, buttons, forms, links));
            } catch (Exception ex) {
                if (pages.isEmpty()) {
                    throw new TargetUrlUnreachableException("Impossible d'analyser l'URL cible : " + currentUrl, ex);
                }
            }
        }
        return pages;
    }

    private String buildSelectorHint(Element el) {
        if (!el.id().isBlank()) return "#" + el.id();
        String name = el.attr("name");
        if (!name.isBlank()) return el.tagName() + "[name='" + name + "']";
        return el.tagName();
    }
}
