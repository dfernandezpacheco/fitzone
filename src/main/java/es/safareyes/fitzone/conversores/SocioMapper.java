package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.request.ActualizarSocioDto;
import es.safareyes.fitzone.dto.request.CrearSocioDto;
import es.safareyes.fitzone.dto.response.MiPerfilSocioDto;
import es.safareyes.fitzone.dto.response.SocioResponseDto;
import es.safareyes.fitzone.modelos.Plan;
import es.safareyes.fitzone.modelos.Socio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {PlanMapper.class})
public interface SocioMapper {

    SocioResponseDto toDto(Socio socio);

    List<SocioResponseDto> toDtoList(List<Socio> socios);

    @Mapping(target = "usuario", source = "usuario.usuario")
    @Mapping(target = "planId", source = "plan.id")
    @Mapping(target = "planNombre", source = "plan.nombre")
    @Mapping(target = "precioMensual", source = "plan.precioMesual")
    MiPerfilSocioDto toMiPerfilDto(Socio socio);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dni", expression = "java(dto.dni().trim().toUpperCase())")
    @Mapping(target = "nombre", expression = "java(dto.nombre().trim())")
    @Mapping(target = "apellidos", expression = "java(dto.apellidos().trim())")
    @Mapping(target = "email", expression = "java(dto.email().trim().toLowerCase())")
    @Mapping(target = "telefono", expression = "java(dto.telefono() != null ? dto.telefono().trim() : null)")
    @Mapping(target = "matricula", expression = "java(dto.matricula() == null || dto.matricula().isBlank() ? null : dto.matricula().trim().toUpperCase())")
    @Mapping(target = "fechaAlta", expression = "java(java.time.LocalDate.now())")
    @Mapping(target = "activo", constant = "true")
    @Mapping(target = "reservas", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "plan", source = "plan")
    Socio toEntity(CrearSocioDto dto, Plan plan);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dni", ignore = true)
    @Mapping(target = "nombre", expression = "java(dto.nombre().trim())")
    @Mapping(target = "apellidos", expression = "java(dto.apellidos().trim())")
    @Mapping(target = "email", expression = "java(dto.email().trim().toLowerCase())")
    @Mapping(target = "telefono", expression = "java(dto.telefono() != null ? dto.telefono().trim() : null)")
    @Mapping(target = "matricula", expression = "java(dto.matricula() == null || dto.matricula().isBlank() ? null : dto.matricula().trim().toUpperCase())")
    @Mapping(target = "fechaAlta", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "reservas", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "plan", source = "plan")
    void updateEntity(ActualizarSocioDto dto, Plan plan, @MappingTarget Socio socio);
}