package ca.hccis.squash.rest;

import ca.hccis.squash.entity.PrintJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for the printer-web-api-server (see
 * https://github.com/TrenholmeC/printer-web-api-server and
 * https://github.com/TrenholmeC/printer-web-api-client). Submits "report-card" print jobs
 * and polls their status. The API host and the user's access key are read from the .env
 * file at the project root (imported into the Spring environment, see
 * application.properties).
 *
 * @author TrenholmeC
 * @since 20261129
 */
@Component
public class PrintService {

    private static final Logger logger = LoggerFactory.getLogger(PrintService.class);

    private final RestClient restClient;
    private final String uploadsBaseUrl;
    private final String apiKey;

    public PrintService(@Value("${API_SERVER}") String apiServer, @Value("${API_KEY}") String apiKey) {
        this.apiKey = apiKey;
        String host = apiServer.endsWith("/") ? apiServer.substring(0, apiServer.length() - 1) : apiServer;
        String apiBaseUrl = host + "/api/";
        this.uploadsBaseUrl = host + "/uploads/";
        this.restClient = RestClient.builder().baseUrl(apiBaseUrl).build();
    }

    /**
     * Submit a "report-card" print job and return the id of the created print job.
     *
     * @param courses names of each class, in the same order as grades
     * @param grades  average grade (0-100) of each class, in the same order as courses
     * @param red     0-255
     * @param green   0-255
     * @param blue    0-255
     * @return the print job id
     */
    public String submitReportCard(List<String> courses, List<Double> grades, int red, int green, int blue) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("_key", apiKey);
        body.put("red", red);
        body.put("green", green);
        body.put("blue", blue);
        body.put("courses", courses);
        body.put("grades", grades);

        logger.info("Submitting report-card print job for courses: {}", courses);

        Map<String, Object> response = restClient.post()
                .uri("script/report-card")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

        return response == null ? null : String.valueOf(response.get("id"));
    }

    /**
     * Poll the current status of a print job.
     *
     * @param jobId the print job id
     * @return the current state of the print job
     */
    public PrintJob getJobStatus(String jobId) {
        return restClient.get()
                .uri("status/{id}", jobId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(PrintJob.class);
    }

    /**
     * @param jobId the print job id
     * @return the URL of the print confirmation image for a completed print job
     *         (only valid once the job's "print" flag is true)
     */
    public String getPrintImageUrl(String jobId) {
        return uploadsBaseUrl + jobId + ".png";
    }
}
