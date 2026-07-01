package com.cinema;

import com.cinema.dto.SeatSuggestionResponse;
import com.cinema.service.SeatAllocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SeatAllocationServiceTest {

    private SeatAllocationService allocationService;

    @BeforeEach
    void setUp() {
        allocationService = new SeatAllocationService();
    }

    @Test
    void shouldSuggestFirstRowWhenAllEmpty() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 3);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1, 2, 3), result.getSeats());
    }

    @Test
    void shouldSuggestSingleSeatInFirstRow() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 1);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1), result.getSeats());
    }

    @Test
    void shouldSuggestAllSeatsInRow() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 10);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), result.getSeats());
    }

    @Test
    void shouldSkipOccupiedSeatsAndFindNextBlock() {
        Set<String> occupied = Set.of("1-1", "1-2", "1-3");

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 3);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(4, 5, 6), result.getSeats());
    }

    @Test
    void shouldMoveToNextRowWhenCurrentRowHasNoSpace() {
        Set<String> occupied = Set.of("1-1", "1-2", "1-3", "1-4", "1-5", "1-6", "1-7", "1-8");

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 3);

        assertTrue(result.isFound());
        assertEquals(2, result.getRow());
        assertEquals(List.of(1, 2, 3), result.getSeats());
    }

    @Test
    void shouldMoveToNextRowWhenFirstRowFull() {
        Set<String> occupied = allocationService.buildOccupiedSet(
                java.util.stream.IntStream.rangeClosed(1, 10)
                        .mapToObj(i -> new int[]{1, i})
                        .toList()
        );

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 3);

        assertTrue(result.isFound());
        assertEquals(2, result.getRow());
        assertEquals(List.of(1, 2, 3), result.getSeats());
    }

    @Test
    void shouldReturnNotFoundWhenNoConsecutiveSeatsAvailable() {
        Set<String> occupied = allocationService.buildOccupiedSet(
                java.util.stream.IntStream.rangeClosed(1, 5)
                        .boxed()
                        .flatMap(row -> java.util.stream.IntStream.rangeClosed(1, 10)
                                .mapToObj(seat -> new int[]{row, seat}))
                        .toList()
        );

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 3);

        assertFalse(result.isFound());
    }

    @Test
    void shouldReturnNotFoundWhenRequestingMoreSeatsThanRowWidth() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 11);

        assertFalse(result.isFound());
    }

    @Test
    void shouldFindSeatsAroundOccupiedMiddleSeat() {
        Set<String> occupied = Set.of("1-5");

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 4);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1, 2, 3, 4), result.getSeats());
    }

    @Test
    void shouldFindSeatsAfterOccupiedMiddleSeat() {
        Set<String> occupied = Set.of("1-5");

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 5);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(6, 7, 8, 9, 10), result.getSeats());
    }

    @Test
    void shouldHandleScatteredOccupiedSeats() {
        Set<String> occupied = Set.of("1-1", "1-3", "1-5", "1-7", "1-9");

        SeatSuggestionResponse result = allocationService.suggestSeats(5, 10, occupied, 2);

        assertTrue(result.isFound());
        assertTrue(result.isFound());
        assertNotNull(result.getSeats());
        assertEquals(2, result.getSeats().size());
    }

    @Test
    void shouldCheckSeatsAvailableReturnsTrueForFreeBlock() {
        Set<String> occupied = Set.of("1-1", "1-2");

        boolean result = allocationService.areSeatsAvailable(1, 3, 3, occupied);

        assertTrue(result);
    }

    @Test
    void shouldCheckSeatsAvailableReturnsFalseWhenOneOccupied() {
        Set<String> occupied = Set.of("1-4");

        boolean result = allocationService.areSeatsAvailable(1, 3, 3, occupied);

        assertFalse(result);
    }

    @Test
    void shouldBuildOccupiedSetCorrectly() {
        List<int[]> pairs = List.of(new int[]{1, 3}, new int[]{2, 5}, new int[]{3, 1});

        Set<String> result = allocationService.buildOccupiedSet(pairs);

        assertEquals(3, result.size());
        assertTrue(result.contains("1-3"));
        assertTrue(result.contains("2-5"));
        assertTrue(result.contains("3-1"));
    }

    @Test
    void shouldGenerateCorrectSeatKey() {
        assertEquals("3-7", allocationService.seatKey(3, 7));
        assertEquals("1-1", allocationService.seatKey(1, 1));
    }

    @Test
    void shouldFindConsecutiveInRowReturnsEmptyWhenNoBlock() {
        Set<String> occupied = allocationService.buildOccupiedSet(
                java.util.stream.IntStream.rangeClosed(1, 10)
                        .mapToObj(i -> new int[]{1, i})
                        .toList()
        );

        var result = allocationService.findConsecutiveInRow(1, 10, occupied, 1);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindConsecutiveInRowFindsBlock() {
        Set<String> occupied = Set.of("1-1", "1-2");

        var result = allocationService.findConsecutiveInRow(1, 10, occupied, 3);

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getRow());
        assertEquals(List.of(3, 4, 5), result.get().getSeats());
    }

    @Test
    void shouldSuggestSeatsInSmallHall() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(2, 4, occupied, 4);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1, 2, 3, 4), result.getSeats());
    }

    @Test
    void shouldHandleSingleSeatHall() {
        Set<String> occupied = Set.of();

        SeatSuggestionResponse result = allocationService.suggestSeats(1, 1, occupied, 1);

        assertTrue(result.isFound());
        assertEquals(1, result.getRow());
        assertEquals(List.of(1), result.getSeats());
    }

    @Test
    void shouldReturnNotFoundForSingleOccupiedSeatHall() {
        Set<String> occupied = Set.of("1-1");

        SeatSuggestionResponse result = allocationService.suggestSeats(1, 1, occupied, 1);

        assertFalse(result.isFound());
    }
}
