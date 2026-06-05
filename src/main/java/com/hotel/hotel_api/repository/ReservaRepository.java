package com.hotel.hotel_api.repository;

import com.hotel.hotel_api.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByHabitacionId(Long habitacionId);

    @Query("SELECT r FROM Reserva r JOIN r.habitacion h WHERE " +
            "(:estado IS NULL OR r.estado = :estado) AND " +
            "(:tipo IS NULL OR h.tipo = :tipo) AND " +
            "(:fechaDesde IS NULL OR r.fechaEntrada >= :fechaDesde)")
    List<Reserva> filtrarReservas(@Param("estado") String estado,
                                  @Param("tipo") String tipo,
                                  @Param("fechaDesde") String fechaDesde);
}