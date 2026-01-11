package com.hotello.androidclient.dto.payment;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class PaymentMethodResponse implements Serializable {
    @SerializedName("id")
    private Integer id;

    @SerializedName("name")
    private String name;

    @SerializedName("provider")
    private String provider;

    @SerializedName("isActive")
    private Boolean isActive;

    @SerializedName("isDefault")
    private Boolean isDefault;

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getProvider() {
        return provider;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }
}
