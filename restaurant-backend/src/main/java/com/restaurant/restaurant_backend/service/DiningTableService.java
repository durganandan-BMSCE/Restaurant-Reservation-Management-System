// DiningTableService.java
package com.restaurant.restaurant_backend.service;

import com.restaurant.restaurant_backend.exception.*;
import com.restaurant.restaurant_backend.model.DiningTable;
import com.restaurant.restaurant_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DiningTableService {
    private final DiningTableRepository tableRepo;
    private final ReservationRepository reservationRepo;

    public List<DiningTable> getAll() {
        return tableRepo.findAll();
    }

    public DiningTable getById(Long id) {
        return tableRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Table not found: " + id));
    }

    public DiningTable create(DiningTable table) {
        return tableRepo.save(table);
    }

    public DiningTable update(Long id, DiningTable req) {
        DiningTable existing = getById(id);
        existing.setTableNumber(req.getTableNumber());
        existing.setSeatingCapacity(req.getSeatingCapacity());
        existing.setSectionName(req.getSectionName());
        existing.setTableStatus(req.getTableStatus());
        return tableRepo.save(existing);
    }

    public void delete(Long id) {
        DiningTable table = getById(id);
        if (reservationRepo.existsFutureReservationsForTable(id, LocalDate.now())) {
            throw new BusinessRuleException(
                    "Cannot delete table with active or future reservations. Set status to MAINTENANCE instead.");
        }
        tableRepo.delete(table);
    }
}