package com.meets.salas_tiel.interfaces.rest;

import com.meets.salas_tiel.application.dto.CreateRoomRequest;
import com.meets.salas_tiel.application.dto.RoomResponse;
import com.meets.salas_tiel.application.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
@Tag(name = "Rooms", description = "Gestão de salas de reunião")
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    @Operation(summary = "Listar salas (paginado)")
    public Page<RoomResponse> listAll(Pageable pageable) {
        return roomService.listAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sala por ID")
    public RoomResponse findById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar sala")
    public RoomResponse create(@Valid @RequestBody CreateRoomRequest request) {
        return roomService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar sala")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody CreateRoomRequest request) {
        return roomService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover sala")
    public void delete(@PathVariable Long id) {
        roomService.delete(id);
    }
}
