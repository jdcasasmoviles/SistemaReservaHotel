package com.jdcasas.reservas.hotel.controller;
import com.jdcasas.reservas.hotel.model.Room;
import com.jdcasas.reservas.hotel.service.RoomService;

import java.util.List;

import org.jboss.logging.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/habitaciones")
public class RoomController {
    private static final Logger LOG = Logger.getLogger(RoomController.class);
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public String listRooms(Model model) {
        LOG.info("GetMapping listRooms size " + roomService.findAll().size());
        List<Room> rooms = roomService.findAll();
        
        // Debug - imprimir en consola
        rooms.forEach(room -> {
            System.out.println("Habitación: " + room.getNumero() + " - " + room.getTipo() + " - Disponible: " + room.getDisponibilidad());
        });
        
        model.addAttribute("habitaciones", rooms);
        return "rooms/list";
    }

    @GetMapping("/nuevo")
    public String showCreateForm(Model model) {
        LOG.info("GetMapping showCreateForm");
        model.addAttribute("habitacion", new Room());
        return "rooms/form";
    }

    @GetMapping("/editar/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        LOG.info("GetMapping showEditForm");
        Room room = roomService.findById(id);
        if (room != null) {
            model.addAttribute("habitacion", room);
            return "rooms/form";
        }
        return "redirect:/habitaciones";
    }

    @PostMapping("/guardar")
    public String saveRoom(@ModelAttribute("habitacion") Room room,
                          RedirectAttributes redirectAttributes) {
        LOG.info("GetMapping saveRoom");
        try {
            roomService.save(room);
            redirectAttributes.addFlashAttribute("success", "Habitación guardada con éxito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar la habitación");
        }
        return "redirect:/habitaciones";
    }

    @GetMapping("/eliminar/{id}")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        LOG.info("GetMapping deleteRoom");
        try {
            roomService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Habitación eliminada con éxito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la habitación");
        }
        return "redirect:/habitaciones";
    }
}
