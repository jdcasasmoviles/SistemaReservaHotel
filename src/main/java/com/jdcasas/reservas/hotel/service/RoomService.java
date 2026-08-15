package com.jdcasas.reservas.hotel.service;

import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    public Room findById(Long id) {
        return roomRepository.findById(id).orElse(null);
    }

    public Room save(Room room) {
        return roomRepository.save(room);
    }

    public void deleteById(Long id) {
        roomRepository.deleteById(id);
    }

    public List<Room> findAvailableRooms() {
        return roomRepository.findByDisponibilidadTrue();
    }

    public List<Room> findAvailableRoomsBetweenDates(LocalDate fechaEntrada, LocalDate fechaSalida) {
        return roomRepository.findAvailableRoomsBetweenDates(fechaEntrada, fechaSalida);
    }
}
