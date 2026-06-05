
package com.hotel.hotel_api.controller;

import com.hotel.hotel_api.model.Reserva;
import com.hotel.hotel_api.services.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ReservaController {

    private final HotelService hotelService;

    public ReservaController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/reservas")
    public ResponseEntity<List<Reserva>> listarReservas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String fechaDesde) {
        return ResponseEntity.ok(hotelService.buscarReservas(estado, tipo, fechaDesde));
    }

    @GetMapping("/reservas/{id}")
    public ResponseEntity<Reserva> buscarReservaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.buscarReservaPorId(id));
    }

    @GetMapping("/habitaciones/{habitacionId}/reservas")
    public ResponseEntity<List<Reserva>> reservasPorHabitacion(@PathVariable Long habitacionId) {
        return ResponseEntity.ok(hotelService.buscarReservasPorHabitacion(habitacionId));
    }

    @PostMapping("/reservas")
    public ResponseEntity<Reserva> crearReserva(@RequestBody Reserva reserva) {
        // Obtenemos el ID de la habitación desde el JSON que manda el usuario
        Long habitacionId = reserva.getHabitacion().getId();
        Reserva nuevaReserva = hotelService.registrarReserva(habitacionId, reserva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
    }

    @PatchMapping("/reservas/{id}/cancelar")
    public ResponseEntity<Reserva> cancelarReserva(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.cancelarReserva(id));
    }

    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<Void> eliminarReserva(@PathVariable Long id) {
        hotelService.eliminarReserva(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reporte/tipos")
    public ResponseEntity<List<Map<String, Object>>> reportePorTipo() {
        return ResponseEntity.ok(hotelService.reportePorTipo());
    }
}