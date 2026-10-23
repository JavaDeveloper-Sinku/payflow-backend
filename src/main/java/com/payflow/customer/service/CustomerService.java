
package com.payflow.customer.service;

import com.payflow.auth.service.CurrentUserService;
import com.payflow.company.entity.Company;
import com.payflow.company.repository.CompanyRepository;
import com.payflow.customer.dto.CreateCustomerRequest;
import com.payflow.customer.dto.CustomerResponse;
import com.payflow.customer.dto.UpdateCustomerRequest;
import com.payflow.customer.entity.Customer;
import com.payflow.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public CustomerResponse createCustomer(
            CreateCustomerRequest request
    ) {
        Long companyId = currentUserService.getCurrentCompanyId();

        if (customerRepository.existsByEmailAndCompanyId(
                request.getEmail(), companyId)) {
            throw new IllegalArgumentException(
                    "Customer email already exists for this company"
            );
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalStateException("Company not found"));

        Customer customer = Customer.builder()
                .company(company)
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .enabled(true)
                .build();

        Customer savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomers() {
        Long companyId = currentUserService.getCurrentCompanyId();

        return customerRepository.findByCompanyId(companyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CustomerResponse updateCustomer(
            Long customerId,
            UpdateCustomerRequest request
    ) {
        Customer customer = getCustomerForCurrentCompany(customerId);
        Long companyId = currentUserService.getCurrentCompanyId();

        if (!customer.getEmail().equals(request.getEmail())
                && customerRepository.existsByEmailAndCompanyId(
                request.getEmail(), companyId)) {
            throw new IllegalArgumentException(
                    "Customer email already exists for this company"
            );
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateStatus(
            Long customerId,
            boolean enabled
    ) {
        Customer customer = getCustomerForCurrentCompany(customerId);

        customer.setEnabled(enabled);

        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = getCustomerForCurrentCompany(customerId);
        customerRepository.delete(customer);
    }

    private Customer getCustomerForCurrentCompany(Long customerId) {
        Long companyId = currentUserService.getCurrentCompanyId();

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (!customer.getCompany().getId().equals(companyId)) {
            // Do not reveal whether another company's customer exists.
            throw new IllegalArgumentException("Customer not found");
        }

        return customer;
    }

    private CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerId(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .companyId(customer.getCompany().getId())
                .companyName(customer.getCompany().getName())
                .enabled(customer.isEnabled())
                .build();
    }
}
