package fit.se.springdatathymleafshopping.services;

import fit.se.springdatathymleafshopping.entities.Customer;
import fit.se.springdatathymleafshopping.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;
    public CustomerService(CustomerRepository repo) { this.repo = repo; }
    public List<Customer> findAll() { return repo.findAll(); }
    public Customer findById(int id) { return repo.findById(id).orElse(null); }
    public Customer save(Customer c) { return repo.save(c); }
    public void delete(int id) { repo.deleteById(id); }
}
