package com.airline.booking.dto;

import com.airline.booking.model.PriorityLevel;

public class PriorityBookingRequestDto extends InitiateBookingRequestDto {
    private PriorityLevel priority;

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }
}
