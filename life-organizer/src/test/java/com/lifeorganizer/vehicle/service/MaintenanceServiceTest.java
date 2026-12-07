package com.lifeorganizer.vehicle.service;

import com.lifeorganizer.vehicle.dto.response.DueMaintenanceResponse;
import com.lifeorganizer.vehicle.entity.MaintenanceRecord;
import com.lifeorganizer.vehicle.entity.Vehicle;
import com.lifeorganizer.vehicle.enums.MaintenanceStatus;
import com.lifeorganizer.vehicle.enums.MaintenanceType;
import com.lifeorganizer.vehicle.repository.MaintenanceRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    private static final Long VEHICLE_ID = 1L;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);
    private static final int CURRENT_MILEAGE_KM = 50_000;

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private VehicleService vehicleService;

    private MaintenanceService maintenanceService;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        maintenanceService = new MaintenanceService(maintenanceRecordRepository, vehicleService, fixedClock);
        vehicle = new Vehicle("Carro", "Onix 1.0", "ABC1D23", CURRENT_MILEAGE_KM);
        when(vehicleService.getExistingVehicle(VEHICLE_ID)).thenReturn(vehicle);
    }

    @Test
    void shouldFlagOilChangeAsOverdueWhenMileageLimitWasPassed() {
        givenRecords(oilChange(LocalDate.of(2026, 6, 1), 45_000, 49_000, null));

        List<DueMaintenanceResponse> dueMaintenance = maintenanceService.findDueMaintenance(VEHICLE_ID);

        assertThat(dueMaintenance).singleElement().satisfies(due -> {
            assertThat(due.status()).isEqualTo(MaintenanceStatus.OVERDUE);
            assertThat(due.remainingKm()).isEqualTo(-1_000);
        });
    }

    @Test
    void shouldFlagAsUpcomingWhenDateIsWithinThreshold() {
        givenRecords(oilChange(LocalDate.of(2026, 6, 1), 45_000, null, TODAY.plusDays(10)));

        List<DueMaintenanceResponse> dueMaintenance = maintenanceService.findDueMaintenance(VEHICLE_ID);

        assertThat(dueMaintenance).singleElement().satisfies(due -> {
            assertThat(due.status()).isEqualTo(MaintenanceStatus.UPCOMING);
            assertThat(due.remainingDays()).isEqualTo(10L);
        });
    }

    @Test
    void shouldIgnoreMaintenanceThatIsStillFarAway() {
        givenRecords(oilChange(LocalDate.of(2026, 11, 1), 49_500, 59_500, TODAY.plusMonths(6)));

        assertThat(maintenanceService.findDueMaintenance(VEHICLE_ID)).isEmpty();
    }

    @Test
    void shouldOnlyConsiderTheMostRecentRecordOfEachType() {
        MaintenanceRecord newestOilChange = oilChange(LocalDate.of(2026, 11, 1), 49_500, 59_500, null);
        MaintenanceRecord oldOverdueOilChange = oilChange(LocalDate.of(2025, 11, 1), 39_500, 45_000, null);
        givenRecords(newestOilChange, oldOverdueOilChange);

        assertThat(maintenanceService.findDueMaintenance(VEHICLE_ID)).isEmpty();
    }

    private void givenRecords(MaintenanceRecord... recordsNewestFirst) {
        when(maintenanceRecordRepository.findByVehicleIdOrderByServiceDateDesc(VEHICLE_ID))
                .thenReturn(List.of(recordsNewestFirst));
    }

    private MaintenanceRecord oilChange(LocalDate serviceDate, int mileageKm,
                                        Integer nextServiceMileageKm, LocalDate nextServiceDate) {
        return new MaintenanceRecord(vehicle, MaintenanceType.OIL_CHANGE, serviceDate, mileageKm,
                null, null, nextServiceMileageKm, nextServiceDate);
    }
}
