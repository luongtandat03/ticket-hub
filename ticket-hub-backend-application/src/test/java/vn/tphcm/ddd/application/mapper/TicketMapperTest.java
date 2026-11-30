package vn.tphcm.ddd.application.mapper;

import org.junit.jupiter.api.Test;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.domain.model.Ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketMapperTest {
    private final TicketMapper mapper = new TicketMapperImpl();

    @Test
    void toResponse_copiesConcertFields() {
        Ticket ticket = new Ticket();
        ticket.setArtist("Adele");
        ticket.setCity("London");
        ticket.setImageUrl("https://cdn.example.com/adele.jpg");

        TicketResponse response = mapper.toResponse(ticket);

        assertEquals("Adele", response.getArtist());
        assertEquals("London", response.getCity());
        assertEquals("https://cdn.example.com/adele.jpg", response.getImageUrl());
    }
}
