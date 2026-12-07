package internshipmanagement.infrastructure;

import internshipmanagement.application.*;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MentorServiceTest {
    private MentorRepositoryImpl repository;
    private MentorService mentorService;

    @BeforeEach
    void setUp() {
        repository = new MentorRepositoryImpl();
        mentorService = new MentorService(repository);
    }

    @Test
    void savingValidMentorAssignsIdAndReturnsMentor() {
        Mentor saved = mentorService.createMentor(validMentor(10L));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getUserId());
    }

    @Test
    void savingMentorWithNullOptionalIdsIsAllowed() {
        Mentor saved = mentorService.createMentor(new Mentor());

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
    }

    @Test
    void findingMentorByIdReturnsSavedMentor() {
        Mentor saved = mentorService.createMentor(validMentor(10L));

        Optional<Mentor> found = mentorService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getUserId());
    }

    @Test
    void findingAllMentorsReturnsSavedMentors() {
        mentorService.createMentor(validMentor(10L));
        mentorService.createMentor(validMentor(11L));

        List<Mentor> mentors = mentorService.findAll();

        assertEquals(2, mentors.size());
    }

    @Test
    void findingMentorByUserIdReturnsMatchingMentor() {
        mentorService.createMentor(validMentor(10L));

        Optional<Mentor> found = mentorService.findByUserId(10L);

        assertTrue(found.isPresent());
        assertEquals(10L, found.get().getUserId());
    }

    @Test
    void findingMentorByUserIdReturnsEmptyForUnknownUserId() {
        mentorService.createMentor(validMentor(10L));

        Optional<Mentor> found = mentorService.findByUserId(99L);

        assertFalse(found.isPresent());
    }

    @Test
    void findingMentorByNullUserIdDelegatesToRepository() {
        assertFalse(mentorService.findByUserId(null).isPresent());
    }

    @Test
    void updatingMentorUpdatesUserIdAndPreservesId() {
        Mentor saved = mentorService.createMentor(validMentor(10L));
        Mentor update = new Mentor(saved.getId(), 25L);

        Mentor updated = mentorService.updateMentor(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(25L, updated.getUserId());
        assertEquals(
                25L,
                mentorService.findById(saved.getId()).orElseThrow().getUserId());
    }

    @Test
    void updatingMissingMentorThrowsException() {
        Mentor update = new Mentor(99L, 25L);

        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.updateMentor(update));
    }

    @Test
    void updatingMentorRejectsNullId() {
        Mentor update = validMentor(25L);

        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.updateMentor(update));
    }

    @Test
    void deletingMentorByIdRemovesMentor() {
        Mentor saved = mentorService.createMentor(validMentor(10L));

        mentorService.deleteMentor(saved.getId());

        assertFalse(mentorService.findById(saved.getId()).isPresent());
    }

    @Test
    void deletingMissingMentorIsARepositoryNoOp() {
        mentorService.deleteMentor(99L);

        assertTrue(mentorService.findAll().isEmpty());
    }

    @Test
    void createRejectsNullMentor() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.createMentor(null));
    }

    @Test
    void createRejectsNegativeMentorId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.createMentor(
                        new Mentor(-1L, 10L)));
    }

    @Test
    void createRejectsNegativeUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.createMentor(
                        new Mentor(null, -1L)));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.findById(-1L));
    }

    @Test
    void findByUserIdRejectsNegativeUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.findByUserId(-1L));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.deleteMentor(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> mentorService.deleteMentor(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MentorService(null));
    }

    private Mentor validMentor(Long userId) {
        return new Mentor(null, userId);
    }
}
