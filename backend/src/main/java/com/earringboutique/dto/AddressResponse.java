package com.earringboutique.dto;

import com.earringboutique.model.CustomerAddress;

public class AddressResponse {
    private Long id;
    private String fullName;
    private String phone;
    private String addressLineOne;
    private String addressLineTwo;
    private String city;
    private String state;
    private String pincode;
    private boolean isDefault;

    public AddressResponse(CustomerAddress address) {
        this.id = address.getId();
        this.fullName = address.getFullName();
        this.phone = address.getPhone();
        this.addressLineOne = address.getAddressLineOne();
        this.addressLineTwo = address.getAddressLineTwo();
        this.city = address.getCity();
        this.state = address.getState();
        this.pincode = address.getPincode();
        this.isDefault = address.isDefault();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddressLineOne() {
        return addressLineOne;
    }

    public String getAddressLineTwo() {
        return addressLineTwo;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }

    public boolean isDefault() {
        return isDefault;
    }
}
