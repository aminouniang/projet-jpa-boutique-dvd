package sn.ept.dic2.boutiques.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sn.ept.dic2.boutiques.service.RentalService;
import sn.ept.dic2.boutiques.web.dto.RentalRequest;
import sn.ept.dic2.boutiques.web.dto.RentalResponse;
import sn.ept.dic2.boutiques.web.dto.ReturnRequest;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping("/rentals")
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse rent(@Valid @RequestBody RentalRequest request) {
        return rentalService.rent(request);
    }

    @PostMapping("/rentals/{rentalId}/return")
    public RentalResponse returnCopy(@PathVariable Long rentalId, @Valid @RequestBody ReturnRequest request) {
        return rentalService.returnCopy(rentalId, request);
    }

    @GetMapping("/customers/{customerId}/rentals/open")
    public List<RentalResponse> openRentals(@PathVariable Long customerId) {
        return rentalService.openRentalsOf(customerId);
    }
}
