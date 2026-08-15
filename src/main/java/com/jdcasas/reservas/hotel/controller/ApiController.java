package com.jdcasas.reservas.hotel.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.service.ClientService;
import com.jdcasas.reservas.hotel.service.RoomService;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    private final ClientService clientService;
    private final RoomService roomService;
    
    public ApiController(ClientService clientService, RoomService roomService) {
        this.clientService = clientService;
        this.roomService = roomService;
    }
    
    @GetMapping("/clientes")
    public List<Client> getClientes() {
        return clientService.findAll();
    }
    
    @GetMapping("/habitaciones/disponibles")
    public List<Room> getHabitacionesDisponibles() {
        return roomService.findAvailableRooms();
    }
}