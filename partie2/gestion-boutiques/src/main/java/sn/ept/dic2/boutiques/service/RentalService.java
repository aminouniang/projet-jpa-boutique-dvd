package sn.ept.dic2.boutiques.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dic2.boutiques.domain.crm.Customer;
import sn.ept.dic2.boutiques.domain.retail.Copy;
import sn.ept.dic2.boutiques.domain.retail.CopyStatus;
import sn.ept.dic2.boutiques.domain.retail.Employee;
import sn.ept.dic2.boutiques.domain.retail.EmployeeRole;
import sn.ept.dic2.boutiques.domain.retail.Payment;
import sn.ept.dic2.boutiques.domain.retail.Rental;
import sn.ept.dic2.boutiques.domain.retail.RentalRate;
import sn.ept.dic2.boutiques.domain.retail.Store;
import sn.ept.dic2.boutiques.domain.retail.StoreStatus;
import sn.ept.dic2.boutiques.exception.BusinessRuleException;
import sn.ept.dic2.boutiques.exception.NotFoundException;
import sn.ept.dic2.boutiques.repository.CopyRepository;
import sn.ept.dic2.boutiques.repository.CustomerRepository;
import sn.ept.dic2.boutiques.repository.EmployeeRepository;
import sn.ept.dic2.boutiques.repository.PaymentRepository;
import sn.ept.dic2.boutiques.repository.RentalRateRepository;
import sn.ept.dic2.boutiques.repository.RentalRepository;
import sn.ept.dic2.boutiques.repository.StoreRepository;
import sn.ept.dic2.boutiques.web.dto.PaymentInfo;
import sn.ept.dic2.boutiques.web.dto.RentalRequest;
import sn.ept.dic2.boutiques.web.dto.RentalResponse;
import sn.ept.dic2.boutiques.web.dto.ReturnRequest;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * Cas d'utilisation « location » et « retour » d'un DVD, valables pour toutes les boutiques.
 * <p>
 * Toutes les règles qui étaient implicites (ou absentes) dans l'ancienne base sont ici
 * explicites et testées unitairement ({@code RentalServiceTest}).
 */
@Service
public class RentalService {

    private final StoreRepository stores;
    private final CopyRepository copies;
    private final CustomerRepository customers;
    private final EmployeeRepository employees;
    private final RentalRateRepository rates;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final Clock clock;

    public RentalService(StoreRepository stores, CopyRepository copies, CustomerRepository customers,
                         EmployeeRepository employees, RentalRateRepository rates, RentalRepository rentals,
                         PaymentRepository payments, Clock clock) {
        this.stores = stores;
        this.copies = copies;
        this.customers = customers;
        this.employees = employees;
        this.rates = rates;
        this.rentals = rentals;
        this.payments = payments;
        this.clock = clock;
    }

    @Transactional
    public RentalResponse rent(RentalRequest request) {
        Store store = openStore(request.storeId());
        Employee employee = employeeOf(request.employeeId(), store);

        Copy copy = copies.findByBarcode(request.barcode())
                .orElseThrow(() -> NotFoundException.of("Exemplaire", request.barcode()));
        if (!Objects.equals(copy.getStore().getId(), store.getId())) {
            throw new BusinessRuleException("L'exemplaire " + copy.getBarcode()
                    + " se trouve dans une autre boutique (" + copy.getStore().getCode() + ")");
        }
        if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new BusinessRuleException("L'exemplaire " + copy.getBarcode()
                    + " n'est pas disponible (statut : " + copy.getStatus() + ")");
        }

        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> NotFoundException.of("Client", request.customerId()));
        if (!customer.isActive()) {
            throw new BusinessRuleException("Le compte du client " + customer.getId() + " est désactivé");
        }

        Instant now = clock.instant();
        LocalDate today = LocalDate.ofInstant(now, clock.getZone());
        List<RentalRate> applicableRates = rates.findApplicable(store.getId(), copy.getFilm().getId(), today);
        RentalRate rate = applicableRates.stream().findFirst()
                .orElseThrow(() -> new BusinessRuleException("Aucun tarif en vigueur pour « "
                        + copy.getFilm().getTitle() + " » dans la boutique " + store.getCode()));

        Rental rental = new Rental();
        rental.setCopy(copy);
        rental.setCustomer(customer);
        rental.setStore(store);
        rental.setEmployee(employee);
        rental.setRentedAt(now);
        rental.setDueAt(now.plus(rate.getDurationDays(), ChronoUnit.DAYS));
        rental.setPrice(rate.getPrice());
        rental.setLateFeePerDay(rate.getLateFeePerDay());
        // Le @Version de Copy fait échouer la 2e transaction si deux caisses louent le même DVD.
        copy.setStatus(CopyStatus.RENTED);
        rentals.save(rental);

        if (request.payment() != null) {
            payments.save(newPayment(rental, store, employee, request.payment(), now));
        }
        return RentalResponse.from(rental);
    }

    @Transactional
    public RentalResponse returnCopy(Long rentalId, ReturnRequest request) {
        Rental rental = rentals.findWithDetailsById(rentalId)
                .orElseThrow(() -> NotFoundException.of("Location", rentalId));
        if (rental.isReturned()) {
            throw new BusinessRuleException("La location " + rentalId + " est déjà clôturée");
        }
        Store returnStore = openStore(request.storeId());
        Employee employee = employeeOf(request.employeeId(), returnStore);

        rental.close(clock.instant(), returnStore, employee);
        return RentalResponse.from(rental);
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> openRentalsOf(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw NotFoundException.of("Client", customerId);
        }
        return rentals.findByCustomerIdAndReturnedAtIsNullOrderByDueAt(customerId).stream()
                .map(RentalResponse::from)
                .toList();
    }

    private Store openStore(Long storeId) {
        Store store = stores.findById(storeId).orElseThrow(() -> NotFoundException.of("Boutique", storeId));
        if (store.getStatus() != StoreStatus.OPEN) {
            throw new BusinessRuleException("La boutique " + store.getCode() + " n'est pas ouverte");
        }
        return store;
    }

    /** L'employé doit être actif et affecté à la boutique (le propriétaire peut agir partout). */
    private Employee employeeOf(Long employeeId, Store store) {
        Employee employee = employees.findById(employeeId)
                .orElseThrow(() -> NotFoundException.of("Employé", employeeId));
        boolean worksHere = employee.getStore() != null && Objects.equals(employee.getStore().getId(), store.getId());
        if (!employee.isActive() || !(worksHere || employee.getRole() == EmployeeRole.OWNER)) {
            throw new BusinessRuleException("L'employé " + employeeId + " n'est pas habilité dans la boutique " + store.getCode());
        }
        return employee;
    }

    private static Payment newPayment(Rental rental, Store store, Employee employee, PaymentInfo info, Instant now) {
        Payment payment = new Payment();
        payment.setRental(rental);
        payment.setCustomer(rental.getCustomer());
        payment.setStore(store);
        payment.setEmployee(employee);
        payment.setAmount(rental.getPrice());
        payment.setCurrency(store.getCurrency());
        payment.setMethod(info.method());
        payment.setReference(info.reference());
        payment.setPaidAt(now);
        return payment;
    }
}
