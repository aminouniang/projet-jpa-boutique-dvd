package sn.ept.dic2.boutiques.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import sn.ept.dic2.boutiques.domain.catalog.Film;
import sn.ept.dic2.boutiques.domain.crm.Customer;
import sn.ept.dic2.boutiques.domain.retail.Copy;
import sn.ept.dic2.boutiques.domain.retail.CopyStatus;
import sn.ept.dic2.boutiques.domain.retail.Employee;
import sn.ept.dic2.boutiques.domain.retail.EmployeeRole;
import sn.ept.dic2.boutiques.domain.retail.PaymentMethod;
import sn.ept.dic2.boutiques.domain.retail.Rental;
import sn.ept.dic2.boutiques.domain.retail.RentalRate;
import sn.ept.dic2.boutiques.domain.retail.Store;
import sn.ept.dic2.boutiques.exception.BusinessRuleException;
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

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-18T10:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    @Mock private StoreRepository stores;
    @Mock private CopyRepository copies;
    @Mock private CustomerRepository customers;
    @Mock private EmployeeRepository employees;
    @Mock private RentalRateRepository rates;
    @Mock private RentalRepository rentals;
    @Mock private PaymentRepository payments;

    private RentalService service;
    private Store thies;
    private Store dakar;
    private Film film;
    private Copy copy;
    private Customer customer;
    private Employee clerkThies;

    @BeforeEach
    void setUp() {
        service = new RentalService(stores, copies, customers, employees, rates, rentals, payments,
                Clock.fixed(NOW, ZoneOffset.UTC));

        thies = store(1L, "THS-01");
        dakar = store(2L, "DKR-01");
        film = withId(new Film(), 1001L);
        film.setTitle("LA PIROGUE");

        copy = withId(new Copy(), 50L);
        copy.setBarcode("DVD-0001001-01");
        copy.setFilm(film);
        copy.setStore(thies);

        customer = withId(new Customer(), 7L);
        clerkThies = employee(3L, thies);
    }

    @Test
    void rent_appliqueLeTarifDeLaBoutique_etMarqueLExemplaireLoue() {
        stubRentContext();
        when(rates.findApplicable(1L, 1001L, TODAY)).thenReturn(List.of(rate(thies, "1500.00", 3, "500.00")));
        when(rentals.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RentalResponse response = service.rent(new RentalRequest(1L, "DVD-0001001-01", 7L, 3L,
                new PaymentInfo(PaymentMethod.MOBILE_MONEY, "WAVE-123")));

        assertThat(response.price()).isEqualByComparingTo("1500.00");
        assertThat(response.dueAt()).isEqualTo(NOW.plus(3, ChronoUnit.DAYS));
        assertThat(response.currency()).isEqualTo("XOF");
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RENTED);
        verify(payments).save(any());
    }

    @Test
    void rent_refuseUnExemplaireDejaLoue() {
        copy.setStatus(CopyStatus.RENTED);
        when(stores.findById(1L)).thenReturn(Optional.of(thies));
        when(employees.findById(3L)).thenReturn(Optional.of(clerkThies));
        when(copies.findByBarcode("DVD-0001001-01")).thenReturn(Optional.of(copy));

        assertThatThrownBy(() -> service.rent(new RentalRequest(1L, "DVD-0001001-01", 7L, 3L, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'est pas disponible");
        verify(rentals, never()).save(any());
    }

    @Test
    void rent_refuseUnExemplaireSitueDansUneAutreBoutique() {
        Employee clerkDakar = employee(4L, dakar);
        when(stores.findById(2L)).thenReturn(Optional.of(dakar));
        when(employees.findById(4L)).thenReturn(Optional.of(clerkDakar));
        when(copies.findByBarcode("DVD-0001001-01")).thenReturn(Optional.of(copy));

        assertThatThrownBy(() -> service.rent(new RentalRequest(2L, "DVD-0001001-01", 7L, 4L, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("autre boutique");
    }

    @Test
    void rent_refuseUnEmployeDUneAutreBoutique() {
        Employee clerkDakar = employee(4L, dakar);
        when(stores.findById(1L)).thenReturn(Optional.of(thies));
        when(employees.findById(4L)).thenReturn(Optional.of(clerkDakar));

        assertThatThrownBy(() -> service.rent(new RentalRequest(1L, "DVD-0001001-01", 7L, 4L, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'est pas habilité");
    }

    @Test
    void rent_refuseSansTarifEnVigueur() {
        stubRentContext();
        when(rates.findApplicable(1L, 1001L, TODAY)).thenReturn(List.of());

        assertThatThrownBy(() -> service.rent(new RentalRequest(1L, "DVD-0001001-01", 7L, 3L, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Aucun tarif");
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void retour_dansUneAutreBoutique_deplaceLExemplaire_etFactureLeRetard() {
        // Louée à Thiès, due il y a 2 jours et 1 heure => 3 jours entamés de retard
        Rental rental = withId(new Rental(), 900L);
        rental.setCopy(copy);
        rental.setCustomer(customer);
        rental.setStore(thies);
        rental.setRentedAt(NOW.minus(5, ChronoUnit.DAYS));
        rental.setDueAt(NOW.minus(2, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS));
        rental.setPrice(new BigDecimal("1500.00"));
        rental.setLateFeePerDay(new BigDecimal("500.00"));
        copy.setStatus(CopyStatus.RENTED);
        Employee clerkDakar = employee(4L, dakar);

        when(rentals.findWithDetailsById(900L)).thenReturn(Optional.of(rental));
        when(stores.findById(2L)).thenReturn(Optional.of(dakar));
        when(employees.findById(4L)).thenReturn(Optional.of(clerkDakar));

        RentalResponse response = service.returnCopy(900L, new ReturnRequest(2L, 4L));

        assertThat(response.lateFee()).isEqualByComparingTo("1500.00");
        assertThat(response.returnStoreId()).isEqualTo(2L);
        assertThat(copy.getStore()).isSameAs(dakar);
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void lateDays_toutJourEntameEstDu() {
        Rental rental = new Rental();
        rental.setDueAt(NOW);
        assertThat(rental.lateDaysAt(NOW.minusSeconds(1))).isZero();
        assertThat(rental.lateDaysAt(NOW)).isZero();
        assertThat(rental.lateDaysAt(NOW.plusSeconds(1))).isEqualTo(1);
        assertThat(rental.lateDaysAt(NOW.plus(1, ChronoUnit.DAYS))).isEqualTo(1);
        assertThat(rental.lateDaysAt(NOW.plus(1, ChronoUnit.DAYS).plusSeconds(1))).isEqualTo(2);
    }

    // ------------------------------------------------------------------ utilitaires

    private void stubRentContext() {
        when(stores.findById(1L)).thenReturn(Optional.of(thies));
        when(employees.findById(3L)).thenReturn(Optional.of(clerkThies));
        when(copies.findByBarcode("DVD-0001001-01")).thenReturn(Optional.of(copy));
        when(customers.findById(7L)).thenReturn(Optional.of(customer));
    }

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    private static Store store(Long id, String code) {
        Store store = withId(new Store(), id);
        store.setCode(code);
        store.setName("Boutique " + code);
        return store;
    }

    private static Employee employee(Long id, Store store) {
        Employee employee = withId(new Employee(), id);
        employee.setStore(store);
        employee.setRole(EmployeeRole.CLERK);
        return employee;
    }

    private static RentalRate rate(Store store, String price, int days, String lateFee) {
        RentalRate rate = new RentalRate();
        rate.setStore(store);
        rate.setPrice(new BigDecimal(price));
        rate.setDurationDays((short) days);
        rate.setLateFeePerDay(new BigDecimal(lateFee));
        rate.setValidFrom(LocalDate.of(2026, 1, 1));
        return rate;
    }
}
