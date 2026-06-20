package com.airline.booking.dto;

public class PassengerModificationRequestDto {
    private String firstName;
    private String lastName;
    private String documentNumber;
    private String mealPreference;
    private String specialAssistance;
    private PaymentRequestDto paymentRequest;

    public PassengerModificationRequestDto() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public String getMealPreference() { return mealPreference; }
    public void setMealPreference(String mealPreference) { this.mealPreference = mealPreference; }
    public String getSpecialAssistance() { return specialAssistance; }
    public void setSpecialAssistance(String specialAssistance) { this.specialAssistance = specialAssistance; }
    public PaymentRequestDto getPaymentRequest() { return paymentRequest; }
    public void setPaymentRequest(PaymentRequestDto paymentRequest) { this.paymentRequest = paymentRequest; }
}
