package io.github.ezequiellima10.customerservice.user.service;

import feign.FeignException;
import io.github.ezequiellima10.customerservice.shared.dto.ResponsePageDTO;
import io.github.ezequiellima10.customerservice.user.client.AccountClient;
import io.github.ezequiellima10.customerservice.user.dto.AccountDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserRequestDTO;
import io.github.ezequiellima10.customerservice.user.dto.UserResponseDTO;
import io.github.ezequiellima10.customerservice.user.exception.AccountServiceUnavailableException;
import io.github.ezequiellima10.customerservice.user.exception.UserAlreadyExistsException;
import io.github.ezequiellima10.customerservice.user.exception.UserNotFoundException;
import io.github.ezequiellima10.customerservice.user.mapper.UserMapper;
import io.github.ezequiellima10.customerservice.user.model.User;
import io.github.ezequiellima10.customerservice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AccountClient accountClient;


    @Override
    @Transactional
    public UserResponseDTO create(UserRequestDTO dto) {

        if (userRepository.existsByEmail(dto.email())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el email " + dto.email());
        }

        if (userRepository.existsByUsername(dto.username())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el nombre de usuario " + dto.username());
        }

        return userMapper.entityToResponseDTO(userRepository.save(userMapper.requestToEntity(dto)));
    }

    @Override
    @Transactional
    public UserResponseDTO update(Long id, UserRequestDTO dto) {

        User user = this.findById(id);

        if (!dto.email().equals(user.getEmail()) && userRepository.existsByEmail(dto.email())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el email " + dto.email());
        }

        if (!dto.username().equals(user.getUsername()) && userRepository.existsByUsername(dto.username())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el nombre de usuario " + dto.username());
        }

        user.setEmail(dto.email());
        user.setUsername(dto.username());

        return userMapper.entityToResponseDTO(user);
    }

    @Override
    public ResponsePageDTO<UserResponseDTO> findAll(Pageable page) {
        Page<User> userPage = userRepository.findAll(page);
        Page<UserResponseDTO> dtos = userPage.map(userMapper::entityToResponseDTO);
        return new ResponsePageDTO<>(dtos.getContent(), dtos.getNumber(), dtos.getSize(), dtos.getTotalElements(), dtos.getTotalPages());
    }

    @Override
    public UserResponseDTO findByIdDto(Long id) {
        return userMapper.entityToResponseDTO(this.findById(id));
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("no existe un usuario con el id: " + id));
    }


    @Override
    public List<AccountDTO> findAccountsByUserId(Long id) {
        this.findById(id);
        try {
            return accountClient.findByHolderId(id);
        } catch (FeignException e) {
            throw new AccountServiceUnavailableException("No se pudieron obtener las cuentas del usuario", e);
        }
    }
}
