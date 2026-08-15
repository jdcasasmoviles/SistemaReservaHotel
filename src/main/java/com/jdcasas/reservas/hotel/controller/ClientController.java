package com.jdcasas.reservas.hotel.controller;

import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.model.Reservation;
import com.jdcasas.reservas.hotel.service.ClientService;
import com.jdcasas.reservas.hotel.service.ReservationService;
import org.jboss.logging.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/clientes")
public class ClientController {
    
    private static final Logger LOG = Logger.getLogger(ClientController.class);
    private final ClientService clientService;
    private final ReservationService reservationService; 

    public ClientController(ClientService clientService, ReservationService reservationService) {
        this.clientService = clientService;
        this.reservationService = reservationService;
    }

    @GetMapping
    public String listClients(Model model) {
        LOG.info("GetMapping listClients");
        model.addAttribute("clientes", clientService.findAll());
        return "clients/list";
    }

    @GetMapping("/nuevo")
    public String showCreateForm(Model model) {
        LOG.info("GetMapping showCreateForm");
        model.addAttribute("cliente", new Client());
        return "clients/form";
    }

    @GetMapping("/editar/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        LOG.info("GetMapping showEditForm");
        Client client = clientService.findById(id);
        if (client != null) {
            model.addAttribute("cliente", client);
            return "clients/form";
        }
        return "redirect:/clientes";
    }

    @PostMapping("/guardar")
    public String saveClient(@ModelAttribute("cliente") Client client, 
                             RedirectAttributes redirectAttributes) {
        LOG.info("PostMapping saveClient");
        try {
            if (client.getId() != null && clientService.findById(client.getId()) == null) {
                redirectAttributes.addFlashAttribute("error", "Cliente no encontrado");
                return "redirect:/clientes";
            }
            clientService.save(client);
            redirectAttributes.addFlashAttribute("success", "✅ Cliente guardado con éxito");
        } catch (Exception e) {
            LOG.error("Error guardando cliente", e);
            redirectAttributes.addFlashAttribute("error", "❌ Error al guardar el cliente");
        }
        return "redirect:/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        LOG.info("GetMapping deleteClient " + id);
        try {
            // 1. Buscar el cliente
            Client client = clientService.findById(id);
            
            if (client == null) {
                redirectAttributes.addFlashAttribute("error", "❌ Cliente no encontrado");
                return "redirect:/clientes";
            }
            
            List<Reservation> reservas = reservationService.findByClient(id);
            
            if (!reservas.isEmpty()) {
            	LOG.info("GetMapping No se puede eliminar el cliente. Elimine primero las reservas para poder eliminar el cliente. ");
                String mensaje = "❌ No se puede eliminar el cliente '" + client.getNombre() + 
                                 "' porque tiene " + reservas.size() + 
                                 " reserva(s) asociada(s). Elimine primero las reservas para poder eliminar el cliente.";
                redirectAttributes.addFlashAttribute("error", mensaje);
                return "redirect:/clientes";
            }
            LOG.info("GetMapping Cliente eliminado ");
            clientService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "✅ Cliente eliminado con éxito");
            
        } catch (Exception e) {
            LOG.error("Error eliminando cliente", e);
            LOG.info("GetMapping Error al eliminar el cliente ");
            redirectAttributes.addFlashAttribute("error", "❌ Error al eliminar el cliente");
        }
        return "redirect:/clientes";
    }
}