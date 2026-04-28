package com.meets.salas_tiel.application.service;

import com.meets.salas_tiel.application.dto.CreateRoomRequest;
import com.meets.salas_tiel.application.dto.RoomResponse;
import com.meets.salas_tiel.application.exception.ResourceNotFoundException;
import com.meets.salas_tiel.domain.entity.Room;
import com.meets.salas_tiel.domain.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;

    public Page<RoomResponse> listAll(Pageable pageable) {
        log.info("Listing rooms page={} size={}", pageable.getPageNumber(), pageable.getPageSize());
        return roomRepository.findAll(pageable).map(this::toResponse);
    }

    public RoomResponse findById(Long id) {
        log.info("Finding room id={}", id);
        return roomRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + id));
    }

    @Transactional
    public RoomResponse create(CreateRoomRequest request) {
        log.info("Creating room nome={}", request.nome());
        Room room = Room.builder()
                .nome(request.nome())
                .capacidade(request.capacidade())
                .localizacao(request.localizacao())
                .build();
        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse update(Long id, CreateRoomRequest request) {
        log.info("Updating room id={}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + id));
        room.setNome(request.nome());
        room.setCapacidade(request.capacidade());
        room.setLocalizacao(request.localizacao());
        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting room id={}", id);
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found: " + id);
        }
        roomRepository.deleteById(id);
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(room.getId(), room.getNome(), room.getCapacidade(), room.getLocalizacao());
    }
}
