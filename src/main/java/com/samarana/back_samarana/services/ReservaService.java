package com.samarana.back_samarana.services;

import com.samarana.back_samarana.entities.Reserva;
import com.samarana.back_samarana.entities.Usuario;
import com.samarana.back_samarana.entities.EstadoReserva;
import com.samarana.back_samarana.entities.Alojamiento;
import com.samarana.back_samarana.repositories.ReservaRepository;
import com.samarana.back_samarana.repositories.UsuarioRepository;
import com.samarana.back_samarana.repositories.EstadoReservaRepository;
import com.samarana.back_samarana.repositories.AlojamientoRepository; // NUEVO IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EstadoReservaRepository estadoReservaRepository;

    @Autowired
    private AlojamientoRepository alojamientoRepository; // Inyectamos esto para traer los precios reales

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    public Reserva guardar(Reserva nuevaReserva) throws Exception {
        // 1. Validar que venga un alojamiento válido
        if (nuevaReserva.getAlojamiento() == null || nuevaReserva.getAlojamiento().getId_alojamiento() == null) {
            throw new Exception("Debe especificar un alojamiento válido.");
        }

        // 2. Traer el alojamiento completo de la BD con sus precios reales
        Alojamiento alojamiento = alojamientoRepository.findById(nuevaReserva.getAlojamiento().getId_alojamiento())
                .orElseThrow(() -> new Exception("El alojamiento especificado no existe."));
        nuevaReserva.setAlojamiento(alojamiento); // Lo vinculamos completo

        // 3. Controlar que no se superpongan fechas
        List<Reserva> reservasExistentes = reservaRepository.findAll().stream()
                .filter(r -> r.getAlojamiento().getId_alojamiento().equals(alojamiento.getId_alojamiento()))
                .collect(Collectors.toList());

        for (Reserva existente : reservasExistentes) {
            if (nuevaReserva.getFecha_inicio().isBefore(existente.getFecha_fin()) &&
                    existente.getFecha_inicio().isBefore(nuevaReserva.getFecha_fin())) {
                throw new Exception("Lo sentimos, el bungalow ya está ocupado en esas fechas.");
            }
        }

        // 4. Calcular la cantidad de noches
        long noches = ChronoUnit.DAYS.between(nuevaReserva.getFecha_inicio(), nuevaReserva.getFecha_fin());
        if (noches <= 0) throw new Exception("La fecha de salida debe ser posterior a la de entrada.");

        // 5. Asignar estado inicial 'Pendiente'
        EstadoReserva estadoInicial = estadoReservaRepository.findById(1L)
                .orElseThrow(() -> new Exception("Error interno: No se encontró el estado 'Pendiente'."));
        nuevaReserva.setEstado(estadoInicial);

        // 6. Guardar usuario si corresponde
        if (nuevaReserva.getUsuario() != null) {
            Usuario usuarioGuardado = usuarioRepository.save(nuevaReserva.getUsuario());
            nuevaReserva.setUsuario(usuarioGuardado);
        }

        // =========================================================================
        // 7. CALCULAR TARIFA AUTOMÁTICA USANDO LOS PRECIOS REALES DE LA BASE DE DATOS
        // =========================================================================
        // Si la cantidad de personas es mayor a 2, usa precio_full, sino usa precio_base
        double precioPorNoche = (nuevaReserva.getCantidad_personas() > 2)
                ? alojamiento.getPrecio_full()
                : alojamiento.getPrecio_base();

        double totalCalculado = precioPorNoche * noches;
        nuevaReserva.setTotal_tarifa(totalCalculado); // Se guarda impecable en la base de datos
        // =========================================================================

        return reservaRepository.save(nuevaReserva);
    }

    public Reserva cambiarEstado(Long idReserva, Long idNuevoEstado) throws Exception {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new Exception("No se encontró la reserva con ID: " + idReserva));

        EstadoReserva nuevoEstado = estadoReservaRepository.findById(idNuevoEstado)
                .orElseThrow(() -> new Exception("El estado solicitado no existe."));

        reserva.setEstado(nuevoEstado);
        return reservaRepository.save(reserva);
    }
}