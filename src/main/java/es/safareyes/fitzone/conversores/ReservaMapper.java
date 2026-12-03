package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.response.ActividadResumenDto;
import es.safareyes.fitzone.dto.response.ReservaRecepcionDto;
import es.safareyes.fitzone.dto.response.ReservaSocioDto;
import es.safareyes.fitzone.modelos.Monitor;
import es.safareyes.fitzone.modelos.Reserva;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservaMapper {

    @Mapping(target = "actividadId", source = "actividad.id")
    @Mapping(target = "actividadNombre", source = "actividad.nombre")
    @Mapping(target = "fechaActividad", source = "actividad.dia")
    @Mapping(target = "hora", source = "actividad.hora")
    @Mapping(target = "duracion", source = "actividad.duracion")
    @Mapping(target = "sala", source = "actividad.sala")
    @Mapping(target = "monitor", source = "actividad.monitor", qualifiedByName = "nombreMonitor")
    ReservaSocioDto toSocioDto(Reserva reserva);

    List<ReservaSocioDto> toSocioDtoList(List<Reserva> reservas);

    @Mapping(target = "reservaId", source = "id")
    @Mapping(target = "socioId", source = "socio.id")
    @Mapping(target = "nombreSocio", source = "socio.nombre")
    @Mapping(target = "apellidoSocio", source = "socio.apellidos")
    ReservaRecepcionDto toRecepcionDto(Reserva reserva);

    List<ReservaRecepcionDto> toRecepcionDtoList(List<Reserva> reservas);

    @Mapping(target = "nombre", source = "actividad.nombre")
    @Mapping(target = "fecha", source = "actividad.dia")
    @Mapping(target = "hora", source = "actividad.hora")
    @Mapping(target = "sala", source = "actividad.sala")
    @Mapping(target = "monitor", source = "actividad.monitor", qualifiedByName = "nombreMonitor")
    ActividadResumenDto toActividadResumenDto(Reserva reserva);

    @Named("nombreMonitor")
    default String formatearMonitor(Monitor monitor) {
        if (monitor == null) {
            return null;
        }
        return monitor.getNombre() + (monitor.getApellido() == null ? "" : " " + monitor.getApellido());
    }
}