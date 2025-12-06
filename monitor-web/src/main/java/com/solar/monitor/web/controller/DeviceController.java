package com.solar.monitor.web.controller;

import com.solar.monitor.common.model.Device;
import com.solar.monitor.common.model.Result;
import com.solar.monitor.service.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Device REST Controller
 */
@Tag(name = "Device Management", description = "Device management APIs")
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private static final Logger logger = LoggerFactory.getLogger(DeviceController.class);

    @Autowired
    private DeviceService deviceService;

    /**
     * Get all devices
     */
    @Operation(summary = "Get all devices")
    @GetMapping
    public Result<List<Device>> getAllDevices() {
        logger.info("Getting all devices");
        List<Device> devices = deviceService.getAllDevices();
        return Result.success(devices);
    }

    /**
     * Get device by ID
     */
    @Operation(summary = "Get device by ID")
    @GetMapping("/{id}")
    public Result<Device> getDeviceById(
            @Parameter(description = "Device ID", required = true)
            @PathVariable Long id) {
        logger.info("Getting device by ID: {}", id);
        Device device = deviceService.getDeviceById(id);
        return Result.success(device);
    }

    /**
     * Get device by device ID
     */
    @Operation(summary = "Get device by device ID")
    @GetMapping("/device/{deviceId}")
    public Result<Device> getDeviceByDeviceId(
            @Parameter(description = "Device ID string", required = true)
            @PathVariable String deviceId) {
        logger.info("Getting device by device ID: {}", deviceId);
        Device device = deviceService.getDeviceByDeviceId(deviceId);
        return Result.success(device);
    }

    /**
     * Get online devices
     */
    @Operation(summary = "Get online devices")
    @GetMapping("/online")
    public Result<List<Device>> getOnlineDevices() {
        logger.info("Getting online devices");
        List<Device> devices = deviceService.getOnlineDevices();
        return Result.success(devices);
    }

    /**
     * Create device
     */
    @Operation(summary = "Create new device")
    @PostMapping
    public Result<Device> createDevice(
            @Parameter(description = "Device object", required = true)
            @Valid @RequestBody Device device) {
        logger.info("Creating device: {}", device.getDeviceId());
        Device created = deviceService.createDevice(device);
        return Result.success(created);
    }

    /**
     * Update device
     */
    @Operation(summary = "Update device")
    @PutMapping("/{id}")
    public Result<Device> updateDevice(
            @Parameter(description = "Device ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Device object", required = true)
            @Valid @RequestBody Device device) {
        logger.info("Updating device: {}", id);
        device.setId(id);
        Device updated = deviceService.updateDevice(device);
        return Result.success(updated);
    }

    /**
     * Delete device
     */
    @Operation(summary = "Delete device")
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(
            @Parameter(description = "Device ID", required = true)
            @PathVariable @NotNull Long id) {
        logger.info("Deleting device: {}", id);
        deviceService.deleteDevice(id);
        return Result.success();
    }

    /**
     * Get device statistics
     */
    @Operation(summary = "Get device statistics")
    @GetMapping("/statistics")
    public Result<DeviceService.DeviceStatistics> getStatistics() {
        logger.info("Getting device statistics");
        DeviceService.DeviceStatistics stats = deviceService.getStatistics();
        return Result.success(stats);
    }
}
