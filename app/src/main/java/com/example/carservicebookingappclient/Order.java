package com.example.carservicebookingappclient;



public class Order {
    private String customerName;
    private String serviceType;
    private String carModel;
    private String preferredDate;
    private String branch;

    public Order() {

    }

    public Order(String customerName, String serviceType, String carModel, String preferredDate, String branch) {
        this.customerName = customerName;
        this.serviceType = serviceType;
        this.carModel = carModel;
        this.preferredDate = preferredDate;
        this.branch = branch;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getCarModel() {
        return carModel;
    }

    public void setCarModel(String carModel) {
        this.carModel = carModel;
    }

    public String getPreferredDate() {
        return preferredDate;
    }

    public void setPreferredDate(String preferredDate) {
        this.preferredDate = preferredDate;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }
}
