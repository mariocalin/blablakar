package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.web.RestBaseController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TripController extends RestBaseController implements TripEndpoint {
    
    protected TripController(final QueryBus queryBus, final CommandBus commandBus) {
        super(queryBus, commandBus);
    }

    @Override
    public ResponseEntity<TripResource> createTrip(final CreateTripRequest request) {
        return null;
    }
}
