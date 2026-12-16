package com.earringboutique.service;

import com.earringboutique.dto.AddressRequest;
import com.earringboutique.dto.AddressResponse;
import com.earringboutique.model.CustomerAddress;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.repository.CustomerAddressRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerAddressService {
    private final CustomerAddressRepository addressRepository;

    public CustomerAddressService(CustomerAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public List<AddressResponse> getAddresses(CustomerUser customer) {
        return addressRepository.findByCustomerOrderByIsDefaultDescIdAsc(customer).stream()
                .map(AddressResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public AddressResponse createAddress(CustomerUser customer, AddressRequest request) {
        validate(request);
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaults(customer);
        }
        CustomerAddress address = build(customer, request);
        if (addressRepository.findByCustomerOrderByIsDefaultDescIdAsc(customer).isEmpty()) {
            address.setDefault(true);
        }
        return new AddressResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(CustomerUser customer, Long addressId, AddressRequest request) {
        validate(request);
        CustomerAddress address = addressRepository.findByIdAndCustomer(addressId, customer)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found."));
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaults(customer);
        }
        address.setFullName(request.getFullName().trim());
        address.setPhone(request.getPhone().trim());
        address.setAddressLineOne(request.getAddressLineOne().trim());
        address.setAddressLineTwo(request.getAddressLineTwo() == null ? null : request.getAddressLineTwo().trim());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPincode(request.getPincode().trim());
        address.setDefault(Boolean.TRUE.equals(request.getIsDefault()));
        return new AddressResponse(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(CustomerUser customer, Long addressId) {
        CustomerAddress address = addressRepository.findByIdAndCustomer(addressId, customer)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found."));
        addressRepository.delete(address);
    }

    public CustomerAddress findDefault(CustomerUser customer) {
        return addressRepository.findByCustomerOrderByIsDefaultDescIdAsc(customer).stream()
                .filter(CustomerAddress::isDefault)
                .findFirst()
                .orElse(null);
    }

    public com.earringboutique.model.CustomerAddress findAddressById(
            CustomerUser customer, Long addressId) {
        return addressRepository.findByIdAndCustomer(addressId, customer)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Address not found."));
    }

    private void clearDefaults(CustomerUser customer) {
        for (CustomerAddress address : addressRepository.findByCustomerOrderByIsDefaultDescIdAsc(customer)) {
            if (address.isDefault()) {
                address.setDefault(false);
                addressRepository.save(address);
            }
        }
    }

    private CustomerAddress build(CustomerUser customer, AddressRequest request) {
        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);
        address.setFullName(request.getFullName().trim());
        address.setPhone(request.getPhone().trim());
        address.setAddressLineOne(request.getAddressLineOne().trim());
        address.setAddressLineTwo(request.getAddressLineTwo() == null ? null : request.getAddressLineTwo().trim());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPincode(request.getPincode().trim());
        address.setDefault(Boolean.TRUE.equals(request.getIsDefault()));
        return address;
    }

    private void validate(AddressRequest request) {
        if (request == null ||
                request.getFullName() == null || request.getFullName().trim().isEmpty() ||
                request.getPhone() == null || !request.getPhone().matches("[0-9]{10}") ||
                request.getAddressLineOne() == null || request.getAddressLineOne().trim().isEmpty() ||
                request.getCity() == null || request.getCity().trim().isEmpty() ||
                request.getState() == null || request.getState().trim().isEmpty() ||
                request.getPincode() == null || !request.getPincode().matches("[0-9]{6}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please provide valid address details.");
        }
    }
}
