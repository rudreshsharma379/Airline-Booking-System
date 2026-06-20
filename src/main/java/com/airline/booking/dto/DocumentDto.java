package com.airline.booking.dto;

import com.airline.booking.model.Document;
import com.airline.booking.model.DocumentType;

import java.time.LocalDate;

public class DocumentDto {
    private Long id;
    private DocumentType documentType;
    private String documentNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String issuingCountry;

    public DocumentDto() {}

    public DocumentDto(Document document) {
        this.id = document.getId();
        this.documentType = document.getDocumentType();
        this.documentNumber = document.getDocumentNumber();
        this.issueDate = document.getIssueDate();
        this.expiryDate = document.getExpiryDate();
        this.issuingCountry = document.getIssuingCountry();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getIssuingCountry() {
        return issuingCountry;
    }

    public void setIssuingCountry(String issuingCountry) {
        this.issuingCountry = issuingCountry;
    }
}
