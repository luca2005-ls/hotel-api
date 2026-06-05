package com.hotel.hotel_api.services;

import com.hotel.hotel_api.model.Habitacion;
import com.hotel.hotel_api.model.Reserva;
import com.hotel.hotel_api.repository.HabitacionRepository;
import com.hotel.hotel_api.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private final HabitacionRepository habitacionRepository;
    private final ReservaRepository reservaRepository;

    public HotelService(HabitacionRepository habitacionRepository, ReservaRepository reservaRepository) {
        this.habitacionRepository = habitacionRepository;
        this.reservaRepository = reservaRepository;
    }

    public Habitacion registrarHabitacion(Habitacion habitacion) {
        return habitacionRepository.save(habitacion);
    }

    public Habitacion buscarHabitacionPorId(Long id) {
        return habitacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Habitación no encontrada con ID: " + id));
    }

    public List<Habitacion> listarHabitaciones(String tipo, Boolean disponible) {
        return habitacionRepository.filtrarHabitaciones(tipo, disponible);
    }

    public Habitacion actualizarHabitacion(Long id, Habitacion datosNuevos) {
        Habitacion existente = buscarHabitacionPorId(id);

        existente.setNumero(datosNuevos.getNumero());
        existente.setTipo(datosNuevos.getTipo());
        existente.setPrecioPorNoche(datosNuevos.getPrecioPorNoche());
        existente.setDescripcion(datosNuevos.getDescripcion());
        existente.setDisponible(datosNuevos.getDisponible());

        return habitacionRepository.save(existente);
    }

    public void eliminarHabitacion(Long id) {
        Habitacion habitacion = buscarHabitacionPorId(id);
        List<Reserva> reservasDeEstaHabitacion = reservaRepository.findByHabitacionId(id);

        for (Reserva reserva : reservasDeEstaHabitacion) {
            if (reserva.getEstado().equals("CONFIRMADA") || reserva.getEstado().equals("PENDIENTE")) {
                throw new RuntimeException("Conflicto: No se puede eliminar la habitación porque tiene reservas activas (Confirmadas o Pendientes).");
            }
        }

        habitacionRepository.delete(habitacion);
    }

    public Reserva registrarReserva(Long habitacionId, Reserva reserva) {
        Habitacion habitacion = buscarHabitacionPorId(habitacionId);
        reserva.setHabitacion(habitacion);
        return reservaRepository.save(reserva);
    }

    public Reserva buscarReservaPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Reserva no encontrada con ID: " + id));
    }

    public List<Reserva> buscarReservasPorHabitacion(Long habitacionId) {
        buscarHabitacionPorId(habitacionId);
        return reservaRepository.findByHabitacionId(habitacionId);
    }

    public List<Reserva> buscarReservas(String estado, String tipo, String fechaDesde) {
        return reservaRepository.filtrarReservas(estado, tipo, fechaDesde);
    }

    public Reserva cancelarReserva(Long id) {
        Reserva reserva = buscarReservaPorId(id);
        reserva.setEstado("CANCELADA");
        return reservaRepository.save(reserva);
    }

    public void eliminarReserva(Long id) {
        Reserva reserva = buscarReservaPorId(id);
        reservaRepository.delete(reserva);
    }

    public List<Map<String, Object>> reportePorTipo() {
        List<Habitacion> habitaciones = habitacionRepository.findAll();
        List<Reserva> reservas = reservaRepository.findAll();

        Map<String, List<Habitacion>> habitacionesPorTipo = habitaciones.stream()
                .collect(Collectors.groupingBy(Habitacion::getTipo));

        return habitacionesPorTipo.entrySet().stream().map(entry -> {
            String tipo = entry.getKey();
            List<Habitacion> habsDelTipo = entry.getValue();

            List<Reserva> reservasDelTipo = reservas.stream()
                    .filter(r -> r.getHabitacion().getTipo().equals(tipo))
                    .toList();

            long cantidadReservas = reservasDelTipo.size();
            double ingresosTotales = reservasDelTipo.stream().mapToDouble(Reserva::getTotalPagado).sum();
            double precioPromedio = habsDelTipo.stream().mapToDouble(Habitacion::getPrecioPorNoche).average().orElse(0.0);

            Map<String, Object> stats = new HashMap<>();
            stats.put("tipo", tipo);
            stats.put("cantidadReservas", cantidadReservas);
            stats.put("ingresosTotales", ingresosTotales);
            stats.put("precioPromedio", precioPromedio);

            return stats;
        }).collect(Collectors.toList());
    }
}