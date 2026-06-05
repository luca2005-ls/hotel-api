package com.hotel.hotel_api.services;

import com.hotel.hotel_api.model.Habitacion;
import com.hotel.hotel_api.model.Reserva;
import com.hotel.hotel_api.repository.HabitacionRepository;
import com.hotel.hotel_api.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HabitacionRepository habitacionRepository;

    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private HotelService hotelService;

    private Habitacion habitacionMock;
    private Reserva reservaMock;

    @BeforeEach
    void setUp() {
        habitacionMock = new Habitacion();
        habitacionMock.setId(1L);
        habitacionMock.setNumero(101);
        habitacionMock.setTipo("Suite");
        habitacionMock.setPrecioPorNoche(28000.0);
        habitacionMock.setDisponible(true);

        reservaMock = new Reserva();
        reservaMock.setId(1L);
        reservaMock.setHabitacion(habitacionMock);
        reservaMock.setEstado("CONFIRMADA");
        reservaMock.setTotalPagado(50000.0);
    }


    @Test
    void registrarHabitacion_DeberiaRetornarHabitacionGuardada() {
        when(habitacionRepository.save(any(Habitacion.class))).thenReturn(habitacionMock);
        Habitacion resultado = hotelService.registrarHabitacion(habitacionMock);
        assertNotNull(resultado);
        verify(habitacionRepository, times(1)).save(habitacionMock);
    }

    @Test
    void buscarHabitacionPorId_CuandoExiste_DeberiaRetornarHabitacion() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        Habitacion resultado = hotelService.buscarHabitacionPorId(1L);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void buscarHabitacionPorId_CuandoNoExiste_DeberiaLanzarExcepcion() {
        when(habitacionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> hotelService.buscarHabitacionPorId(99L));
    }

    @Test
    void listarHabitaciones_DeberiaRetornarLista() {
        when(habitacionRepository.filtrarHabitaciones(any(), any())).thenReturn(List.of(habitacionMock));
        List<Habitacion> resultado = hotelService.listarHabitaciones(null, null);
        assertFalse(resultado.isEmpty());
    }

    @Test
    void actualizarHabitacion_DeberiaRetornarHabitacionActualizada() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        when(habitacionRepository.save(any(Habitacion.class))).thenReturn(habitacionMock);

        Habitacion datosNuevos = new Habitacion();
        datosNuevos.setNumero(102);

        Habitacion resultado = hotelService.actualizarHabitacion(1L, datosNuevos);
        assertNotNull(resultado);
        verify(habitacionRepository).save(any(Habitacion.class));
    }

    @Test
    void eliminarHabitacion_ConReservasActivas_DeberiaLanzarExcepcion() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        when(reservaRepository.findByHabitacionId(1L)).thenReturn(List.of(reservaMock));

        assertThrows(RuntimeException.class, () -> hotelService.eliminarHabitacion(1L));
        verify(habitacionRepository, never()).delete(any());
    }

    @Test
    void eliminarHabitacion_SinReservas_DeberiaEliminarCorrectamente() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        when(reservaRepository.findByHabitacionId(1L)).thenReturn(List.of());
        assertDoesNotThrow(() -> hotelService.eliminarHabitacion(1L));
        verify(habitacionRepository).delete(habitacionMock);
    }
    

    @Test
    void registrarReserva_DeberiaAsignarHabitacionYGuardar() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reservaMock);

        Reserva resultado = hotelService.registrarReserva(1L, reservaMock);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getHabitacion().getId());
    }

    @Test
    void buscarReservaPorId_DeberiaRetornarReserva() {
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaMock));
        assertNotNull(hotelService.buscarReservaPorId(1L));
    }

    @Test
    void buscarReservasPorHabitacion_DeberiaRetornarLista() {
        when(habitacionRepository.findById(1L)).thenReturn(Optional.of(habitacionMock));
        when(reservaRepository.findByHabitacionId(1L)).thenReturn(List.of(reservaMock));
        assertFalse(hotelService.buscarReservasPorHabitacion(1L).isEmpty());
    }

    @Test
    void buscarReservas_ConFiltros_DeberiaRetornarLista() {
        when(reservaRepository.filtrarReservas(any(), any(), any())).thenReturn(List.of(reservaMock));
        assertFalse(hotelService.buscarReservas(null, null, null).isEmpty());
    }

    @Test
    void cancelarReserva_DeberiaCambiarEstadoACancelada() {
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaMock));
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reservaMock);

        Reserva cancelada = hotelService.cancelarReserva(1L);
        assertEquals("CANCELADA", cancelada.getEstado());
    }

    @Test
    void eliminarReserva_DeberiaLlamarAlRepositorio() {
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaMock));
        hotelService.eliminarReserva(1L);
        verify(reservaRepository).delete(reservaMock);
    }

    @Test
    void reportePorTipo_DeberiaGenerarEstadisticas() {
        when(habitacionRepository.findAll()).thenReturn(List.of(habitacionMock));
        when(reservaRepository.findAll()).thenReturn(List.of(reservaMock));

        List<Map<String, Object>> reporte = hotelService.reportePorTipo();

        assertFalse(reporte.isEmpty());
        assertEquals("Suite", reporte.get(0).get("tipo"));
        assertEquals(1L, reporte.get(0).get("cantidadReservas"));
        assertEquals(50000.0, reporte.get(0).get("ingresosTotales"));
        assertEquals(28000.0, reporte.get(0).get("precioPromedio"));
    }
}