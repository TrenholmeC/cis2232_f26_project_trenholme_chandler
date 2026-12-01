package ca.hccis.squash.controllers;

import ca.hccis.squash.bo.ItemBO;
import ca.hccis.squash.entity.ClassAverageGrade;
import ca.hccis.squash.entity.PrintJob;
import ca.hccis.squash.rest.PrintService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller to submit "report-card" print jobs to the printer-web-api-server
 * (https://github.com/TrenholmeC/printer-web-api-server) using the
 * printer-web-api-client protocol (https://github.com/TrenholmeC/printer-web-api-client),
 * and to poll the resulting print job until its print confirmation image is ready.
 *
 * @author TrenholmeC
 * @since 20261129
 */
@Controller
@RequestMapping("/print")
public class PrintController {

    private static final Logger logger = LoggerFactory.getLogger(PrintController.class);

    private final PrintService printService;

    @Autowired
    public PrintController(PrintService printService) {
        this.printService = printService;
    }

    /**
     * Show the report card print form, pre-filled with the current weighted average grade
     * (0-100) for every class that has at least one marked gradable item.
     */
    @GetMapping("/reportCard")
    public String reportCard(Model model) {
        ItemBO itemBO = new ItemBO();
        ArrayList<ClassAverageGrade> classAverageGrades = itemBO.processAverageGradeByClassName();
        model.addAttribute("classAverageGrades", classAverageGrades);

        if (classAverageGrades == null || classAverageGrades.isEmpty()) {
            model.addAttribute("messageError", "No classes with marked gradable items were found");
        }

        return "print/reportCard";
    }

    /**
     * Submit a report-card print job for the selected classes. Averages are recalculated
     * from the database rather than trusted from the form, so the print job always reflects
     * the latest marks.
     *
     * @param selectedClassNames names of the classes the user chose to include, from the
     *                            checkboxes on the report card form
     * @param red                0-255
     * @param green              0-255
     * @param blue               0-255
     */
    @PostMapping("/reportCard/submit")
    public String reportCardSubmit(Model model,
                                    @RequestParam(required = false) List<String> selectedClassNames,
                                    @RequestParam int red,
                                    @RequestParam int green,
                                    @RequestParam int blue) {

        ItemBO itemBO = new ItemBO();
        ArrayList<ClassAverageGrade> classAverageGrades = itemBO.processAverageGradeByClassName();

        List<String> courses = new ArrayList<>();
        List<Double> grades = new ArrayList<>();

        if (classAverageGrades != null && selectedClassNames != null) {
            for (ClassAverageGrade classAverageGrade : classAverageGrades) {
                if (selectedClassNames.contains(classAverageGrade.getClassName())) {
                    courses.add(classAverageGrade.getClassName());
                    grades.add(classAverageGrade.getAverageGrade());
                }
            }
        }

        if (courses.isEmpty()) {
            model.addAttribute("classAverageGrades", classAverageGrades);
            model.addAttribute("messageError", "Select at least one class to print");
            return "print/reportCard";
        }

        try {
            String jobId = printService.submitReportCard(courses, grades, red, green, blue);
            return "redirect:/print/reportCard/status/" + jobId;
        } catch (RestClientException e) {
            logger.error("Exception submitting report-card print job", e);
            model.addAttribute("classAverageGrades", classAverageGrades);
            model.addAttribute("messageError", "Could not reach the print server");
            return "print/reportCard";
        }
    }

    /**
     * Page that polls (via JavaScript) the print job until it is finished and shows the
     * print confirmation image.
     */
    @GetMapping("/reportCard/status/{jobId}")
    public String reportCardStatus(Model model, @PathVariable String jobId) {
        model.addAttribute("jobId", jobId);
        model.addAttribute("printImageUrl", printService.getPrintImageUrl(jobId));
        return "print/reportCardStatus";
    }

    /**
     * JSON endpoint used by the status page's JavaScript to poll a print job's current
     * state without exposing the API key to the browser.
     */
    @GetMapping("/reportCard/poll/{jobId}")
    @ResponseBody
    public Map<String, Object> pollReportCardStatus(@PathVariable String jobId) {

        Map<String, Object> result = new LinkedHashMap<>();
        try {
            PrintJob printJob = printService.getJobStatus(jobId);
            if (printJob == null) {
                result.put("found", false);
                return result;
            }
            result.put("found", true);
            result.put("status", printJob.getStatus());
            result.put("print", printJob.isPrint());
        } catch (RestClientException e) {
            logger.error("Exception polling report-card print job status", e);
            result.put("found", false);
            result.put("error", "Could not reach the print server");
        }
        return result;
    }
}
