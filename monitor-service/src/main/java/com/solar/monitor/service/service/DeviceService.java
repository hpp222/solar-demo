package com.solar.monitor.service.service;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.solar.monitor.common.exception.BusinessException;
import com.solar.monitor.common.model.Device;
import com.solar.monitor.common.utils.DateUtils;
import com.solar.monitor.common.utils.JsonUtils;
import com.solar.monitor.common.utils.StringUtils;
import com.solar.monitor.service.mapper.DeviceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Device Service
 * Contains multiple upgrade pain points:
 * 1. Guava Cache usage (deprecated methods)
 * 2. Date API usage (should migrate to java.time)
 * 3. @PostConstruct and @Autowired annotations behavior changes in Spring 6
 */
@Service
public class DeviceService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceService.class);

    @Autowired
    private DeviceMapper deviceMapper;

    /**
     * Guava Cache - Usage pattern changed in newer versions
     * CacheBuilder methods deprecated or removed
     */
    private Cache<Long, Device> deviceCache;

    @PostConstruct
    public void init() {
        // Guava Cache initialization - some methods deprecated
        deviceCache = CacheBuilder.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build();
        logger.info("Device cache initialized");
    }

    /**
     * Get all devices
     */
    public List<Device> getAllDevices() {
        List<Device> devices = deviceMapper.findAll();
        logger.info("Found {} devices", devices.size());
        return devices;
    }

    /**
     * Get device by ID with cache
     * Guava Cache.getIfPresent() usage might change
     */
    public Device getDeviceById(Long id) {
        // Try cache first
        Device cached = deviceCache.getIfPresent(id);
        if (cached != null) {
            logger.debug("Device {} found in cache", id);
            return cached;
        }

        Device device = deviceMapper.findById(id);
        if (device == null) {
            throw new BusinessException(404, "Device not found: " + id);
        }

        // Put in cache
        deviceCache.put(id, device);
        return device;
    }

    /**
     * Get device by device ID
     */
    public Device getDeviceByDeviceId(String deviceId) {
        if (StringUtils.isEmpty(deviceId)) {
            throw new BusinessException("Device ID cannot be empty");
        }

        Device device = deviceMapper.findByDeviceId(deviceId);
        if (device == null) {
            throw new BusinessException(404, "Device not found: " + deviceId);
        }
        return device;
    }

    /**
     * Get online devices
     * Uses Guava Lists which might have compatibility issues
     */
    public List<Device> getOnlineDevices() {
        List<Device> allDevices = deviceMapper.findByStatus("ONLINE");
        // Using Guava Lists.newArrayList() - deprecated in newer versions
        return Lists.newArrayList(allDevices);
    }

    /**
     * Create new device
     * Uses deprecated Date API
     */
    public Device createDevice(Device device) {
        if (device == null) {
            throw new BusinessException("Device cannot be null");
        }

        // Validate device
        validateDevice(device);

        // Set timestamps using deprecated Date API
        Date now = DateUtils.now();
        device.setInstallDate(now);
        device.setLastUpdateTime(now);

        int result = deviceMapper.insert(device);
        if (result <= 0) {
            throw new BusinessException("Failed to create device");
        }

        logger.info("Device created: {}", JsonUtils.toJson(device));
        return device;
    }

    /**
     * Update device
     */
    public Device updateDevice(Device device) {
        if (device == null || device.getId() == null) {
            throw new BusinessException("Invalid device");
        }

        // Check if device exists
        Device existing = deviceMapper.findById(device.getId());
        if (existing == null) {
            throw new BusinessException(404, "Device not found: " + device.getId());
        }

        // Update timestamp
        device.setLastUpdateTime(DateUtils.now());

        int result = deviceMapper.update(device);
        if (result <= 0) {
            throw new BusinessException("Failed to update device");
        }

        // Invalidate cache
        deviceCache.invalidate(device.getId());

        logger.info("Device updated: {}", device.getId());
        return device;
    }

    /**
     * Delete device
     */
    public void deleteDevice(Long id) {
        if (id == null) {
            throw new BusinessException("Device ID cannot be null");
        }

        Device device = deviceMapper.findById(id);
        if (device == null) {
            throw new BusinessException(404, "Device not found: " + id);
        }

        int result = deviceMapper.deleteById(id);
        if (result <= 0) {
            throw new BusinessException("Failed to delete device");
        }

        // Invalidate cache
        deviceCache.invalidate(id);

        logger.info("Device deleted: {}", id);
    }

    /**
     * Get device statistics
     * Uses Stream API which works but could be optimized in newer Java versions
     */
    public DeviceStatistics getStatistics() {
        List<Device> allDevices = deviceMapper.findAll();

        long onlineCount = allDevices.stream()
                .filter(Device::isOperational)
                .count();

        double totalPower = allDevices.stream()
                .filter(Device::isOperational)
                .mapToDouble(d -> d.getCurrentPower() != null ? d.getCurrentPower() : 0.0)
                .sum();

        double totalEnergy = allDevices.stream()
                .mapToDouble(d -> d.getTotalEnergy() != null ? d.getTotalEnergy() : 0.0)
                .sum();

        DeviceStatistics stats = new DeviceStatistics();
        stats.setTotalDevices(allDevices.size());
        stats.setOnlineDevices((int) onlineCount);
        stats.setOfflineDevices(allDevices.size() - (int) onlineCount);
        stats.setTotalCurrentPower(totalPower);
        stats.setTotalEnergy(totalEnergy);

        return stats;
    }

    /**
     * Validate device
     */
    private void validateDevice(Device device) {
        if (StringUtils.isEmpty(device.getDeviceId())) {
            throw new BusinessException("Device ID is required");
        }
        if (StringUtils.isEmpty(device.getDeviceName())) {
            throw new BusinessException("Device name is required");
        }
        if (StringUtils.isEmpty(device.getDeviceType())) {
            throw new BusinessException("Device type is required");
        }
    }

    /**
     * Inner class for device statistics
     */
    public static class DeviceStatistics {
        private int totalDevices;
        private int onlineDevices;
        private int offlineDevices;
        private double totalCurrentPower;
        private double totalEnergy;

        // Getters and setters
        public int getTotalDevices() { return totalDevices; }
        public void setTotalDevices(int totalDevices) { this.totalDevices = totalDevices; }

        public int getOnlineDevices() { return onlineDevices; }
        public void setOnlineDevices(int onlineDevices) { this.onlineDevices = onlineDevices; }

        public int getOfflineDevices() { return offlineDevices; }
        public void setOfflineDevices(int offlineDevices) { this.offlineDevices = offlineDevices; }

        public double getTotalCurrentPower() { return totalCurrentPower; }
        public void setTotalCurrentPower(double totalCurrentPower) { this.totalCurrentPower = totalCurrentPower; }

        public double getTotalEnergy() { return totalEnergy; }
        public void setTotalEnergy(double totalEnergy) { this.totalEnergy = totalEnergy; }
    }
}