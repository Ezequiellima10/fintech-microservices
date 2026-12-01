package io.github.ezequiellima10.customerservice.user.service;

import io.github.ezequiellima10.customerservice.shared.dto.ResponsePageDTO;
import io.github.ezequiellima10.customerservice.user.dto.AccountDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserRequestDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserResponseDTO;
import io.github.ezequiellima10.customerservice.user.model.User;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface UserService {

    UserResponseDTO create(UserRequestDTO dto);

    UserResponseDTO update(Long id, UserRequestDTO dto);

    ResponsePageDTO<UserResponseDTO> findAll(Pageable page);

    UserResponseDTO findByIdDto(Long id);

    User findById(Long id);

    List<AccountDTO> findAccountsByUserId(Long id);
}
