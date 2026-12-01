package com.cine_teatro.comunidad.controller;

import com.cine_teatro.comunidad.dto.*;
import com.cine_teatro.comunidad.model.*;
import com.cine_teatro.comunidad.service.ComunidadService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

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

    @GetMapping("/publicaciones")
    public List<Publicacion> listar() {
        return service.listar();
    }

    @GetMapping("/publicaciones/{id}")
    public Publicacion obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/publicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Publicacion crear(
            @Valid @RequestBody PublicacionRequest r,
            @AuthenticationPrincipal Jwt jwt) {

        return service.crear(r, user(jwt));
    }

    @DeleteMapping("/publicaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        service.eliminar(id, user(jwt), admin(jwt));
    }

    @GetMapping("/publicaciones/{id}/comentarios")
    public List<Comentario> comentarios(@PathVariable Long id) {
        return service.comentarios(id);
    }

    @PostMapping("/publicaciones/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public Comentario comentar(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest r,
            @AuthenticationPrincipal Jwt jwt) {

        return service.comentar(id, r, user(jwt));
    }

    @PostMapping("/comentarios/{id}/respuestas")
    @ResponseStatus(HttpStatus.CREATED)
    public Comentario responder(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest r,
            @AuthenticationPrincipal Jwt jwt) {

        return service.responder(id, r, user(jwt));
    }

    @PostMapping("/publicaciones/{id}/likes")
    @ResponseStatus(HttpStatus.CREATED)
    public void like(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        service.like(id, user(jwt));
    }

    @DeleteMapping("/publicaciones/{id}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        service.quitarLike(id, user(jwt));
    }

    @PostMapping("/publicaciones/{id}/republicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public void republicar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        service.republicar(id, user(jwt));
    }

    @DeleteMapping("/publicaciones/{id}/republicaciones")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarRepublicacion(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        service.quitarRepublicacion(id, user(jwt));
    }

    @PostMapping("/reportes")
    @ResponseStatus(HttpStatus.CREATED)
    public Reporte reporte(
            @Valid @RequestBody ReporteRequest r,
            @AuthenticationPrincipal Jwt jwt) {

        return service.reportar(r, user(jwt));
    }

    @PatchMapping("/publicaciones/{id}/estado")
    public Publicacion estadoPublicacion(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest r) {

        return service.estadoPublicacion(id, r);
    }

    @PatchMapping("/comentarios/{id}/estado")
    public Comentario estadoComentario(
            @PathVariable Long id,
            @Valid @RequestBody EstadoRequest r) {

        return service.estadoComentario(id, r);
    }

    @GetMapping("/publicaciones/{id}/contadores")
    public Map<String, Long> contadores(@PathVariable Long id) {
        return service.contadores(id);
    }
}