package io.github.ezequiellima10.customerservice.user.controller;

import io.github.ezequiellima10.customerservice.shared.dto.ResponsePageDTO;
import io.github.ezequiellima10.customerservice.user.dto.AccountDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserRequestDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserResponseDTO;
import io.github.ezequiellima10.customerservice.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;


@RestController
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Alta, consulta de usuarios")
public class UserController {

    private final UserService userService;



    @Operation(summary = "Busca un usuario por id")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id")
    @GetMapping(path = "/api/users/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable Long id){
        return ResponseEntity.ok(userService.findByIdDto(id));
    }


    @Operation(summary = "Crea un usuario")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese email o nombre de usuario")
    @PostMapping (path = "/api/users")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }


    @Operation(summary = "Busca todos los usuarios")
    @ApiResponse(responseCode = "200", description = "Usuarios encontrados (puede venir vacía)")
    @GetMapping(path = "/api/users")
    public ResponseEntity<ResponsePageDTO<UserResponseDTO>> findAll(@ParameterObject Pageable page) {
        return ResponseEntity.ok(userService.findAll(page));
    }

    @Operation(summary = "Actualiza un usuario")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id")
    @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese email o nombre de usuario")
    @PutMapping(path = "/api/users/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.ok(userService.update(id, request));
    }

    @Operation(summary = "Busca las cuentas de un usuario")
    @ApiResponse(responseCode = "200", description = "Cuentas del usuario (puede venir vacía)")
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id")
    @ApiResponse(responseCode = "503", description = "El servicio de cuentas no está disponible")
    @GetMapping(path = "/api/users/{id}/accounts")
    public ResponseEntity<List<AccountDTO>> findAccounts(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findAccountsByUserId(id));
    }
}
