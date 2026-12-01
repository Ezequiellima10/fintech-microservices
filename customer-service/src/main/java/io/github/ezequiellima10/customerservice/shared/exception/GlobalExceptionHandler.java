package io.github.ezequiellima10.customerservice.shared.exception;

import io.github.ezequiellima10.customerservice.shared.dto.ExceptionResponseDTO;
import io.github.ezequiellima10.customerservice.shared.dto.ExceptionResponseFieldsDTO;
import io.github.ezequiellima10.customerservice.user.exception.AccountServiceUnavailableException;
import io.github.ezequiellima10.customerservice.user.exception.UserAlreadyExistsException;
import io.github.ezequiellima10.customerservice.user.exception.UserNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ExceptionResponseDTO> handleUserNotFound(UserNotFoundException u){
        ExceptionResponseDTO exceptionResponseDto = new ExceptionResponseDTO(HttpStatus.NOT_FOUND.value() , LocalDateTime.now(), u.getMessage());
        return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(exceptionResponseDto);
    }


    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ExceptionResponseDTO> handleUserAlreadyExists(UserAlreadyExistsException u){
        ExceptionResponseDTO exceptionResponseDto = new ExceptionResponseDTO(HttpStatus.CONFLICT.value() , LocalDateTime.now(), u.getMessage());
        return  ResponseEntity.status(HttpStatus.CONFLICT).body(exceptionResponseDto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponseFieldsDTO> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex){
        ExceptionResponseFieldsDTO exceptionResponseFieldsDTO = new ExceptionResponseFieldsDTO(LocalDateTime.now(), ex.getBindingResult().getFieldErrors().stream().map(fieldError -> fieldError.getField() + ":" + fieldError.getDefaultMessage()).toList());
        return  ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exceptionResponseFieldsDTO);
    }

    @ExceptionHandler(AccountServiceUnavailableException.class)
    public ResponseEntity<ExceptionResponseDTO> handleAccountServiceUnavailable(AccountServiceUnavailableException a){
        ExceptionResponseDTO exceptionResponseDto = new ExceptionResponseDTO(HttpStatus.SERVICE_UNAVAILABLE.value() , LocalDateTime.now(), a.getMessage());
        return  ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(exceptionResponseDto);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ExceptionResponseDTO> handleDataIntegrityViolation(DataIntegrityViolationException d){
        ExceptionResponseDTO exceptionResponseDto = new ExceptionResponseDTO(HttpStatus.CONFLICT.value() , LocalDateTime.now(), "Ya existe un usuario con ese email o nombre de usuario");
        return  ResponseEntity.status(HttpStatus.CONFLICT).body(exceptionResponseDto);
    }
}
