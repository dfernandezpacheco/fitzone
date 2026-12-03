package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.request.CrearTurnoRecepcionDto;
import es.safareyes.fitzone.dto.response.ActividadDisponibleSocioDto;
import es.safareyes.fitzone.dto.response.TurnoRecepcionDto;
import es.safareyes.fitzone.modelos.Actividad;
import es.safareyes.fitzone.modelos.Monitor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ReservaMapper.class})
public interface ActividadMapper {

    @Mapping(target = "plazasDisponibles", expression = "java(Math.max(0L, actividad.getAforoMaximo() - reservasConfirmadas))")
    @Mapping(target = "monitor", source = "actividad.monitor", qualifiedByName = "nombreMonitor")
    ActividadDisponibleSocioDto toDisponibleSocioDto(Actividad actividad, long reservasConfirmadas);

    @Mapping(target = "monitorId", source = "actividad.monitor.id")
    @Mapping(target = "nombreMonitor", source = "actividad.monitor", qualifiedByName = "nombreMonitor")
    @Mapping(target = "reservasConfirmadas", source = "reservasConfirmadas")
    TurnoRecepcionDto toTurnoRecepcionDto(Actividad actividad, long reservasConfirmadas);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombre", expression = "java(dto.nombre().trim())")
    @Mapping(target = "dia", expression = "java(dto.fecha().atTime(dto.hora()))")
    @Mapping(target = "sala", expression = "java(dto.sala().trim())")
    @Mapping(target = "monitor", source = "monitor")
    @Mapping(target = "reservas", ignore = true)
    Actividad toEntity(CrearTurnoRecepcionDto dto, Monitor monitor);
}