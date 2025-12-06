package com.solar.monitor.service.mapper;

import com.solar.monitor.common.model.Device;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * Device MyBatis Mapper
 * Note: @Mapper annotation usage may change in Spring Boot 3.x
 */
@Mapper
public interface DeviceMapper {

    /**
     * Find all devices
     */
    @Select("SELECT * FROM device")
    List<Device> findAll();

    /**
     * Find device by ID
     */
    @Select("SELECT * FROM device WHERE id = #{id}")
    Device findById(@Param("id") Long id);

    /**
     * Find device by device ID
     */
    @Select("SELECT * FROM device WHERE device_id = #{deviceId}")
    Device findByDeviceId(@Param("deviceId") String deviceId);

    /**
     * Find devices by status
     */
    @Select("SELECT * FROM device WHERE status = #{status}")
    List<Device> findByStatus(@Param("status") String status);

    /**
     * Insert device
     * @return number of affected rows
     */
    @Insert("INSERT INTO device (device_id, device_name, device_type, location, status, " +
            "current_power, total_energy, install_date, last_update_time, firmware_version) " +
            "VALUES (#{deviceId}, #{deviceName}, #{deviceType}, #{location}, #{status}, " +
            "#{currentPower}, #{totalEnergy}, #{installDate}, #{lastUpdateTime}, #{firmwareVersion})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Device device);

    /**
     * Update device
     */
    @Update("UPDATE device SET device_name = #{deviceName}, device_type = #{deviceType}, " +
            "location = #{location}, status = #{status}, current_power = #{currentPower}, " +
            "total_energy = #{totalEnergy}, last_update_time = #{lastUpdateTime}, " +
            "firmware_version = #{firmwareVersion} WHERE id = #{id}")
    int update(Device device);

    /**
     * Delete device by ID
     */
    @Delete("DELETE FROM device WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * Count devices by status
     */
    @Select("SELECT COUNT(*) FROM device WHERE status = #{status}")
    int countByStatus(@Param("status") String status);
}