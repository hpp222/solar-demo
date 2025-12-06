
package com.solar.monitor.web.controller;

import com.solar.monitor.common.model.Device;
import com.solar.monitor.common.model.Result;
import com.solar.monitor.service.service.DeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Device REST Controller
 * Contains upgrade pain points:
 * 1. Swagger annotations deprecated in newer versions (should use OpenAPI 3)
 * 2. @RequestMapping patterns changed in Spring 6
 * 3. @Autowired field injection discouraged (should use constructor injection)
 */
@Api(tags = "Device Management")
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private static final Logger logger = LoggerFactory.getLogger(DeviceController.class);

    /**
     * Field injection - not recommended in newer Spring versions
     * Should use constructor injection instead
     */
    @Autowired
    private DeviceService deviceService;

    /**
     * Get all devices
     */
    @ApiOperation("Get all devices")
    @GetMapping
    public Result<List<Device>> getAllDevices() {
        logger.info("Getting all devices");
        List<Device> devices = deviceService.getAllDevices();
        return Result.success(devices);
    }

    /**
     * Get device by ID
     */
    @ApiOperation("Get device by ID")
    @GetMapping("/{id}")
    public Result<Device> getDeviceById(
            @ApiParam(value = "Device ID", required = true)
            @PathVariable Long id) {
        logger.info("Getting device by ID: {}", id);
        Device device = deviceService.getDeviceById(id);
        return Result.success(device);
    }

    /**
     * Get device by device ID
     */
    @ApiOperation("Get device by device ID")
    @GetMapping("/device/{deviceId}")
    public Result<Device> getDeviceByDeviceId(
            @ApiParam(value = "Device ID string", required = true)
            @PathVariable String deviceId) {
        logger.info("Getting device by device ID: {}", deviceId);
        Device device = deviceService.getDeviceByDeviceId(deviceId);
        return Result.success(device);
    }

    /**
     * Get online devices
     */
    @ApiOperation("Get online devices")
    @GetMapping("/online")
    public Result<List<Device>> getOnlineDevices() {
        logger.info("Getting online devices");
        List<Device> devices = deviceService.getOnlineDevices();
        return Result.success(devices);
    }

    /**
     * Create device
     * @Valid annotation behavior changed in Spring Boot 3.x
     */
    @ApiOperation("Create new device")
    @PostMapping
    public Result<Device> createDevice(
            @ApiParam(value = "Device object", required = true)
            @Valid @RequestBody Device device) {
        logger.info("Creating device: {}", device.getDeviceId());
        Device created = deviceService.createDevice(device);
        return Result.success(created);
    }

    /**
     * Update device
     */
    @ApiOperation("Update device")
    @PutMapping("/{id}")
    public Result<Device> updateDevice(
            @ApiParam(value = "Device ID", required = true)
            @PathVariable Long id,
            @ApiParam(value = "Device object", required = true)
            @Valid @RequestBody Device device) {
        logger.info("Updating device: {}", id);
        device.setId(id);
        Device updated = deviceService.updateDevice(device);
        return Result.success(updated);
    }

    /**
     * Delete device
     */
    @ApiOperation("Delete device")
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(
            @ApiParam(value = "Device ID", required = true)
            @PathVariable @NotNull Long id) {
        logger.info("Deleting device: {}", id);
        deviceService.deleteDevice(id);
        return Result.success();
    }

    /**
     * Get device statistics
     */
    @ApiOperation("Get device statistics")
    @GetMapping("/statistics")
    public Result<DeviceService.DeviceStatistics> getStatistics() {
        logger.info("Getting device statistics");
        DeviceService.DeviceStatistics stats = deviceService.getStatistics();
        return Result.success(stats);
    }
}
