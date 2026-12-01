package com.cine_teatro.comunidad.controller;

import com.cine_teatro.comunidad.dto.*;
import com.cine_teatro.comunidad.model.*;
import com.cine_teatro.comunidad.service.ComunidadService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.*;

@RestController
@RequestMapping("/api/v1/comunidad")
public class ComunidadController {

    private final ComunidadService service;

    public ComunidadController(ComunidadService service) {
        this.service = service;
    }

    private String user(Jwt jwt) {
        return jwt.getSubject();
    }

    private boolean admin(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains("ADMIN");
    }

    // ================= PUBLICACIONES =================

    @Operation(
            tags = {"Publicaciones"},
            summary = "Listar publicaciones",
            description = "Obtiene el listado de publicaciones de la comunidad."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping("/publicaciones")
    public List<Publicacion> listar() {
        return service.listar();
    }

    @Operation(
            tags = {"Publicaciones"},
            summary = "Obtener una publicación",
            description = "Busca una publicación mediante su ID."
    )
    @ApiResponse(responseCode = "200", description = "Publicación encontrada")
    @ApiResponse(responseCode = "404", description = "Publicación no encontrada")
    @GetMapping("/publicaciones/{id}")
    public Publicacion obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(
            tags = {"Publicaciones"},
            summary = "Crear publicación",
            description = "Permite a un usuario autenticado crear una publicación.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Publicación creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/publicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Publicacion crear(
            @Valid @RequestBody PublicacionRequest r,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return service.crear(r, user(jwt));
    }

    @Operation(
            tags = {"Publicaciones"},
            summary = "Eliminar publicación",
            description = "Permite eliminar una publicación según los permisos del usuario.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "204", description = "Publicación eliminada")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    @ApiResponse(responseCode = "404", description = "Publicación no encontrada")
    @DeleteMapping("/publicaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        service.eliminar(id, user(jwt), admin(jwt));
    }

    // ================= COMENTARIOS =================

    @Operation(
            tags = {"Comentarios"},
            summary = "Listar comentarios",
            description = "Obtiene los comentarios asociados a una publicación."
    )
    @ApiResponse(responseCode = "200", description = "Comentarios obtenidos")
    @GetMapping("/publicaciones/{id}/comentarios")
    public List<Comentario> comentarios(@PathVariable Long id) {
        return service.comentarios(id);
    }

    @Operation(
            tags = {"Comentarios"},
            summary = "Crear comentario",
            description = "Agrega un comentario a una publicación.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Comentario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/publicaciones/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public Comentario comentar(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest r,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return service.comentar(id, r, user(jwt));
    }

    @Operation(
            tags = {"Comentarios"},
            summary = "Responder comentario",
            description = "Permite responder a un comentario existente.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Respuesta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/comentarios/{id}/respuestas")
    @ResponseStatus(HttpStatus.CREATED)
    public Comentario responder(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest r,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return service.responder(id, r, user(jwt));
    }

    // ================= LIKES =================

    @Operation(
            tags = {"Likes"},
            summary = "Dar like",
            description = "Registra un like del usuario autenticado en una publicación.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Like registrado")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/publicaciones/{id}/likes")
    @ResponseStatus(HttpStatus.CREATED)
    public void like(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        service.like(id, user(jwt));
    }

    @Operation(
            tags = {"Likes"},
            summary = "Quitar like",
            description = "Elimina el like del usuario autenticado.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "204", description = "Like eliminado")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @DeleteMapping("/publicaciones/{id}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        service.quitarLike(id, user(jwt));
    }

    // ================= REPUBLICACIONES =================

    @Operation(
            tags = {"Republicaciones"},
            summary = "Republicar contenido",
            description = "Permite republicar una publicación existente.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Republicación registrada")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/publicaciones/{id}/republicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public void republicar(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        service.republicar(id, user(jwt));
    }

    @Operation(
            tags = {"Republicaciones"},
            summary = "Quitar republicación",
            description = "Elimina la republicación del usuario autenticado.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "204", description = "Republicación eliminada")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @DeleteMapping("/publicaciones/{id}/republicaciones")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarRepublicacion(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        service.quitarRepublicacion(id, user(jwt));
    }

    // ================= REPORTES =================

    @Operation(
            tags = {"Reportes"},
            summary = "Reportar contenido",
            description = "Permite a un usuario autenticado registrar un reporte.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Reporte creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @PostMapping("/reportes")
    @ResponseStatus(HttpStatus.CREATED)
    public Reporte reporte(
            @Valid @RequestBody ReporteRequest r,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        return service.reportar(r, user(jwt));
    }

    // ================= MODERACION =================

    @Operation(
            tags = {"Moderación"},
            summary = "Cambiar estado de publicación",
            description = "Operación exclusiva para administradores.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
    @PatchMapping("/publicaciones/{id}/estado")
    public Publicacion estadoPublicacion(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest r) {

        return service.estadoPublicacion(id, r);
    }

    @Operation(
            tags = {"Moderación"},
            summary = "Cambiar estado de comentario",
            description = "Permite a un administrador modificar el estado de un comentario.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
    @PatchMapping("/comentarios/{id}/estado")
    public Comentario estadoComentario(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest r) {

        return service.estadoComentario(id, r);
    }

    // ================= CONTADORES =================

    @Operation(
            tags = {"Contadores"},
            summary = "Consultar contadores",
            description = "Obtiene las estadísticas asociadas a una publicación."
    )
    @ApiResponse(responseCode = "200", description = "Contadores obtenidos")
    @GetMapping("/publicaciones/{id}/contadores")
    public Map<String, Long> contadores(@PathVariable Long id) {
        return service.contadores(id);
    }
}