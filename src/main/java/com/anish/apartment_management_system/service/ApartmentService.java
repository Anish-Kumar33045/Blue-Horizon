package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.*;
import com.anish.apartment_management_system.entity.enums.FlatType;
import com.anish.apartment_management_system.entity.enums.ServiceRequestStatus;
import com.anish.apartment_management_system.entity.enums.VisitorRequestStatus;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final BlockRepository blockRepository;
    private final FlatRepository flatRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ResidentRepository residentRepository;
    private final StaffRepository staffRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final VisitorRequestRepository visitorRequestRepository;

    public ApartmentService(
            ApartmentRepository apartmentRepository,
            BlockRepository blockRepository,
            FlatRepository flatRepository,
            ParkingSlotRepository parkingSlotRepository,
            ResidentRepository residentRepository,
            StaffRepository staffRepository,
            ServiceRequestRepository serviceRequestRepository,
            VisitorRequestRepository visitorRequestRepository) {
        this.apartmentRepository = apartmentRepository;
        this.blockRepository = blockRepository;
        this.flatRepository = flatRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.residentRepository = residentRepository;
        this.staffRepository = staffRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.visitorRequestRepository = visitorRequestRepository;
    }

    public ApartmentResponse getApartment() {
        Apartment apartment = apartmentRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not configured"));
        return ApartmentResponse.from(apartment);
    }

    @Transactional
    public ApartmentResponse updateApartment(ApartmentRequest request) {
        Apartment apartment = apartmentRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not configured"));
        apartment.setName(request.getName());
        apartment.setAddress(request.getAddress());
        apartment.setDescription(request.getDescription());
        apartment.setContactPhone(request.getContactPhone());
        apartment.setContactEmail(request.getContactEmail());
        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    public List<BlockResponse> listBlocks() {
        return blockRepository.findAll().stream().map(BlockResponse::from).toList();
    }

    public List<FlatResponse> listFlats(Long blockId, Boolean occupied, Integer floor) {
        List<Flat> flats = blockId != null
                ? flatRepository.findByBlockId(blockId)
                : flatRepository.findAll();
        return flats.stream()
                .filter(f -> occupied == null || f.isOccupied() == occupied)
                .filter(f -> floor == null || f.getFloor() == floor)
                .map(FlatResponse::from)
                .toList();
    }

    public FlatResponse getFlat(Long id) {
        Flat flat = flatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flat not found"));
        return FlatResponse.from(flat);
    }

    public List<ParkingSlotResponse> listParkingSlots(Boolean occupied) {
        return parkingSlotRepository.findAll().stream()
                .filter(p -> occupied == null || p.isOccupied() == occupied)
                .map(ParkingSlotResponse::from)
                .toList();
    }

    public DashboardStats dashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.totalFlats = flatRepository.count();
        stats.occupiedFlats = flatRepository.countByOccupiedTrue();
        stats.totalResidents = residentRepository.count();
        stats.totalStaff = staffRepository.count();
        stats.openServiceRequests = serviceRequestRepository.countByStatusNot(ServiceRequestStatus.COMPLETED);
        stats.pendingVisitors = visitorRequestRepository.countByStatus(VisitorRequestStatus.PENDING);
        return stats;
    }

    @Transactional
    public void ensureStructureSeeded() {
        if (apartmentRepository.count() > 0) {
            return;
        }
        Apartment apartment = new Apartment();
        apartment.setName("Blue Horizon");
        apartment.setAddress("Near Kodi Beach, Udupi District");
        apartment.setDescription("Premium residential community with 4 blocks and 200 flats.");
        apartment.setContactPhone("+91-90000-00000");
        apartment.setContactEmail("admin@bluehorizon.local");
        apartment = apartmentRepository.save(apartment);

        for (String blockName : List.of("A", "B", "C", "D")) {
            Block block = new Block();
            block.setName(blockName);
            block.setTotalFloors(10);
            block.setApartment(apartment);
            block = blockRepository.save(block);

            for (int floor = 1; floor <= 10; floor++) {
                for (int unit = 1; unit <= 5; unit++) {
                    Flat flat = new Flat();
                    String flatNumber = blockName + floor + String.format("%02d", unit);
                    flat.setFlatNumber(flatNumber);
                    flat.setFloor(floor);
                    flat.setFlatType(unit <= 3 ? FlatType.TWO_BHK : FlatType.THREE_BHK);
                    flat.setBlock(block);
                    flat = flatRepository.save(flat);

                    ParkingSlot slot = new ParkingSlot();
                    slot.setSlotNumber("P" + flatNumber);
                    slot.setFlat(flat);
                    parkingSlotRepository.save(slot);
                }
            }
        }
    }
}
