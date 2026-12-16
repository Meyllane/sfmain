package io.github.meyllane.sfmain.application.loaders.support;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LoadReport {
    private Integer numberLoaded = 0;
    private final String label;
    private final List<ErrorReport> errorReports = new ArrayList<>();

    public LoadReport(String label) {
        this.label = label;
    }

    public void loaded() {this.numberLoaded++;}

    public void logError(Integer id, String errorMessage) {
        this.errorReports.add(new ErrorReport(id, errorMessage));
    }

    public void report(Logger logger) {
        logger.log(Level.INFO, label + " has logged " + numberLoaded + " successful loads and "
                + errorReports.size() + " errors.");
        for (ErrorReport report : errorReports) {
            logger.log(Level.WARNING, report.id() + " : " + report.errorMessage());
        }
    }

    public List<ErrorReport> getErrorReports() {
        return errorReports;
    }

    public Integer getNumberLoaded() {
        return numberLoaded;
    }

    public record ErrorReport (Integer id, String errorMessage) {}
}
