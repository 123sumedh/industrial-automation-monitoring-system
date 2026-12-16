
package com.industrial.industrial_automation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "machines")
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String machineCode;

    @Column(nullable = false)
    private String machineName;

    private String machineType;

    private String location;

    private String manufacturer;

    private String modelNumber;

    private String description;

    private Boolean operational = true;

    private LocalDateTime installationDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(name = "opc_ua_endpoint")
    private String opcUaEndpoint;

    @Column(name = "opc_ua_namespace_uri")
    private String opcUaNamespaceUri;

    @Column(name = "opc_ua_enabled")
    private Boolean opcUaEnabled = false;

    public Machine() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (operational == null) {
            operational = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getMachineCode() {
        return machineCode;
    }

    public void setMachineCode(String machineCode) {
        this.machineCode = machineCode;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getMachineType() {
        return machineType;
    }

    public void setMachineType(String machineType) {
        this.machineType = machineType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getOperational() {
        return operational;
    }

    public void setOperational(Boolean operational) {
        this.operational = operational;
    }

    public LocalDateTime getInstallationDate() {
        return installationDate;
    }

    public void setInstallationDate(LocalDateTime installationDate) {
        this.installationDate = installationDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getOpcUaEndpoint() {
        return opcUaEndpoint;
    }

    public void setOpcUaEndpoint(String opcUaEndpoint) {
        this.opcUaEndpoint = opcUaEndpoint;
    }

    public String getOpcUaNamespaceUri() {
        return opcUaNamespaceUri;
    }

    public void setOpcUaNamespaceUri(String opcUaNamespaceUri) {
        this.opcUaNamespaceUri = opcUaNamespaceUri;
    }

    public Boolean getOpcUaEnabled() {
        return opcUaEnabled;
    }

    public void setOpcUaEnabled(Boolean opcUaEnabled) {
        this.opcUaEnabled = opcUaEnabled;
    }

}
