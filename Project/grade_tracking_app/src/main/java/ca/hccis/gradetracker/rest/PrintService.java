package ca.hccis.gradetracker.rest;

import ca.hccis.gradetracker.entity.PrintJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
 * <p>The API key is sent as an {@code Authorization: Bearer} header on every request
 * (required by all {@code /api/*} endpoints, and now also by {@code /uploads/*}), never in
 * the JSON body. Since the browser can't attach that header to an {@code <img>} tag, print
 * confirmation images are downloaded here and cached locally so the website can serve them
 * itself.
 *
 * @author TrenholmeC
 * @since 20261129
 */
@Component
public class PrintService {

    private static final Logger logger = LoggerFactory.getLogger(PrintService.class);

    private final RestClient restClient;
    private final String uploadsBaseUrl;
    private final Path imageCacheDir;

    public PrintService(@Value("${API_SERVER}") String apiServer,
                         @Value("${API_KEY}") String apiKey,
                         @Value("${print.images.dir:print-images}") String imagesDir) {
        String host = apiServer.endsWith("/") ? apiServer.substring(0, apiServer.length() - 1) : apiServer;
        String apiBaseUrl = host + "/api/";
        this.uploadsBaseUrl = host + "/uploads/";
        this.restClient = RestClient.builder()
                .baseUrl(apiBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.imageCacheDir = Paths.get(imagesDir);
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
     * Return the local copy of a completed print job's confirmation image, downloading it
     * from the API's {@code /uploads} path (with the Authorization header it now requires)
     * and caching it on disk the first time it's requested.
     *
     * @param jobId the print job id (only valid once the job's "print" flag is true)
     * @return the path of the locally cached PNG
     */
    public Path getOrDownloadPrintImage(String jobId) throws IOException {
        Path target = imageCacheDir.resolve(jobId + ".png");
        if (Files.exists(target)) {
            return target;
        }

        logger.info("Downloading print confirmation image for job {}", jobId);
        byte[] imageBytes = restClient.get()
                .uri(URI.create(uploadsBaseUrl + jobId + ".png"))
                .accept(MediaType.IMAGE_PNG)
                .retrieve()
                .body(byte[].class);

        Files.createDirectories(imageCacheDir);
        Files.write(target, imageBytes);
        return target;
    }
}
