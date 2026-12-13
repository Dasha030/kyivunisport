package ua.kpi.kyivunisport.scheduling;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.match.Venue;
import ua.kpi.kyivunisport.match.VenueRepository;

import java.util.List;

/** Довідник спортзалів (SRS: керування довідником спортзалів організатором). */
@RestController
public class VenueController {
    public record CreateVenueRequest(@NotBlank String name, String address) {}
    public record VenueDto(Long id, String name, String address) {
        static VenueDto from(Venue v) { return new VenueDto(v.getId(), v.getName(), v.getAddress()); }
    }

    private final VenueRepository venues;

    public VenueController(VenueRepository venues) { this.venues = venues; }

    @GetMapping("/api/public/venues")
    @Transactional(readOnly = true)
    public List<VenueDto> list() { return venues.findAll().stream().map(VenueDto::from).toList(); }

    @PostMapping("/api/venues")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public VenueDto create(@Valid @RequestBody CreateVenueRequest request) {
        return VenueDto.from(venues.save(new Venue(request.name(), request.address())));
    }
}
