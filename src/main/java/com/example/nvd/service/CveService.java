package com.example.nvd.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.nvd.model.Cve;
import com.example.nvd.repository.CveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CveService {

    @Autowired
    private CveRepository repository;

    private final String BASE_URL =
            "https://services.nvd.nist.gov/rest/json/cves/2.0";

    // Fetch & Save CVEs from NVD
    public void fetchAndStoreCves() {

        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        String url = BASE_URL + "?resultsPerPage=100";

        try {

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = mapper.readTree(response);

            if (root == null || !root.has("vulnerabilities")) {
                System.out.println("No data received from API");
                return;
            }

            JsonNode vulnerabilities = root.get("vulnerabilities");

            for (JsonNode node : vulnerabilities) {

                try {

                    JsonNode cveNode = node.get("cve");

                    if (cveNode == null) continue;

                    String id = cveNode.get("id").asText();
                    String source = cveNode.get("sourceIdentifier").asText();

                    // Extract English Description
                    String description = "";
                    if (cveNode.has("descriptions")) {
                        for (JsonNode desc : cveNode.get("descriptions")) {
                            if ("en".equals(desc.get("lang").asText())) {
                                description = desc.get("value").asText();
                                break;
                            }
                        }
                    }

                    // Safe Date Parsing
                    String publishedStr = cveNode.get("published").asText();
                    String modifiedStr = cveNode.get("lastModified").asText();

                    publishedStr = cleanDate(publishedStr);
                    modifiedStr = cleanDate(modifiedStr);

                    LocalDateTime published = LocalDateTime.parse(publishedStr);
                    LocalDateTime modified = LocalDateTime.parse(modifiedStr);

                    // Extract CVSS Score
                    Double score = null;

                 // IMPORTANT: metrics is NOT inside cveNode
                 JsonNode metrics = node.get("metrics");

                 if (metrics != null) {

                     // CVSS v3.1
                     if (metrics.has("cvssMetricV31")) {
                         JsonNode v31 = metrics.get("cvssMetricV31");
                         if (v31.isArray() && v31.size() > 0) {
                             score = v31.get(0)
                                     .get("cvssData")
                                     .get("baseScore")
                                     .asDouble();
                         }
                     }

                     // CVSS v3.0
                     if (score == null && metrics.has("cvssMetricV30")) {
                         JsonNode v30 = metrics.get("cvssMetricV30");
                         if (v30.isArray() && v30.size() > 0) {
                             score = v30.get(0)
                                     .get("cvssData")
                                     .get("baseScore")
                                     .asDouble();
                         }
                     }

                     // CVSS v2
                     if (score == null && metrics.has("cvssMetricV2")) {
                         JsonNode v2 = metrics.get("cvssMetricV2");
                         if (v2.isArray() && v2.size() > 0) {
                             score = v2.get(0)
                                     .get("cvssData")
                                     .get("baseScore")
                                     .asDouble();
                         }
                     }
                 }
                    // Save only if not exists
                    if (!repository.existsById(id)) {

                        Cve cve = new Cve(
                                id,
                                source,
                                published,
                                modified,
                                score,
                                description
                        );

                        System.out.println("Saving: " + id);

                        repository.save(cve);
                    }

                } catch (Exception e) {
                    System.out.println("Error processing CVE: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("API Error: " + e.getMessage());
        }
    }

    // Helper method to clean date
    private String cleanDate(String dateStr) {

        if (dateStr == null) return null;

        dateStr = dateStr.replace("Z", "");

        if (dateStr.contains(".")) {
            dateStr = dateStr.substring(0, dateStr.indexOf("."));
        }

        return dateStr;
    }

    // Pagination + Sorting
    public Page<Cve> getAll(int page, int size) {

        Pageable pageable =
                PageRequest.of(page, size,
                        Sort.by("published").descending());

        return repository.findAll(pageable);
    }

    public Cve getById(String id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("CVE not found"));
    }

    public List<Cve> filterByScore(Double score) {
        return repository.findByBaseScoreGreaterThanEqual(score);
    }

    public List<Cve> filterByLastModifiedDays(int days) {

        LocalDateTime date =
                LocalDateTime.now().minusDays(days);

        return repository.findByLastModifiedAfter(date);
    }
}