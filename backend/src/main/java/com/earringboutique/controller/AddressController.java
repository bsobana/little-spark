package com.earringboutique.controller;

import com.earringboutique.dto.AddressRequest;
import com.earringboutique.dto.AddressResponse;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.service.AuthService;
import com.earringboutique.service.CustomerAddressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me/addresses")
public class AddressController {
    private final AuthService authService;
    private final CustomerAddressService addressService;

    public AddressController(AuthService authService, CustomerAddressService addressService) {
        this.authService = authService;
        this.addressService = addressService;
    }

    @GetMapping
    public List<AddressResponse> getAddresses(Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return addressService.getAddresses(customer);
    }

    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(
            @RequestBody AddressRequest request, Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.createAddress(customer, request));
    }

    @PutMapping("/{addressId}")
    public AddressResponse updateAddress(
            @PathVariable Long addressId,
            @RequestBody AddressRequest request,
            Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        return addressService.updateAddress(customer, addressId, request);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long addressId, Authentication authentication) {
        CustomerUser customer = authService.getUserByEmail(authentication.getName());
        addressService.deleteAddress(customer, addressId);
        return ResponseEntity.noContent().build();
    }
}
