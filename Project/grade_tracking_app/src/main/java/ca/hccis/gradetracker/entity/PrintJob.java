package ca.hccis.gradetracker.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Entity mirroring the print job object returned by the printer-web-api-server's
 * GET /api/status/:id endpoint.
 *
 * @author TrenholmeC
 * @since 20261129
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrintJob {

    private String id;
    private String script;
    private String user;
    private String status;
    private boolean preview;
    private boolean print;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getScript() {
        return script;
    }

    public void setScript(String script) {
        this.script = script;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isPreview() {
        return preview;
    }

    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    public boolean isPrint() {
        return print;
    }

    public void setPrint(boolean print) {
        this.print = print;
    }
}
