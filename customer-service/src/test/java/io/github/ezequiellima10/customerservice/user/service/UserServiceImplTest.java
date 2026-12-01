package io.github.ezequiellima10.customerservice.user.service;

import feign.FeignException;
import io.github.ezequiellima10.customerservice.user.client.AccountClient;
import io.github.ezequiellima10.customerservice.user.exception.AccountServiceUnavailableException;
import io.github.ezequiellima10.customerservice.user.exception.UserNotFoundException;
import io.github.ezequiellima10.customerservice.user.mapper.UserMapper;
import io.github.ezequiellima10.customerservice.user.model.User;
import io.github.ezequiellima10.customerservice.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AccountClient accountClient;

    @InjectMocks
    private UserServiceImpl userService;


    @Test
    void findAccountsByUserId_feignFails_throwsAccountServiceUnavailableException() {
        // given
        User user = User.builder().id(1L).username("messi").email("messi@gmail.com").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(accountClient.findByHolderId(1L)).thenThrow(FeignException.ServiceUnavailable.class);

        // when / then
        assertThrows(AccountServiceUnavailableException.class, () -> userService.findAccountsByUserId(1L));
    }

    @Test
    void findAccountsByUserId_nonexistentUser_throwsUserNotFoundExceptionWithoutCallingFeign() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThrows(UserNotFoundException.class, () -> userService.findAccountsByUserId(99L));

        verifyNoInteractions(accountClient);
    }
}
