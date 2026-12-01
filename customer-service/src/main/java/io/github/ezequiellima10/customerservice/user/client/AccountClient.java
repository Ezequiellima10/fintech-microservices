package io.github.ezequiellima10.customerservice.user.client;

import io.github.ezequiellima10.customerservice.user.dto.AccountDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "${clients.account.service-name}")
public interface AccountClient {

    @GetMapping("/api/accounts/holder/{holderId}")
    List<AccountDTO> findByHolderId(@PathVariable("holderId") Long holderId);
}