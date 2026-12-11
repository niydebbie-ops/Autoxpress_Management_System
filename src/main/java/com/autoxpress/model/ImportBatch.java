
package com.autoxpress.model;

import java.time.LocalDate;

public class ImportBatch {

    private int batchId;
    private int supplierId;
    private String batchReference;
    private LocalDate importDate;
    private String notes;

    public ImportBatch() {
    }

    public ImportBatch(int batchId, int supplierId,
                       String batchReference, LocalDate importDate,
                       String notes) {
        this.batchId = batchId;
        this.supplierId = supplierId;
        this.batchReference = batchReference;
        this.importDate = importDate;
        this.notes = notes;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getBatchReference() {
        return batchReference;
    }

    public void setBatchReference(String batchReference) {
        this.batchReference = batchReference;
    }

    public LocalDate getImportDate() {
        return importDate;
    }

    public void setImportDate(LocalDate importDate) {
        this.importDate = importDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
