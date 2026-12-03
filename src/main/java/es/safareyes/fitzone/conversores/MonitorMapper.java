package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.response.MonitorRecepcionDto;
import es.safareyes.fitzone.modelos.Monitor;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MonitorMapper {

    MonitorRecepcionDto toDto(Monitor monitor);

    List<MonitorRecepcionDto> toDtoList(List<Monitor> monitores);
}