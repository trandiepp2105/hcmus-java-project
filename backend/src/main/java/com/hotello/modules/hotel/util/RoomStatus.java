package com.hotello.modules.hotel.util;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum RoomStatus {
    @JsonProperty("available")
    AVAILABLE, 
    
    @JsonProperty("booked")
    BOOKED, 
    
    @JsonProperty("occupied")
    OCCUPIED,

    @JsonProperty("maintenance")
    MAINTENANCE;   
}
