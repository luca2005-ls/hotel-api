package com.hotel.hotel_api.controller;

import com.hotel.hotel_api.model.Habitacion;
import com.hotel.hotel_api.services.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/habitaciones")
public class HabitacionController {

    private final HotelService hotelService;

    public HabitacionController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public ResponseEntity<List<Habitacion>> listarHabitaciones(
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Boolean disponible) {
        List<Habitacion> lista = hotelService.listarHabitaciones(tipo, disponible);
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Habitacion> buscarPorId(@PathVariable Long id) {
        Habitacion habitacion = hotelService.buscarHabitacionPorId(id);
        return ResponseEntity.ok(habitacion);
    }

    @PostMapping
    public ResponseEntity<Habitacion> crearHabitacion(@RequestBody Habitacion habitacion) {
        Habitacion nuevaHabitacion = hotelService.registrarHabitacion(habitacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaHabitacion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Habitacion> actualizarHabitacion(@PathVariable Long id, @RequestBody Habitacion habitacion) {
        Habitacion actualizada = hotelService.actualizarHabitacion(id, habitacion);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarHabitacion(@PathVariable Long id) {
        hotelService.eliminarHabitacion(id);
        return ResponseEntity.noContent().build();
    }
}