package UrlPools;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class Jsoup {
    public static void main(String[] args) {
        getUrl("https://www.nipic.com/");
    }

    private static void getUrl(String baseUrl) {
        Map<String, Boolean> oldMap = new LinkedHashMap<>();
        try {
            URL url = new URL(baseUrl);
            String oldLinkHost = url.getProtocol() + "://" + url.getHost();

            oldMap.put(baseUrl, false);
            oldMap = crawlerLinks(oldLinkHost, oldMap);

            for (Map.Entry<String, Boolean> mapping : oldMap.entrySet()) {
                System.out.println("Links：" + mapping.getKey());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Map<String, Boolean> crawlerLinks(String oldLinkHost, Map<String, Boolean> oldMap) {
        Map<String, Boolean> newMap = new LinkedHashMap<>();
        String oldLink = "";

        for (Map.Entry<String, Boolean> mapping : oldMap.entrySet()) {
            if (!mapping.getValue()) {
                try {
                    oldLink = mapping.getKey();
                    System.out.println("Get: " + oldLink);
                    Document doc = Jsoup.connect(oldLink).get();
                    Elements links = doc.select("a[href]");
                    for (Element link : links) {
                        String newLink = link.attr("abs:href").trim();

                        if (newLink.endsWith("/")) {
                            newLink = newLink.substring(0, newLink.length() - 1);
                        }
                        if (!newMap.containsKey(newLink) && !oldMap.containsKey(newLink) && newLink.contains(oldLinkHost)) {
                            newMap.put(newLink, false);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Fail: " + oldLink + " -> " + e.getMessage());
                }
            }
        }
        oldMap.replace(oldLink, false, true);
        if (!newMap.isEmpty()) {
            oldMap.putAll(newMap);
            oldMap.putAll(crawlerLinks(oldLinkHost, oldMap));
        }
        return oldMap;
    }
}