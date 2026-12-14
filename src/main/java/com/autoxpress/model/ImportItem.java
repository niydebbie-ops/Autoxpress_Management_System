
package com.autoxpress.model;

import java.math.BigDecimal;

public class ImportItem {

    private int importItemId;
    private int batchId;
    private int productId;
    private int quantityReceived;
    private int quantityAvailable;
    private int quantityUsed;
    private BigDecimal unitCost;
    private BigDecimal sellingPrice;

    public ImportItem() {
    }

    public ImportItem(int importItemId, int batchId, int productId,
                      int quantityReceived, int quantityAvailable,
                      int quantityUsed,
                      BigDecimal unitCost, BigDecimal sellingPrice) {
        this.importItemId = importItemId;
        this.batchId = batchId;
        this.productId = productId;
        this.quantityReceived = quantityReceived;
        this.quantityAvailable = quantityAvailable;
        this.quantityUsed = quantityUsed;
        this.unitCost = unitCost;
        this.sellingPrice = sellingPrice;
    }

    public int getImportItemId() {
        return importItemId;
    }

    public void setImportItemId(int importItemId) {
        this.importItemId = importItemId;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(int quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public int getQuantityUsed() { return quantityUsed; }
    public void setQuantityUsed(int quantityUsed) { this.quantityUsed = quantityUsed; }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }
}
