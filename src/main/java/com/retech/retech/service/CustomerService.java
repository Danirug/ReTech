package com.retech.retech.service;

import com.retech.retech.dao.CustomerDAO;
import com.retech.retech.model.Customer;
import com.retech.retech.util.Validator;

import java.sql.SQLException;
import java.util.List;

/**
 * Business rules for customers: validation, ID generation and safe deletion.
 */
public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.findAll();
    }

    /** Validates the input, assigns a new unique ID and saves the customer. */
    public Customer addCustomer(String fullName, String email, String phone, String address)
            throws ValidationException, SQLException {
        Customer customer = validate(customerDAO.nextId(), fullName, email, phone, address);
        customerDAO.insert(customer);
        return customer;
    }

    public Customer updateCustomer(String customerId, String fullName, String email, String phone, String address)
            throws ValidationException, SQLException {
        Customer customer = validate(customerId, fullName, email, phone, address);
        customerDAO.update(customer);
        return customer;
    }

    /** Customers linked to repair records cannot be deleted, to keep repair history intact. */
    public void deleteCustomer(String customerId) throws ValidationException, SQLException {
        if (customerDAO.hasRepairs(customerId)) {
            throw new ValidationException("Customer " + customerId
                    + " has repair records and cannot be deleted.");
        }
        customerDAO.delete(customerId);
    }

    private Customer validate(String customerId, String fullName, String email, String phone, String address)
            throws ValidationException {
        return new Customer(
                customerId,
                Validator.requireText(fullName, "Full name"),
                Validator.requireEmail(email),
                Validator.requirePhone(phone),
                Validator.requireText(address, "Address"));
    }
}
