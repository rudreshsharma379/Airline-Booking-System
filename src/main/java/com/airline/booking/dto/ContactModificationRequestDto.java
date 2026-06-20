package com.airline.booking.dto;

public class ContactModificationRequestDto {
    private String contactEmail;
    private String contactPhone;

    public ContactModificationRequestDto() {}

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
}
