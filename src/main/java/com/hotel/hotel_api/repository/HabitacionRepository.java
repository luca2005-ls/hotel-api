package com.hotel.hotel_api.repository;

import com.hotel.hotel_api.model.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {

    @Query("SELECT h FROM Habitacion h WHERE " +
            "(:tipo IS NULL OR h.tipo = :tipo) AND " +
            "(:disponible IS NULL OR h.disponible = :disponible)")
    List<Habitacion> filtrarHabitaciones(@Param("tipo") String tipo, @Param("disponible") Boolean disponible);

}