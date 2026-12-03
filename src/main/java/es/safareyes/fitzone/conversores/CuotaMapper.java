package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.response.CuotaAdminDto;
import es.safareyes.fitzone.modelos.Cuota;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CuotaMapper {

    @Mapping(target = "socioId", source = "socio.id")
    @Mapping(target = "nombreSocio", source = "socio.nombre")
    @Mapping(target = "apellidosSocio", source = "socio.apellidos")
    @Mapping(target = "dni", source = "socio.dni")
    @Mapping(target = "nombrePlan", source = "socio.plan.nombre")
    CuotaAdminDto toDto(Cuota cuota);

    List<CuotaAdminDto> toDtoList(List<Cuota> cuotas);
}