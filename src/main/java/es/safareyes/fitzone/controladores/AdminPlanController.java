package es.safareyes.fitzone.controladores;

import es.safareyes.fitzone.dto.request.GuardarPlanDto;
import es.safareyes.fitzone.dto.response.PlanResponseDto;
import es.safareyes.fitzone.servicios.PlanAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/planes")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanAdminService planAdminService;

// crear plan
    @PostMapping
    public ResponseEntity<PlanResponseDto> crearPlan(@Valid @RequestBody GuardarPlanDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planAdminService.crearPlan(dto));
    }

// actualizar plan
    @PutMapping("/{id}")
    public ResponseEntity<PlanResponseDto> actualizarPlan(
            @PathVariable Integer id,
            @Valid @RequestBody GuardarPlanDto dto) {
        return ResponseEntity.ok(planAdminService.actualizarPlan(id, dto));
    }
}