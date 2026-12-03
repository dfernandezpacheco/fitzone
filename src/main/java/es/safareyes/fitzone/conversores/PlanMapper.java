package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.request.GuardarPlanDto;
import es.safareyes.fitzone.dto.response.PlanResponseDto;
import es.safareyes.fitzone.modelos.Plan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlanMapper {

    @Mapping(target = "precioMensual", source = "precioMesual")
    PlanResponseDto toDto(Plan plan);

    List<PlanResponseDto> toDtoList(List<Plan> planes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombre", expression = "java(dto.nombre().trim())")
    @Mapping(target = "precioMesual", source = "precioMensual")
    Plan toEntity(GuardarPlanDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombre", expression = "java(dto.nombre().trim())")
    @Mapping(target = "precioMesual", source = "precioMensual")
    void updateEntity(GuardarPlanDto dto, @MappingTarget Plan plan);
}