package com.restaurant.restaurant_backend.service;

import com.restaurant.restaurant_backend.exception.BusinessRuleException;
import com.restaurant.restaurant_backend.exception.ResourceNotFoundException;
import com.restaurant.restaurant_backend.model.Customer;
import com.restaurant.restaurant_backend.model.DiningTable;
import com.restaurant.restaurant_backend.model.Reservation;
import com.restaurant.restaurant_backend.repository.CustomerRepository;
import com.restaurant.restaurant_backend.repository.DiningTableRepository;
import com.restaurant.restaurant_backend.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepo;
    private final DiningTableRepository tableRepo;
    private final CustomerRepository customerRepo;

    public List<Reservation> getAll() {
        return reservationRepo.findAll();
    }

    public Reservation getById(Long id) {
        return reservationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
    }

    @Transactional
    public Reservation createReservation(Reservation req) {
        validateReservationRules(req, null);
        req.setReservationCode("RES-" + System.currentTimeMillis() % 100000);
        if (req.getStatus() == null) {
            req.setStatus("CONFIRMED");
        }
        return reservationRepo.save(req);
    }

    @Transactional
    public Reservation updateReservation(Long id, Reservation req) {
        Reservation existing = getById(id);
        validateReservationRules(req, id);

        existing.setCustomer(req.getCustomer());
        existing.setDiningTable(req.getDiningTable());
        existing.setReservationDate(req.getReservationDate());
        existing.setStartTime(req.getStartTime());
        existing.setEndTime(req.getEndTime());
        existing.setGuestCount(req.getGuestCount());
        existing.setStatus(req.getStatus());
        existing.setSpecialRequest(req.getSpecialRequest());

        DiningTable table = existing.getDiningTable();
        if ("CHECKED_IN".equals(req.getStatus())) {
            table.setTableStatus("OCCUPIED");
            tableRepo.save(table);
        } else if ("CANCELLED".equals(req.getStatus()) || "COMPLETED".equals(req.getStatus())) {
            table.setTableStatus("AVAILABLE");
            tableRepo.save(table);
        }

        return reservationRepo.save(existing);
    }

    public List<DiningTable> getAvailableTables(LocalDate date, LocalTime start, LocalTime end, int guests) {
        if (!start.isBefore(end)) {
            throw new BusinessRuleException("Start time must be before end time.");
        }
        return tableRepo.findAll().stream()
                .filter(t -> !"MAINTENANCE".equals(t.getTableStatus()))
                .filter(t -> t.getSeatingCapacity() >= guests)
                .filter(t -> reservationRepo.findOverlappingReservations(
                        t.getTableId(), date, start, end, null).isEmpty())
                .toList();
    }

    private void validateReservationRules(Reservation req, Long excludeId) {
        if (!req.getStartTime().isBefore(req.getEndTime())) {
            throw new BusinessRuleException("Start time must be earlier than end time.");
        }

        DiningTable table = tableRepo.findById(req.getDiningTable().getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected dining table does not exist."));
        Customer customer = customerRepo.findById(req.getCustomer().getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected customer does not exist."));

        req.setDiningTable(table);
        req.setCustomer(customer);

        if ("MAINTENANCE".equals(table.getTableStatus())) {
            throw new BusinessRuleException("Table " + table.getTableNumber() + " is under maintenance.");
        }

        if (req.getGuestCount() > table.getSeatingCapacity()) {
            throw new BusinessRuleException(
                "Guest count (" + req.getGuestCount() + ") exceeds table capacity (" + table.getSeatingCapacity() + ")."
            );
        }

        if (!"CANCELLED".equals(req.getStatus())) {
            List<Reservation> conflicts = reservationRepo.findOverlappingReservations(
                    table.getTableId(), req.getReservationDate(), req.getStartTime(), req.getEndTime(), excludeId);
            if (!conflicts.isEmpty()) {
                throw new BusinessRuleException(
                    "Table " + table.getTableNumber() + " is already booked during this time slot."
                );
            }
        }
    }
}