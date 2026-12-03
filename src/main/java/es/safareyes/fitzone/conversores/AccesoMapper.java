package es.safareyes.fitzone.conversores;

import es.safareyes.fitzone.dto.response.AccesoResponseDto;
import es.safareyes.fitzone.modelos.Acceso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface AccesoMapper {

    @Mapping(target = "id", source = "acceso.id")
    @Mapping(target = "dni", source = "acceso.socio.dni")
    @Mapping(target = "nombreSocio", expression = "java(acceso.getSocio().getNombre() + \" \" + acceso.getSocio().getApellidos())")
    @Mapping(target = "resultado", source = "acceso.tipoResultado")
    @Mapping(target = "codigoMotivo", source = "acceso.motivoDenegacion")
    @Mapping(target = "motivoDenegacion", source = "textoMotivo")
    @Mapping(target = "fechaHora", source = "fechaHora")
    AccesoResponseDto toDto(Acceso acceso, String textoMotivo, LocalDateTime fechaHora);
}