
package com.example.movie.service;

import com.example.movie.dto.request.SeatRequest;
import com.example.movie.dto.response.SeatResponse;
import com.example.movie.entity.Auditorium;
import com.example.movie.entity.Seat;
import com.example.movie.repository.AuditoriumRepository;
import com.example.movie.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatService {

    private final SeatRepository seatRepository;
    private final AuditoriumRepository auditoriumRepository;

    public SeatResponse createSeat(SeatRequest request) {

        Auditorium auditorium = auditoriumRepository.findById(
                request.auditoriumId()).orElseThrow(() -> new NoSuchElementException("Auditorium not found"));

        String rowLabel = request.rowLabel().trim().toUpperCase();

        if (seatRepository
                .existsByAuditoriumIdAndRowLabelIgnoreCaseAndSeatNumber(
                        request.auditoriumId(),
                        rowLabel,
                        request.seatNumber())) {
            throw new IllegalStateException(
                    "This seat position already exists in the auditorium");
        }

        Seat seat = new Seat();
        seat.setAuditorium(auditorium);
        seat.setRowLabel(rowLabel);
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());

        try {
            return toResponse(seatRepository.saveAndFlush(seat));
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException(
                    "This seat position already exists in the auditorium");
        }
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByAuditorium(Long auditoriumId) {

        if (!auditoriumRepository.existsById(auditoriumId)) {
            throw new NoSuchElementException("Auditorium not found");
        }

        return seatRepository.findByAuditoriumId(auditoriumId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long id) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seat not found"));

        return toResponse(seat);
    }

    public SeatResponse updateSeat(Long id, SeatRequest request) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seat not found"));

        if (!seat.getAuditorium().getId().equals(request.auditoriumId())) {
            throw new IllegalStateException(
                    "A seat cannot be moved to another auditorium");
        }

        String rowLabel = request.rowLabel().trim().toUpperCase();

        boolean positionExists = seatRepository
                .existsByAuditoriumIdAndRowLabelIgnoreCaseAndSeatNumber(
                        request.auditoriumId(),
                        rowLabel,
                        request.seatNumber());

        if (positionExists &&
                (!seat.getRowLabel().equalsIgnoreCase(rowLabel) ||
                        !seat.getSeatNumber().equals(request.seatNumber()))) {
            throw new IllegalStateException(
                    "This seat position already exists in the auditorium");
        }

        seat.setRowLabel(rowLabel);
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());

        return toResponse(seatRepository.save(seat));
    }

    public void deleteSeat(Long id) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seat not found"));

        seatRepository.delete(seat);
    }

    private SeatResponse toResponse(Seat seat) {

        return new SeatResponse(
                seat.getId(),
                seat.getAuditorium().getId(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.isActive(),
                seat.getCreatedAt(),
                seat.getUpdatedAt());
    }
}
